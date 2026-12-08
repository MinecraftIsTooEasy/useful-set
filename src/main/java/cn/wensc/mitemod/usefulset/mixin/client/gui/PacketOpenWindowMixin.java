package cn.wensc.mitemod.usefulset.mixin.client.gui;

import cn.wensc.mitemod.usefulset.UsefulSetInit;
import cn.wensc.mitemod.usefulset.gui.GuiFilter;
import cn.wensc.mitemod.usefulset.gui.GuiPipeFilter;
import cn.wensc.mitemod.usefulset.inventory.InventoryFilter;
import cn.wensc.mitemod.usefulset.inventory.container.ContainerFilter;
import cn.wensc.mitemod.usefulset.inventory.container.ContainerPipeFilter;
import cn.wensc.mitemod.usefulset.tileentity.TileEntityPipe;
import net.minecraft.Container;
import net.minecraft.EntityClientPlayerMP;
import net.minecraft.Minecraft;
import net.minecraft.Packet100OpenWindow;
import net.minecraft.TileEntity;
import net.minecraft.WorldClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Packet100OpenWindow.class)
public class PacketOpenWindowMixin {
    @Shadow public int inventoryType;
    @Shadow public int windowId;
    @Shadow public String windowTitle;
    @Shadow public boolean useProvidedWindowTitle;
    @Shadow public int x;
    @Shadow public int y;
    @Shadow public int z;

    private boolean isPipeFilterWindow() {
        return this.inventoryType >= UsefulSetInit.PIPE_FILTER_WINDOW_TYPE
                && this.inventoryType < UsefulSetInit.PIPE_FILTER_WINDOW_TYPE + 6;
    }

    @Inject(method = "hasCoords", at = @At("HEAD"), cancellable = true)
    private void usefulSet$hasCoords(CallbackInfoReturnable<Boolean> cir) {
        if (this.isPipeFilterWindow()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "handleOpenWindow", at = @At("HEAD"), cancellable = true)
    private void usefulSet$openGui(EntityClientPlayerMP player, CallbackInfo ci) {
        if (this.inventoryType == UsefulSetInit.FILTER_WINDOW_TYPE) {
            InventoryFilter inventory = new InventoryFilter(player.getHeldItemStack());
            ContainerFilter container = new ContainerFilter(player, inventory);
            player.openContainer = container;
            container.windowId = this.windowId;
            Minecraft.getMinecraft().displayGuiScreen(new GuiFilter(player, inventory, container));
            ci.cancel();
        } else if (this.isPipeFilterWindow()) {
            int face = this.inventoryType - UsefulSetInit.PIPE_FILTER_WINDOW_TYPE;
            WorldClient world = player.worldObj.getAsWorldClient();
            TileEntity te = world.getBlockTileEntity(this.x, this.y, this.z);
            if (!(te instanceof TileEntityPipe)) return;
            TileEntityPipe pipe = (TileEntityPipe) te;
            Container container = new ContainerPipeFilter(player, pipe, face);
            player.openContainer = container;
            container.windowId = this.windowId;
            Minecraft.getMinecraft().displayGuiScreen(new GuiPipeFilter(player, pipe, face,
                    (ContainerPipeFilter) container));
            ci.cancel();
        }
    }
}
