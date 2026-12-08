package cn.wensc.mitemod.usefulset.tileentity;

import cn.wensc.mitemod.usefulset.block.BlockPipe;
import net.minecraft.EntityXPOrb;
import net.minecraft.IInventory;
import net.minecraft.ISidedInventory;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.Packet;
import net.minecraft.Packet132TileEntityData;
import net.minecraft.TileEntity;
import net.minecraft.World;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * 单格物品管道（Pipez 风格）：六个面各自为 NONE / INPUT / OUTPUT。
 * 相邻管道通过 BFS 组成网络，坐标最低者为 master，每 4 tick 传输一次。
 * INPUT 面从相邻容器抽取，OUTPUT 面向相邻容器注入并应用该面的过滤器。
 */
public class TileEntityPipe extends TileEntity {
    private static final int[][] SIDES = {
            {0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}
    };

    public static final int MODE_NONE = 0;
    public static final int MODE_INPUT = 1;
    public static final int MODE_OUTPUT = 2;
    /** 由 RIC 分配，客户端 NetClientHandler 才会把描述包应用到我们的 TileEntity。 */
    public static int descriptionAction = 8;

    private static final WeakHashMap<World, Long> worldVersions = new WeakHashMap<World, Long>();

    private long cachedVersion = -1L;
    private PipeNetwork network;
    public boolean isMaster = false;
    private int tickCounter = 0;

    private ItemStack[] faceFilters = new ItemStack[6];
    private int[] faceModes = new int[6];

    public int getFaceMode(int face) {
        return face >= 0 && face < 6 ? this.faceModes[face] : MODE_NONE;
    }

    public void setFaceMode(int face, int mode) {
        if (face < 0 || face >= 6) return;
        if (mode != MODE_NONE && mode != MODE_INPUT && mode != MODE_OUTPUT) return;
        this.faceModes[face] = mode;
        bumpVersion(this.worldObj);
        this.invalidateNetworkCache();
        if (this.worldObj != null && !this.worldObj.isRemote) {
            this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
            // 主动推送描述包，否则客户端 TESR 不知道面模式已变化，看起来像右键无效
            this.worldObj.getAsWorldServer().sendPacketToAllNearbyPlayers(
                    this.xCoord, this.yCoord, this.zCoord, this.getDescriptionPacket(), 4096.0D);
        }
    }

    /** NONE -> INPUT -> OUTPUT -> NONE */
    public int cycleFaceMode(int face) {
        int next = (this.getFaceMode(face) + 1) % 3;
        this.setFaceMode(face, next);
        return next;
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound nbt = new NBTTagCompound();
        this.writeToNBT(nbt);
        return new Packet132TileEntityData(this.xCoord, this.yCoord, this.zCoord, descriptionAction, nbt);
    }

    public static void bumpVersion(World world) {
        if (world != null) {
            Long v = worldVersions.get(world);
            worldVersions.put(world, (v == null ? 0L : v.longValue()) + 1L);
        }
    }

    private static long getVersion(World world) {
        Long v = worldVersions.get(world);
        return v == null ? 0L : v.longValue();
    }

    public void invalidateNetworkCache() {
        this.network = null;
        this.cachedVersion = -1L;
    }

    public PipeNetwork getNetwork() {
        long v = getVersion(worldObj);
        if (this.network != null && this.cachedVersion == v) return this.network;

        PipeNetwork net = new PipeNetwork();
        Set<String> visited = new HashSet<String>();
        List<TileEntityPipe> queue = new ArrayList<TileEntityPipe>();
        queue.add(this);
        visited.add(key(xCoord, yCoord, zCoord));

        for (int i = 0; i < queue.size(); ++i) {
            TileEntityPipe p = queue.get(i);
            net.pipes.add(p);

            for (int f = 0; f < SIDES.length; ++f) {
                int[] d = SIDES[f];
                int nx = p.xCoord + d[0], ny = p.yCoord + d[1], nz = p.zCoord + d[2];
                String k = key(nx, ny, nz);
                if (visited.contains(k)) continue;

                int id = p.worldObj.getBlockId(nx, ny, nz);
                if (BlockPipe.isPipeBlock(id)) {
                    TileEntityPipe np = (TileEntityPipe) p.worldObj.getBlockTileEntity(nx, ny, nz);
                    if (np != null) {
                        visited.add(k);
                        queue.add(np);
                    }
                } else {
                    int mode = p.getFaceMode(f);
                    IInventory inv = mode == MODE_NONE ? null : getInventoryAt(p.worldObj, nx, ny, nz);
                    if (inv != null) {
                        String endpoint = key(p.xCoord, p.yCoord, p.zCoord) + ":" + f;
                        if (mode == MODE_OUTPUT) {
                            if (!net.sinkEndpoints.contains(endpoint)) {
                                net.sinks.add(new FaceSink(p, f, inv));
                                net.sinkEndpoints.add(endpoint);
                            }
                        } else if (!(inv instanceof net.minecraft.TileEntityStrongbox)) {
                            // 私人强箱只能注入，不能被管道抽走
                            if (!net.sourceEndpoints.contains(endpoint)) {
                                net.faceSources.add(new FaceSource(p, f, inv));
                                net.sourceEndpoints.add(endpoint);
                            }
                        }
                    }
                }
            }
        }

        TileEntityPipe master = null;
        for (TileEntityPipe p : net.pipes) {
            p.network = net;
            p.cachedVersion = v;
            p.isMaster = false;
            if (master == null || isLess(p, master)) master = p;
        }
        if (master != null) master.isMaster = true;

        this.network = net;
        this.cachedVersion = v;
        return net;
    }

    private static boolean isLess(TileEntityPipe a, TileEntityPipe b) {
        if (a.yCoord != b.yCoord) return a.yCoord < b.yCoord;
        if (a.xCoord != b.xCoord) return a.xCoord < b.xCoord;
        return a.zCoord < b.zCoord;
    }

    private static String key(int x, int y, int z) {
        return x + "," + y + "," + z;
    }

    public static IInventory getInventoryAt(World world, int x, int y, int z) {
        net.minecraft.TileEntity te = world.getBlockTileEntity(x, y, z);
        return te instanceof IInventory ? (IInventory) te : null;
    }

    /**
     * 从熔炉/烹饪台抽出成品时按原版漏斗方式生成经验球。
     * 通过类名判断以避免硬依赖 MITE 魔改类的映射名。
     */
    private static void spawnSmeltingXp(IInventory src, ItemStack extracted, int amount) {
        if (src == null || !(src instanceof TileEntity) || amount <= 0) return;
        String className = src.getClass().getName();
        boolean producer = className.endsWith("TileEntityFurnace") || className.endsWith("TileEntityCookerTable");
        if (!producer) return;

        int xp = extracted.getExperienceReward(amount);
        if (xp <= 0) return;

        TileEntity te = (TileEntity) src;
        World world = te.getWorldObj();
        if (world == null || world.isRemote) return;

        double x = te.xCoord + 0.5D;
        double y = te.yCoord + 0.5D;
        double z = te.zCoord + 0.5D;
        net.minecraft.Block block = world.getBlock(te.xCoord, te.yCoord, te.zCoord);
        if (block instanceof net.minecraft.BlockFurnace) {
            net.minecraft.EnumFace face = ((net.minecraft.BlockFurnace) block)
                    .getDirectionFacing(world.getBlockMetadata(te.xCoord, te.yCoord, te.zCoord)).getFace();
            int[] out = World.getNeighboringBlockCoords(te.xCoord, te.yCoord, te.zCoord, face);
            x = (double) out[0] + 0.5D;
            y = (double) out[1] + 0.5D;
            z = (double) out[2] + 0.5D;
        }

        EntityXPOrb orb = new EntityXPOrb(world, x, y, z, xp);
        orb.motionX *= 0.20000000298023224D;
        orb.motionY *= 0.20000000298023224D;
        orb.motionZ *= 0.20000000298023224D;
        world.spawnEntityInWorld(orb);
    }

    // ---------- 面过滤器 ----------

    public ItemStack getFaceFilter(int face) {
        return face >= 0 && face < 6 ? this.faceFilters[face] : null;
    }

    public void setFaceFilter(int face, ItemStack stack) {
        if (face < 0 || face >= 6) return;
        this.faceFilters[face] = stack;
        if (this.worldObj != null && !this.worldObj.isRemote) {
            this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
        }
    }

    /** 白名单：无过滤器或未配置任何物品则全部放行；只匹配物品 ID + 子类型，忽略 NBT。 */
    public boolean passesFaceFilter(int face, ItemStack item) {
        ItemStack filter = this.getFaceFilter(face);
        if (filter == null) return true;
        List<ItemStack> items = getFilterItems(filter);
        if (items.isEmpty()) return true;
        for (ItemStack fi : items) {
            if (fi != null && filterItemMatches(fi, item)) return true;
        }
        return false;
    }

    private static boolean filterItemMatches(ItemStack filterItem, ItemStack item) {
        return item != null && filterItem.getItem() == item.getItem()
                && filterItem.getItemSubtype() == item.getItemSubtype();
    }

    public static List<ItemStack> getFilterItems(ItemStack filterStack) {
        List<ItemStack> list = new ArrayList<ItemStack>();
        if (filterStack == null || filterStack.stackTagCompound == null) return list;
        NBTTagList tagList = filterStack.stackTagCompound.getTagList("Items");
        if (tagList == null) return list;
        for (int i = 0; i < tagList.tagCount(); ++i) {
            NBTTagCompound c = (NBTTagCompound) tagList.tagAt(i);
            ItemStack s = ItemStack.loadItemStackFromNBT(c);
            if (s != null) list.add(s);
        }
        return list;
    }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (worldObj == null || worldObj.isRemote) return;

        ++tickCounter;
        if (tickCounter % 4 != 0) return;

        PipeNetwork net = getNetwork();
        if (net == null || !isMaster) return;
        if (!net.sinks.isEmpty() && !net.faceSources.isEmpty()) {
            doTransfer(net.faceSources, net.sinks);
        }
    }

    private void doTransfer(List<FaceSource> sources, List<FaceSink> sinks) {
        for (FaceSource fsrc : sources) {
            IInventory src = fsrc.inv;
            if (src == null) continue;
            int size = src.getSizeInventory();
            for (int s = 0; s < size; ++s) {
                ItemStack stack = src.getStackInSlot(s);
                if (stack == null || stack.stackSize <= 0) continue;
                if (src instanceof ISidedInventory
                        && !((ISidedInventory) src).canExtractItem(s, stack, fsrc.face)) continue;

                int remaining = stack.stackSize;
                for (FaceSink fs : sinks) {
                    if (remaining <= 0) break;
                    if (fs.inv == src) continue;
                    if (!fs.pipe.passesFaceFilter(fs.face, stack)) continue;

                    ItemStack send = stack.copy();
                    send.stackSize = remaining;
                    int inserted = tryInsert(fs.inv, send);
                    if (inserted > 0) remaining -= inserted;
                }

                int moved = stack.stackSize - remaining;
                if (moved > 0) {
                    if (remaining <= 0) {
                        src.setInventorySlotContents(s, null);
                    } else {
                        stack.stackSize = remaining;
                        src.setInventorySlotContents(s, stack);
                    }
                    src.onInventoryChanged();
                    spawnSmeltingXp(src, stack, moved);
                }
            }
        }
    }

    private static boolean matches(ItemStack a, ItemStack b) {
        return a.getItem() == b.getItem() && a.getItemSubtype() == b.getItemSubtype();
    }

    private static int tryInsert(IInventory inv, ItemStack stack) {
        int toMove = stack.stackSize;
        int size = inv.getSizeInventory();

        for (int i = 0; i < size && toMove > 0; ++i) {
            ItemStack ex = inv.getStackInSlot(i);
            if (ex != null && matches(ex, stack) && inv.isItemValidForSlot(i, stack)) {
                int limit = Math.min(inv.getInventoryStackLimit(), stack.getMaxStackSize());
                int room = limit - ex.stackSize;
                if (room > 0) {
                    int move = Math.min(room, toMove);
                    ex.stackSize += move;
                    inv.setInventorySlotContents(i, ex);
                    toMove -= move;
                }
            }
        }

        for (int i = 0; i < size && toMove > 0; ++i) {
            ItemStack ex = inv.getStackInSlot(i);
            if (ex == null && inv.isItemValidForSlot(i, stack)) {
                int limit = Math.min(inv.getInventoryStackLimit(), stack.getMaxStackSize());
                int move = Math.min(limit, toMove);
                ItemStack copy = stack.copy();
                copy.stackSize = move;
                inv.setInventorySlotContents(i, copy);
                toMove -= move;
            }
        }

        if (toMove < stack.stackSize) inv.onInventoryChanged();
        return stack.stackSize - toMove;
    }

    // ---------- NBT ----------

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.network = null;
        this.cachedVersion = -1L;
        this.isMaster = false;
        this.faceFilters = new ItemStack[6];
        this.faceModes = new int[6];
        if (nbt.hasKey("FaceModes")) {
            NBTTagList modes = nbt.getTagList("FaceModes");
            for (int i = 0; i < modes.tagCount(); ++i) {
                NBTTagCompound c = (NBTTagCompound) modes.tagAt(i);
                int face = c.getByte("Face") & 255;
                if (face < 6) this.faceModes[face] = c.getByte("Mode") & 255;
            }
        }
        if (nbt.hasKey("FaceFilters")) {
            NBTTagList list = nbt.getTagList("FaceFilters");
            for (int i = 0; i < list.tagCount(); ++i) {
                NBTTagCompound c = (NBTTagCompound) list.tagAt(i);
                int face = c.getByte("Face") & 255;
                if (face >= 0 && face < 6 && c.hasKey("id")) {
                    this.faceFilters[face] = ItemStack.loadItemStackFromNBT(c);
                }
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < 6; ++i) {
            NBTTagCompound c = new NBTTagCompound();
            c.setByte("Face", (byte) i);
            if (this.faceFilters[i] != null) this.faceFilters[i].writeToNBT(c);
            list.appendTag(c);
        }
        nbt.setTag("FaceFilters", list);

        NBTTagList modeList = new NBTTagList();
        for (int i = 0; i < 6; ++i) {
            NBTTagCompound c = new NBTTagCompound();
            c.setByte("Face", (byte) i);
            c.setByte("Mode", (byte) this.faceModes[i]);
            modeList.appendTag(c);
        }
        nbt.setTag("FaceModes", modeList);
    }

    static class FaceSink {
        TileEntityPipe pipe;
        int face;
        IInventory inv;

        FaceSink(TileEntityPipe pipe, int face, IInventory inv) {
            this.pipe = pipe;
            this.face = face;
            this.inv = inv;
        }
    }

    /** 与输入端口相邻的容器，以及到达它的面。 */
    static class FaceSource {
        TileEntityPipe pipe;
        int face;
        IInventory inv;

        FaceSource(TileEntityPipe pipe, int face, IInventory inv) {
            this.pipe = pipe;
            this.face = face;
            this.inv = inv;
        }
    }

    static class PipeNetwork {
        List<TileEntityPipe> pipes = new ArrayList<TileEntityPipe>();
        List<FaceSource> faceSources = new ArrayList<FaceSource>();
        Set<String> sourceEndpoints = new HashSet<String>();
        List<FaceSink> sinks = new ArrayList<FaceSink>();
        Set<String> sinkEndpoints = new HashSet<String>();
    }
}
