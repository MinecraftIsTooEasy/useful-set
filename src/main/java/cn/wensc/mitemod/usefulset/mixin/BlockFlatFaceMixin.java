package cn.wensc.mitemod.usefulset.mixin;

import net.minecraft.Block;
import net.minecraft.BlockHopper;
import net.minecraft.EnumFace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 照搬源码工程 Block.isFaceFlatAndSolid：漏斗顶面视为平整实心，
 * 因此铁轨可以放在漏斗上。FML 目标环境是原版实现，缺少这个特判。
 *
 * 源码还包含 BlockGear，但 FML 目标映射中没有该类，故只迁移漏斗。
 */
@Mixin(Block.class)
public class BlockFlatFaceMixin {
    @Inject(method = "isFaceFlatAndSolid", at = @At("HEAD"), cancellable = true)
    private void usefulSet$hopperTopIsFlat(int metadata, EnumFace face,
                                           CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof BlockHopper) {
            cir.setReturnValue(true);
        }
    }
}
