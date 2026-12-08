package cn.wensc.mitemod.usefulset.block;

import cn.wensc.mitemod.usefulset.UsefulSetInit;
import cn.wensc.mitemod.usefulset.api.IUsefulSetPlayer;
import cn.wensc.mitemod.usefulset.register.UsefulSetItems;
import cn.wensc.mitemod.usefulset.tileentity.TileEntityPipe;
import net.minecraft.AxisAlignedBB;
import net.minecraft.Block;
import net.minecraft.BlockContainer;
import net.minecraft.BlockConstants;
import net.minecraft.CreativeTabs;
import net.minecraft.Entity;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Raycast;
import net.minecraft.RaycastCollision;
import net.minecraft.TileEntity;
import net.minecraft.Vec3;
import net.minecraft.World;

/**
 * 玻璃质感物品管道。六个面独立配置：
 * - 扳手右键循环 NONE -> INPUT -> OUTPUT -> NONE；
 * - 扳手左键拆除并保留过滤器 NBT；
 * - 不用扳手右键 OUTPUT 面打开该面过滤 GUI。
 *
 * 碰撞与射线照搬源码：中心节点 + 细臂/宽漏斗多盒碰撞；
 * 玩家选择射线按 7 个面板分别检测，返回实际点到的面板。
 */
public class BlockPipe extends BlockContainer {
    public static BlockPipe instance;
    public static Icon glassIcon;

    public BlockPipe(int id) {
        super(id, Material.glass, new BlockConstants().setNeverHidesAdjacentFaces());
        instance = this;
        this.setStepSound(soundGlassFootstep);
        this.setHardness(2.0F);
        this.setMinHarvestLevel(1);
        this.setTextureName(UsefulSetInit.RESOURCE_PREFIX + "pipe");
        this.setCreativeTab(CreativeTabs.tabBlock);
        this.setUnlocalizedName("pipe");
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileEntityPipe();
    }

    @Override
    public void registerIcons(IconRegister register) {
        this.blockIcon = register.registerIcon(UsefulSetInit.RESOURCE_PREFIX + "pipe");
        glassIcon = register.registerIcon("glass");
    }

    @Override
    public boolean canBeReplacedBy(int metadata, Block otherBlock, int otherMetadata) {
        return false;
    }

    /** 玩家实际点到的面板（0 下 1 上 2 北 3 南 4 西 5 东）。 */
    private static int resolveFace(EnumFace face, float ox, float oy, float oz) {
        if (face != null) return face.ordinal();
        double ax = Math.abs(ox - 0.5D), ay = Math.abs(oy - 0.5D), az = Math.abs(oz - 0.5D);
        if (ax >= ay && ax >= az) return ox > 0.5D ? 5 : 4;
        if (ay >= ax && ay >= az) return oy > 0.5D ? 1 : 0;
        return oz > 0.5D ? 3 : 2;
    }

    /** 照搬源码：上下保持实际点到的面；水平面取玩家朝向的反面，避免瞄准小面板。 */
    private static int getRelativeFace(EntityPlayer player, EnumFace hitFace) {
        if (hitFace == EnumFace.TOP) return 1;
        if (hitFace == EnumFace.BOTTOM) return 0;
        return player.getDirectionFromYaw().getOppositeFace().ordinal();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    EnumFace face, float ox, float oy, float oz) {
        TileEntity te = world.getBlockTileEntity(x, y, z);
        if (!(te instanceof TileEntityPipe)) return false;
        TileEntityPipe pipe = (TileEntityPipe) te;

        ItemStack held = player.getHeldItemStack();
        if (held != null && held.getItem() == UsefulSetItems.pipeWrench) {
            if (!world.isRemote) pipe.cycleFaceMode(getRelativeFace(player, face));
            return true;
        }

        if (world.isRemote) {
            // 客户端也要确认激活，否则不会向服务端发送右键包
            return true;
        }

        int side = resolveFace(face, ox, oy, oz);
        if (pipe.getFaceMode(side) == TileEntityPipe.MODE_OUTPUT) {
            ((IUsefulSetPlayer) player).displayGUIPipeFilter(pipe, side);
            return true;
        }
        return super.onBlockActivated(world, x, y, z, player, face, ox, oy, oz);
    }

    @Override
    public void onBlockClicked(World world, int x, int y, int z, EntityPlayer player) {
        if (world.isRemote) return;
        ItemStack held = player.getHeldItemStack();
        if (held == null || held.getItem() != UsefulSetItems.pipeWrench) return;
        net.minecraft.BlockBreakInfo info = new net.minecraft.BlockBreakInfo(world, x, y, z)
                .setBlock(this, world.getBlockMetadata(x, y, z));
        world.destroyBlock(info, true);
    }

    public int getRenderType() {
        return -1; // 完全由 TileEntityPipeRenderer 绘制
    }

    @Override
    public boolean isStandardFormCube(boolean[] isStandardFormCube, int metadata) {
        return false;
    }

    // direction: 0 down, 1 up, 2 north, 3 south, 4 west, 5 east
    private static final int[][] PIPE_SIDES = {
            {0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}
    };
    private static final EnumFace[] PANEL_FACES = {
            EnumFace.BOTTOM, EnumFace.TOP, EnumFace.NORTH, EnumFace.SOUTH, EnumFace.WEST, EnumFace.EAST
    };

    private static final double PANEL_FACE_HALF = 0.45D;
    private static final double PANEL_MIN = 0.5D - PANEL_FACE_HALF;
    private static final double PANEL_MAX = 0.5D + PANEL_FACE_HALF;
    private static final double NODE_MIN = 0.35D;
    private static final double NODE_MAX = 0.65D;

    /** 静态面板盒：不使用 AABB 池，避免射线过程中被其他调用复用覆盖。 */
    private static final AxisAlignedBB[] FACE_PANELS = createFacePanels();

    private static AxisAlignedBB[] createFacePanels() {
        return new AxisAlignedBB[]{
                new AxisAlignedBB(PANEL_MIN, 0.0D, PANEL_MIN, PANEL_MAX, NODE_MIN, PANEL_MAX),
                new AxisAlignedBB(PANEL_MIN, NODE_MAX, PANEL_MIN, PANEL_MAX, 1.0D, PANEL_MAX),
                new AxisAlignedBB(PANEL_MIN, PANEL_MIN, 0.0D, PANEL_MAX, PANEL_MAX, NODE_MIN),
                new AxisAlignedBB(PANEL_MIN, PANEL_MIN, NODE_MAX, PANEL_MAX, PANEL_MAX, 1.0D),
                new AxisAlignedBB(0.0D, PANEL_MIN, PANEL_MIN, NODE_MIN, PANEL_MAX, PANEL_MAX),
                new AxisAlignedBB(NODE_MAX, PANEL_MIN, PANEL_MIN, 1.0D, PANEL_MAX, PANEL_MAX),
                new AxisAlignedBB(NODE_MIN, NODE_MIN, NODE_MIN, NODE_MAX, NODE_MAX, NODE_MAX)
        };
    }

    @Override
    public Object getCollisionBounds(World world, int x, int y, int z, Entity entity) {
        TileEntity te = world.getBlockTileEntity(x, y, z);
        TileEntityPipe pipe = te instanceof TileEntityPipe ? (TileEntityPipe) te : null;
        AxisAlignedBB[] boxes = new AxisAlignedBB[7];
        int n = 0;
        boxes[n++] = new AxisAlignedBB(0.35D, 0.35D, 0.35D, 0.65D, 0.65D, 0.65D);
        for (int d = 0; d < 6; ++d) {
            int nx = x + PIPE_SIDES[d][0], ny = y + PIPE_SIDES[d][1], nz = z + PIPE_SIDES[d][2];
            if (isPipeBlock(world.getBlockId(nx, ny, nz))) {
                n = addConnectedBox(boxes, n, d, false);
            } else if (pipe != null && pipe.getFaceMode(d) != TileEntityPipe.MODE_NONE) {
                n = addConnectedBox(boxes, n, d, true);
            }
        }
        AxisAlignedBB[] result = new AxisAlignedBB[n];
        System.arraycopy(boxes, 0, result, 0, n);
        return result;
    }

    /**
     * 玩家选择射线按 7 个面板分别命中，返回实际点到的面板；
     * 箭、爆炸等非选择射线仍使用真实的小碰撞盒。
     */
    @Override
    public RaycastCollision tryRaycastVsBlock(Raycast raycast, int x, int y, int z, Vec3 origin, Vec3 limit) {
        if (!raycast.isForPlayerSelection()) {
            return super.tryRaycastVsBlock(raycast, x, y, z, origin, limit);
        }

        RaycastCollision nearest = null;
        double nearestDistance = 0.0D;
        int nearestFace = -1;
        for (int i = 0; i < FACE_PANELS.length; ++i) {
            RaycastCollision rc = this.tryRaycastVsBlock(raycast, x, y, z, origin, limit, FACE_PANELS[i]);
            if (rc == null) continue;
            double distance = rc.getDistanceFromOriginToCollisionPoint();
            if (nearest == null || distance < nearestDistance) {
                nearest = rc;
                nearestDistance = distance;
                nearestFace = i < 6 ? i : -1;
            }
        }

        if (nearest == null) {
            return this.tryRaycastVsStandardFormBounds(raycast, x, y, z, origin, limit);
        }
        if (nearestFace < 0) return nearest;
        return new RaycastCollision(raycast, x, y, z, PANEL_FACES[nearestFace], nearest.position_hit);
    }

    private static int addConnectedBox(AxisAlignedBB[] boxes, int n, int d, boolean funnel) {
        switch (d) {
            case 0: boxes[n++] = funnel ? new AxisAlignedBB(0.05D, 0.0D, 0.05D, 0.95D, 0.35D, 0.95D)
                    : new AxisAlignedBB(0.35D, 0.0D, 0.35D, 0.65D, 0.35D, 0.65D); break;
            case 1: boxes[n++] = funnel ? new AxisAlignedBB(0.05D, 0.65D, 0.05D, 0.95D, 1.0D, 0.95D)
                    : new AxisAlignedBB(0.35D, 0.65D, 0.35D, 0.65D, 1.0D, 0.65D); break;
            case 2: boxes[n++] = funnel ? new AxisAlignedBB(0.05D, 0.05D, 0.0D, 0.95D, 0.95D, 0.35D)
                    : new AxisAlignedBB(0.35D, 0.35D, 0.0D, 0.65D, 0.65D, 0.35D); break;
            case 3: boxes[n++] = funnel ? new AxisAlignedBB(0.05D, 0.05D, 0.65D, 0.95D, 0.95D, 1.0D)
                    : new AxisAlignedBB(0.35D, 0.35D, 0.65D, 0.65D, 0.65D, 1.0D); break;
            case 4: boxes[n++] = funnel ? new AxisAlignedBB(0.0D, 0.05D, 0.05D, 0.35D, 0.95D, 0.95D)
                    : new AxisAlignedBB(0.0D, 0.35D, 0.35D, 0.35D, 0.65D, 0.65D); break;
            case 5: boxes[n++] = funnel ? new AxisAlignedBB(0.65D, 0.05D, 0.05D, 1.0D, 0.95D, 0.95D)
                    : new AxisAlignedBB(0.65D, 0.35D, 0.35D, 1.0D, 0.65D, 0.65D); break;
        }
        return n;
    }

    public void setBlockBoundsBasedOnStateAndNeighbors(net.minecraft.IBlockAccess access, int x, int y, int z) {
        this.setBlockBoundsForCurrentThread(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
    }

    @Override
    public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
        return new AxisAlignedBB(x, y, z, x + 1.0D, y + 1.0D, z + 1.0D);
    }

    public Icon getBlockTexture(net.minecraft.IBlockAccess access, int x, int y, int z, int side) {
        return this.blockIcon;
    }

    public static boolean isPipeBlock(int id) {
        return instance != null && id == instance.blockID;
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);
        TileEntityPipe.bumpVersion(world);
        invalidateAround(world, x, y, z);
    }

    @Override
    public boolean onNeighborBlockChange(World world, int x, int y, int z, int blockId) {
        boolean ret = super.onNeighborBlockChange(world, x, y, z, blockId);
        TileEntityPipe.bumpVersion(world);
        invalidateAt(world, x, y, z);
        return ret;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int blockId, int metadata) {
        if (!world.isRemote && world.getGameRules().getGameRuleBooleanValue("doTileDrops")) {
            TileEntity te = world.getBlockTileEntity(x, y, z);
            if (te instanceof TileEntityPipe) {
                TileEntityPipe pipe = (TileEntityPipe) te;
                for (int i = 0; i < 6; ++i) {
                    ItemStack filter = pipe.getFaceFilter(i);
                    if (filter == null) continue;
                    EntityItem entity = new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, filter.copy());
                    entity.delayBeforeCanPickup = 10;
                    world.spawnEntityInWorld(entity);
                }
            }
        }
        TileEntityPipe.bumpVersion(world);
        invalidateAround(world, x, y, z);
        super.breakBlock(world, x, y, z, blockId, metadata);
    }

    private static void invalidateAt(World world, int x, int y, int z) {
        if (world == null) return;
        TileEntity te = world.getBlockTileEntity(x, y, z);
        if (te instanceof TileEntityPipe) ((TileEntityPipe) te).invalidateNetworkCache();
    }

    private static void invalidateAround(World world, int x, int y, int z) {
        invalidateAt(world, x, y, z);
        invalidateAt(world, x + 1, y, z);
        invalidateAt(world, x - 1, y, z);
        invalidateAt(world, x, y + 1, z);
        invalidateAt(world, x, y - 1, z);
        invalidateAt(world, x, y, z + 1);
        invalidateAt(world, x, y, z - 1);
    }
}
