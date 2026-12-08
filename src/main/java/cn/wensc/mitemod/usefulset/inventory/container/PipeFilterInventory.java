package cn.wensc.mitemod.usefulset.inventory.container;

import cn.wensc.mitemod.usefulset.register.UsefulSetItems;
import cn.wensc.mitemod.usefulset.tileentity.TileEntityPipe;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;

/** 绑定到管道某一面的单格 IInventory。 */
public class PipeFilterInventory implements IInventory {
    private final TileEntityPipe pipe;
    private final int face;

    public PipeFilterInventory(TileEntityPipe pipe, int face) {
        this.pipe = pipe;
        this.face = face;
    }

    public int getSizeInventory() {
        return 1;
    }

    public ItemStack getStackInSlot(int i) {
        return i == 0 ? pipe.getFaceFilter(face) : null;
    }

    public ItemStack decrStackSize(int i, int amount) {
        if (i != 0) return null;
        ItemStack s = pipe.getFaceFilter(face);
        if (s == null) return null;
        ItemStack ret;
        if (s.stackSize <= amount) {
            ret = s;
            pipe.setFaceFilter(face, null);
        } else {
            ret = s.splitStack(amount);
            pipe.setFaceFilter(face, s.stackSize == 0 ? null : s);
        }
        return ret;
    }

    public ItemStack getStackInSlotOnClosing(int i) {
        return null;
    }

    public void setInventorySlotContents(int i, ItemStack stack) {
        if (i == 0) pipe.setFaceFilter(face, stack);
    }

    public String getCustomNameOrUnlocalized() {
        return "container.pipeFilter";
    }

    public boolean hasCustomName() {
        return false;
    }

    public int getInventoryStackLimit() {
        return 1;
    }

    public void onInventoryChanged() {
    }

    public boolean isUseableByPlayer(EntityPlayer player) {
        return true;
    }

    public void openChest() {
    }

    public void closeChest() {
    }

    public void destroyInventory() {
    }

    public boolean isItemValidForSlot(int i, ItemStack stack) {
        return i == 0 && stack != null && stack.itemID == UsefulSetItems.filter.itemID;
    }
}
