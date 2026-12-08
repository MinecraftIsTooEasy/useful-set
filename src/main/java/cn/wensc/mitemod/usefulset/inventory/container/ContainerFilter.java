package cn.wensc.mitemod.usefulset.inventory.container;

import net.minecraft.Container;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.Slot;

public class ContainerFilter extends Container {
    private final IInventory lowerChestInventory;
    private final int numRows;

    public ContainerFilter(EntityPlayer player, IInventory inventory) {
        super(player);
        this.lowerChestInventory = inventory;
        this.numRows = inventory.getSizeInventory() / 9;
        inventory.openChest();
        int offset = (this.numRows - 4) * 18;

        for (int row = 0; row < this.numRows; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlotToContainer(new SlotFilter(inventory, col + row * 9,
                        8 + col * 18, 18 + row * 18));
            }
        }
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlotToContainer(new Slot(player.inventory, col + row * 9 + 9,
                        8 + col * 18, 103 + row * 18 + offset));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlotToContainer(new Slot(player.inventory, col, 8 + col * 18, 161 + offset));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.lowerChestInventory.isUseableByPlayer(player);
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        this.lowerChestInventory.closeChest();
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        return null;
    }
}
