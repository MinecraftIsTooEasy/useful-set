package cn.wensc.mitemod.usefulset.inventory.container;

import cn.wensc.mitemod.usefulset.register.UsefulSetItems;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.Slot;

public class SlotHopperFilter extends Slot {
    public SlotHopperFilter(IInventory inventory, int index, int x, int y) {
        super(inventory, index, x, y);
    }

    @Override
    public int getSlotStackLimit() {
        return 1;
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return stack != null && stack.itemID == UsefulSetItems.filter.itemID;
    }
}
