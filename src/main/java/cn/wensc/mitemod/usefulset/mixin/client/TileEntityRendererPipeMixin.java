package cn.wensc.mitemod.usefulset.mixin.client;

import cn.wensc.mitemod.usefulset.render.TileEntityPipeRenderer;
import cn.wensc.mitemod.usefulset.tileentity.TileEntityPipe;
import net.minecraft.TileEntityRenderer;
import net.minecraft.TileEntitySpecialRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/** 在 TileEntityRenderer 构造时注册管道 TESR。 */
@Mixin(TileEntityRenderer.class)
public abstract class TileEntityRendererPipeMixin {
    @Shadow private Map specialRendererMap;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void usefulSet$registerPipeRenderer(CallbackInfo ci) {
        TileEntitySpecialRenderer renderer = new TileEntityPipeRenderer();
        renderer.setTileEntityRenderer((TileEntityRenderer) (Object) this);
        this.specialRendererMap.put(TileEntityPipe.class, renderer);
    }
}
