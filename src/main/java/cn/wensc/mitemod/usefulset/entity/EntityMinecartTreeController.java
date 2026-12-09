package cn.wensc.mitemod.usefulset.entity;

import cn.wensc.mitemod.usefulset.register.UsefulSetItems;
import cn.wensc.mitemod.usefulset.tileentity.TileEntityPipe;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockInfo;
import net.minecraft.DamageSource;
import net.minecraft.EntityItem;
import net.minecraft.EntityMinecartContainer;
import net.minecraft.Facing;
import net.minecraft.Hopper;
import net.minecraft.IEntitySelector;
import net.minecraft.IInventory;
import net.minecraft.ISidedInventory;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.MathHelper;
import net.minecraft.NBTTagCompound;
import net.minecraft.TileEntity;
import net.minecraft.TileEntityHopper;
import net.minecraft.World;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static net.minecraft.TileEntityHopper.insertStack;

/** 逐行照搬源码 EntityMinecartTreeController。 */
public class EntityMinecartTreeController extends EntityMinecartContainer implements Hopper, ISidedInventory {
    private int transferTicker = -1;
    private boolean powered = false;
    private int destoryCount = 0;

    private static final Block SECONDARY_SAPLING = optionalBlock("sapling1");
    private static final Block SECONDARY_WOOD = optionalBlock("wood1");
    // Extreme 的新木头/树苗（软依赖，未安装时为 null）
    private static final Block EXTREME_WOOD = optionalExternalBlock(
            "cn.wensc.mitemod.extreme.register.EXBlocksRegistryInit", "woodEX");
    private static final Block EXTREME_SAPLING = optionalExternalBlock(
            "cn.wensc.mitemod.extreme.register.EXBlocksRegistryInit", "saplingEX");

    public EntityMinecartTreeController(World par1World) {
        super(par1World);
    }

    public EntityMinecartTreeController(World par1World, double par2, double par4, double par6) {
        super(par1World, par2, par4, par6);
    }

    private static Block optionalBlock(String name) {
        try {
            Field field = Block.class.getField(name);
            return (Block) field.get(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** 反射读取外部 mod 的方块字段，未安装该 mod 时返回 null，不产生硬依赖。 */
    private static Block optionalExternalBlock(String className, String fieldName) {
        try {
            Field field = Class.forName(className).getField(fieldName);
            return (Block) field.get(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ---------- 源码 L42-59 ----------
    public boolean transferItemsFromAboveChestOrAround() {
        if (TileEntityHopper.getInventoryAboveHopper(this) != null
                && TileEntityHopper.suckItemsIntoHopper(this)) {
            return true;
        } else {
            List var1 = this.worldObj.selectEntitiesWithinAABB(EntityItem.class,
                    this.boundingBox.expand(5d, 2d, 5d), IEntitySelector.selectAnything);
            if (var1.size() > 0) {
                TileEntityHopper.insertStackFromEntity(this, (EntityItem) var1.get(0));
            }
            return false;
        }
    }

    // ---------- 源码 L64-104 ----------
    private boolean insertItemToInventory() {
        int var8 = MathHelper.floor_double(this.posX);
        int var9 = MathHelper.floor_double(this.posY - 1d);
        int var10 = MathHelper.floor_double(this.posZ);
        TileEntity var11 = worldObj.getBlockTileEntity(var8, var9, var10);
        IInventory var1 = var11 instanceof TileEntityHopper ? (IInventory) var11 : null;

        if (var1 == null) {
            return false;
        } else {
            for (int var2 = 0; var2 < this.getSizeInventory(); ++var2) {
                if (this.getStackInSlot(var2) != null) {
                    ItemStack var3 = this.getStackInSlot(var2).copy();
                    if (!isSapling(var3)) {
                        if (var1 instanceof TileEntityHopper && !canSuck(var1, var3)) {
                            continue;
                        }
                        ItemStack var4 = insertStack(var1, this.decrStackSize(var2, var3.stackSize),
                                Facing.oppositeSide[0]);
                        if (var4 == null || var4.stackSize == 0) {
                            var1.onInventoryChanged();
                            return true;
                        }
                        this.setInventorySlotContents(var2, var4);
                    }
                }
            }
            return false;
        }
    }

    /** 对应源码工程 TileEntityHopper.canSuckItem（目标环境原版没有该方法）。 */
    private static boolean canSuck(IInventory inventory, ItemStack stack) {
        if (stack == null) return true;
        ItemStack filter = inventory.getStackInSlot(inventory.getSizeInventory() - 1);
        List<ItemStack> items = TileEntityPipe.getFilterItems(filter);
        if (items.isEmpty()) return true;
        for (ItemStack f : items) {
            if (f != null && f.getItem() == stack.getItem()
                    && f.getItemSubtype() == stack.getItemSubtype()) return true;
        }
        return false;
    }

    // ---------- 源码 L106-129 ----------
    public boolean checkHaveSpace() {
        for (int var2 = 0; var2 < this.getSizeInventory(); ++var2) {
            if (this.getStackInSlot(var2) == null) return true;
        }
        return false;
    }

    @Override
    public void onInventoryChanged() {
        if (!this.checkHaveSpace()) {
            for (int var2 = 0; var2 < this.getSizeInventory(); ++var2) {
                ItemStack var3 = this.getStackInSlot(var2);
                if (var3 != null && (isSapling(var3) || isWood(var3) || var3.getItem() == Item.stick)) {
                    this.setInventorySlotContents(var2, null);
                }
            }
        }
    }

    // ---------- 源码 L134-164 ----------
    @Override
    public void onUpdate() {
        super.onUpdate();

        if (!this.worldObj.isRemote && this.isEntityAlive() && powered) {
            --this.transferTicker;
            if (!this.canTransfer()) {
                this.setTransferTicker(0);

                if (this.ticksExisted % 20 == 0) {
                    this.cuttingTree();
                }
                if (this.transferItemsFromAboveChestOrAround()) {
                    this.setTransferTicker(4);
                    this.onInventoryChanged();
                } else if (this.plantTrees()) {
                    this.setTransferTicker(8);
                    this.onInventoryChanged();
                } else {
                    boolean var1 = this.insertItemToInventory();
                    if (var1) {
                        this.setTransferTicker(4);
                        this.onInventoryChanged();
                    }
                }
            }
        }
    }

    // ---------- 源码 L166-305 ----------
    private static final int MAX_WOOD_TO_CUT = 8192;

    private boolean isWood(Block block) {
        if (block == null) return false;
        return block == Block.wood || block == SECONDARY_WOOD || block == EXTREME_WOOD;
    }

    /** 从 ItemStack 取回 Block 对象引用，避免依赖动态变化的 blockID。 */
    private static Block getBlockFromStack(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof net.minecraft.ItemBlock)) return null;
        return ((net.minecraft.ItemBlock) stack.getItem()).getBlock();
    }

    private static boolean isWood(ItemStack stack) {
        Block block = getBlockFromStack(stack);
        if (block == null) return false;
        return block == Block.wood || block == SECONDARY_WOOD || block == EXTREME_WOOD;
    }

    private static boolean isSapling(ItemStack stack) {
        Block block = getBlockFromStack(stack);
        if (block == null) return false;
        return block == Block.sapling || block == SECONDARY_SAPLING || block == EXTREME_SAPLING;
    }

    private static String blockKey(int x, int y, int z) {
        return x + ":" + y + ":" + z;
    }

    private List<int[]> findNearbyWood() {
        // 源码用 getBlocksOccupied(3f,1f,3f,3f,false)，目标环境无该 API，等价扫描
        List<int[]> wood = new ArrayList<int[]>();
        int cx = MathHelper.floor_double(this.posX);
        int cy = MathHelper.floor_double(this.posY);
        int cz = MathHelper.floor_double(this.posZ);
        for (int dx = -3; dx <= 3; ++dx) {
            for (int dy = -1; dy <= 1; ++dy) {
                for (int dz = -3; dz <= 3; ++dz) {
                    int x = cx + dx, y = cy + dy, z = cz + dz;
                    if (isWood(this.worldObj.getBlock(x, y, z))) wood.add(new int[]{x, y, z});
                }
            }
        }
        return wood;
    }

    public boolean checkNearbyWood() {
        return !this.findNearbyWood().isEmpty();
    }

    public void cuttingTree() {
        List<int[]> seeds = this.findNearbyWood();
        if (seeds.isEmpty()) return;

        Set<String> visited = new HashSet<String>();
        Deque<int[]> stack = new ArrayDeque<int[]>();
        for (int[] pos : seeds) {
            if (visited.add(blockKey(pos[0], pos[1], pos[2]))) stack.push(pos);
        }

        int cut_count = 0;
        while (!stack.isEmpty() && cut_count < MAX_WOOD_TO_CUT) {
            int[] pos = stack.pop();
            int x = pos[0], y = pos[1], z = pos[2];
            Block block = worldObj.getBlock(x, y, z);
            if (!isWood(block)) continue;

            BlockBreakInfo info = new BlockBreakInfo(worldObj, x, y, z)
                    .setBlock(block, worldObj.getBlockMetadata(x, y, z));
            worldObj.destroyBlock(info, true);
            ++cut_count;

            for (int dx = -1; dx <= 1; ++dx) {
                for (int dy = -1; dy <= 1; ++dy) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        int nx = x + dx, ny = y + dy, nz = z + dz;
                        String neighbor_key = blockKey(nx, ny, nz);
                        if (visited.contains(neighbor_key)) continue;
                        if (isWood(worldObj.getBlock(nx, ny, nz))) {
                            visited.add(neighbor_key);
                            stack.push(new int[]{nx, ny, nz});
                        }
                    }
                }
            }
        }
    }

    public boolean plantTrees() {
        boolean result = false;
        for (int var2 = 0; var2 < this.getSizeInventory(); ++var2) {
            if (this.getStackInSlot(var2) != null) {
                ItemStack var3 = this.getStackInSlot(var2).copy();
                if (var3.stackSize > 0 && isSapling(var3)) {
                    // 源码用 getBlocksOccupied(1f,1f,1f,1f,false)，等价扫描
                    int cx = MathHelper.floor_double(this.posX);
                    int cy = MathHelper.floor_double(this.posY);
                    int cz = MathHelper.floor_double(this.posZ);
                    for (int dx = -1; dx <= 1; ++dx) {
                        for (int dz = -1; dz <= 1; ++dz) {
                            if (var3.stackSize <= 0) break;
                            int x = cx + dx, y = cy - 1, z = cz + dz;
                            Block ground = worldObj.getBlock(x, y, z);
                            if (ground == null || (ground != Block.dirt && ground != Block.grass)) continue;
                            if (worldObj.getBlockId(x, y + 1, z) == 0) {
                                worldObj.setBlock(x, y + 1, z, var3.itemID, var3.getItemSubtype(), 3);
                                --var3.stackSize;
                                result = true;
                            }
                        }
                    }
                    if (var3.stackSize == 0) var3 = null;
                    this.setInventorySlotContents(var2, var3);
                }
            }
        }
        return result;
    }

    // ---------- 源码 L310-318 ----------
    public void updateOnTrack(int par1, int par2, int par3, double par4, double par6, int par8, int par9) {
        super.updateOnTrack(par1, par2, par3, par4, par6, par8, par9);
        this.powered = (par9 & 8) != 0;
    }

    public void setTransferTicker(int par1) {
        this.transferTicker = par1;
    }

    public boolean canTransfer() {
        return this.transferTicker > 0;
    }

    // ---------- 源码 L336-339：只调 super，掉落逻辑在 EntityMinecart.killMinecart 中 ----------
    @Override
    public void killMinecart(DamageSource par1DamageSource) {
        super.killMinecart(par1DamageSource);
    }

    // ---------- 源码 L344-437 ----------
    @Override
    public int getSizeInventory() {
        return 27;
    }

    public int getMinecartType() {
        return 6;
    }

    @Override
    public float getBrightness(float par1) {
        return 1f;
    }

    public Block getDisplayTile() {
        return Block.sapling;
    }

    public int getDefaultDisplayTileOffset() {
        return 8;
    }

    public Item getModelItem() {
        return UsefulSetItems.treeControllerMinecart;
    }

    @Override
    public World getWorldObj() {
        return this.worldObj;
    }

    public double getXPos() { return this.posX; }
    public double getYPos() { return this.posY; }
    public double getZPos() { return this.posZ; }
    public int getX() { return MathHelper.floor_double(this.posX); }
    public int getY() { return MathHelper.floor_double(this.posY); }
    public int getZ() { return MathHelper.floor_double(this.posZ); }

    @Override
    public int[] getAccessibleSlotsFromSide(int var1) {
        return new int[]{0, 1, 2, 3, 4};
    }

    @Override
    public boolean canInsertItem(int var1, ItemStack var2, int var3) {
        return true;
    }

    @Override
    public boolean canExtractItem(int var1, ItemStack var2, int var3) {
        if (isSapling(var2)) return false;
        return true;
    }

    // ---------- NBT：DestoryCount（源码在 EntityMinecart 中读写） ----------
    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        if (nbt.hasKey("DestoryCount")) this.destoryCount = nbt.getByte("DestoryCount") & 255;
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setByte("DestoryCount", (byte) this.destoryCount);
    }

    public void setDestoryCount(int count) {
        this.destoryCount = count;
    }
}
