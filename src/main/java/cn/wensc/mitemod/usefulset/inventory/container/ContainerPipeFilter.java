package cn.wensc.mitemod.usefulset.inventory.container;

import cn.wensc.mitemod.usefulset.register.UsefulSetItems;
import cn.wensc.mitemod.usefulset.tileentity.TileEntityPipe;
import net.minecraft.Container;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.Slot;

/** 管道单面过滤 GUI：一个过滤器槽 + 玩家背包。 */
public class ContainerPipeFilter extends Container {
    private static final int FILTER_SLOTS = 1;

    public ContainerPipeFilter(EntityPlayer player, TileEntityPipe pipe, int face) {
        super(player);
        PipeFilterInventory inv = new PipeFilterInventory(pipe, face);
        this.addSlotToContainer(new SlotHopperFilter(inv, 0, 80, 35));

        int top = 84;
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlotToContainer(new Slot(player.inventory, col + row * 9 + 9,
                        8 + col * 18, top + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlotToContainer(new Slot(player.inventory, col, 8 + col * 18, top + 58));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return true;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack ret = null;
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;

        ItemStack cur = slot.getStack();
        ret = cur.copy();
        if (index < FILTER_SLOTS) {
            if (!this.mergeItemStack(cur, FILTER_SLOTS, this.inventorySlots.size(), true)) return null;
        } else {
            if (cur.itemID != UsefulSetItems.filter.itemID) return null;
            if (!this.mergeItemStack(cur, 0, FILTER_SLOTS, false)) return null;
        }

        if (cur.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }
        return ret;
    }
}
