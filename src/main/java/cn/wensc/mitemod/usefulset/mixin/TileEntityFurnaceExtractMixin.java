package cn.wensc.mitemod.usefulset.mixin;

import net.minecraft.ItemBucket;
import net.minecraft.ItemStack;
import net.minecraft.TileEntityFurnace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 照搬源码工程 TileEntityFurnace.canExtractItem：
 * 自动化（管道/漏斗）只允许抽出 OUTPUT 槽的产物；
 * FUEL 槽里燃烧后留下的空桶是唯一例外，避免桶卡在燃料槽。
 * FML 目标环境保留的是原版实现（侧面可抽任意槽），这里覆盖回来。
 */
@Mixin(TileEntityFurnace.class)
public class TileEntityFurnaceExtractMixin {
    private static final int INPUT = 0;
    private static final int FUEL = 1;
    private static final int OUTPUT = 2;

    @Inject(method = "canExtractItem", at = @At("HEAD"), cancellable = true)
    private void usefulSet$onlyOutputSlot(int slot, ItemStack stack, int side,
                                          CallbackInfoReturnable<Boolean> cir) {
        if (slot == OUTPUT) {
            cir.setReturnValue(true);
        } else if (slot == FUEL && stack != null && stack.getItem() instanceof ItemBucket) {
            cir.setReturnValue(((ItemBucket) stack.getItem()).isEmpty());
        } else {
            cir.setReturnValue(false);
        }
    }
}
