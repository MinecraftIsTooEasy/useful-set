package cn.wensc.mitemod.usefulset.mixin.entity;

import cn.wensc.mitemod.usefulset.UsefulSetInit;
import cn.wensc.mitemod.usefulset.api.IUsefulSetPlayer;
import cn.wensc.mitemod.usefulset.inventory.InventoryFilter;
import cn.wensc.mitemod.usefulset.inventory.container.ContainerFilter;
import cn.wensc.mitemod.usefulset.inventory.container.ContainerPipeFilter;
import cn.wensc.mitemod.usefulset.tileentity.TileEntityPipe;
import net.minecraft.Container;
import net.minecraft.EntityPlayer;
import net.minecraft.NetServerHandler;
import net.minecraft.Packet100OpenWindow;
import net.minecraft.ServerPlayer;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends EntityPlayer implements IUsefulSetPlayer {
    @Shadow public NetServerHandler playerNetServerHandler;
    @Shadow private int currentWindowId;
    @Shadow protected abstract void incrementWindowID();
    @Shadow public abstract void sendContainerAndContentsToPlayer(Container container, List list);

    public ServerPlayerMixin(World world, String name) {
        super(world, name);
    }

    @Override
    public void displayGUIFilter() {
        InventoryFilter inventory = new InventoryFilter(this.getHeldItemStack());
        Container container = new ContainerFilter(this, inventory);
        this.incrementWindowID();
        this.playerNetServerHandler.sendPacketToPlayer(new Packet100OpenWindow(
                this.currentWindowId, UsefulSetInit.FILTER_WINDOW_TYPE,
                inventory.getCustomNameOrUnlocalized(), container.inventorySlots.size(), false));
        this.openContainer = container;
        this.openContainer.windowId = this.currentWindowId;
        this.sendContainerAndContentsToPlayer(container, container.getInventory());
    }

    @Override
    public void displayGUIPipeFilter(TileEntityPipe pipe, int face) {
        Container container = new ContainerPipeFilter(this, pipe, face);
        this.incrementWindowID();
        // 目标映射的 Packet100OpenWindow 没有 setFace；用窗口类型编码面号
        this.playerNetServerHandler.sendPacketToPlayer(new Packet100OpenWindow(
                this.currentWindowId, UsefulSetInit.PIPE_FILTER_WINDOW_TYPE + face,
                "管道过滤器", container.inventorySlots.size(), true)
                .setCoords(pipe));
        this.openContainer = container;
        this.openContainer.windowId = this.currentWindowId;
        this.sendContainerAndContentsToPlayer(container, container.getInventory());
    }
}
