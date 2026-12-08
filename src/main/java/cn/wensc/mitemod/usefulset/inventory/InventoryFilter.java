package cn.wensc.mitemod.usefulset.inventory;

import net.minecraft.InventoryBasic;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;

/** 过滤器物品的 27 格背包，内容序列化到 ItemStack 的 stackTagCompound["Items"]。 */
public class InventoryFilter extends InventoryBasic {
    private final ItemStack bagStack;

    public InventoryFilter(ItemStack stack) {
        super("container.filter", false, 3 * 9);
        this.bagStack = stack;
    }

    public void loadInventoryFromNBT(NBTTagList list) {
        for (int i = 0; i < this.getSizeInventory(); ++i) {
            this.setInventorySlotContents(i, null);
        }
        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound c = (NBTTagCompound) list.tagAt(i);
            int slot = c.getByte("Slot") & 255;
            if (slot >= 0 && slot < this.getSizeInventory()) {
                this.setInventorySlotContents(slot, ItemStack.loadItemStackFromNBT(c));
            }
        }
    }

    public NBTTagList saveInventoryToNBT() {
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < this.getSizeInventory(); ++i) {
            ItemStack stack = this.getStackInSlot(i);
            if (stack == null) continue;
            NBTTagCompound c = new NBTTagCompound();
            c.setByte("Slot", (byte) i);
            stack.writeToNBT(c);
            list.appendTag(c);
        }
        return list;
    }

    @Override
    public void openChest() {
        super.openChest();
        if (bagStack == null) return;
        if (bagStack.stackTagCompound == null) {
            bagStack.stackTagCompound = new NBTTagCompound();
        }
        if (bagStack.stackTagCompound.hasKey("Items")) {
            this.loadInventoryFromNBT(bagStack.stackTagCompound.getTagList("Items"));
        } else {
            bagStack.stackTagCompound.setTag("Items", new NBTTagList());
        }
    }

    @Override
    public void closeChest() {
        super.closeChest();
        if (bagStack == null) return;
        if (bagStack.stackTagCompound == null) {
            bagStack.stackTagCompound = new NBTTagCompound();
        }
        bagStack.stackTagCompound.setTag("Items", this.saveInventoryToNBT());
    }
}
