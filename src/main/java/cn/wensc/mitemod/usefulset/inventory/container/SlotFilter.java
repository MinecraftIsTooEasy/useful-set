package cn.wensc.mitemod.usefulset.inventory.container;

import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.Slot;

/**
 * 过滤器配置槽：放入时强制为数量 1 且保留子类型，取出时直接清空。
 * 与源源码行为一致（isItemValid 返回 false 但已写入槽位）。
 */
public class SlotFilter extends Slot {
    public SlotFilter(IInventory inventory, int index, int x, int y) {
        super(inventory, index, x, y);
    }

    @Override
    public int getSlotStackLimit() {
        return 1;
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        if (stack != null) {
            this.putStack(new ItemStack(stack.itemID, 1, stack.getItemSubtype()));
        }
        return false;
    }

    @Override
    public boolean canTakeStack(EntityPlayer player) {
        if (this.getHasStack()) this.putStack(null);
        return false;
    }
}
