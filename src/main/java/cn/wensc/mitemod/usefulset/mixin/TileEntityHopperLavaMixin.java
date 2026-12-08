package cn.wensc.mitemod.usefulset.mixin;

import cn.wensc.mitemod.usefulset.register.UsefulSetItems;
import net.minecraft.Block;
import net.minecraft.ItemStack;
import net.minecraft.TileEntityHopper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 照搬 TileEntityHopper.isLavaAboveHopperThenInsertIt：
 * 漏斗正上方是静止岩浆时，把「管道岩浆」放进过滤槽前的一格（槽 4）。
 * 燃料被下游消耗后下一 tick 再次生成，岩浆本身不会被消耗。
 */
@Mixin(TileEntityHopper.class)
public class TileEntityHopperLavaMixin {
    @Inject(method = "updateEntity", at = @At("HEAD"))
    private void usefulSet$lavaFuel(CallbackInfo ci) {
        TileEntityHopper hopper = (TileEntityHopper) (Object) this;
        net.minecraft.World world = hopper.getWorldObj();
        if (world == null || world.isRemote) return;

        Block above = world.getBlock(hopper.xCoord, hopper.yCoord + 1, hopper.zCoord);
        if (above == null || above.blockID != Block.lavaStill.blockID) return;

        int slot = hopper.getSizeInventory() - 2;
        if (hopper.getStackInSlot(slot) == null) {
            hopper.setInventorySlotContents(slot, new ItemStack(UsefulSetItems.lavaInPipes));
        }
    }
}
