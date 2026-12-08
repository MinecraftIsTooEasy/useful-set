package cn.wensc.mitemod.usefulset.mixin;

import cn.wensc.mitemod.usefulset.register.UsefulSetItems;
import net.minecraft.InventoryPlayer;
import net.minecraft.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 照搬 InventoryPlayer：管道岩浆不能直接放进玩家背包。 */
@Mixin(InventoryPlayer.class)
public class InventoryPlayerLavaMixin {
    @Inject(method = "setInventorySlotContents", at = @At("HEAD"), cancellable = true)
    private void usefulSet$blockLavaItem(int index, ItemStack stack, CallbackInfo ci) {
        if (stack != null && stack.getItem() == UsefulSetItems.lavaInPipes) {
            ci.cancel();
        }
    }
}
