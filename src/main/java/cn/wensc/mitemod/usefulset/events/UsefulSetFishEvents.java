package cn.wensc.mitemod.usefulset.events;

import cn.wensc.mitemod.usefulset.UsefulSetInit;
import cn.wensc.mitemod.usefulset.entity.EntityMinecartTreeController;
import cn.wensc.mitemod.usefulset.register.UsefulSetBlocks;
import cn.wensc.mitemod.usefulset.register.UsefulSetItems;
import cn.wensc.mitemod.usefulset.tileentity.TileEntityPipe;
import com.google.common.eventbus.Subscribe;
import net.minecraft.RenderMinecart;
import net.xiaoyu233.fml.FishModLoader;
import net.xiaoyu233.fml.reload.event.EntityRegisterEvent;
import net.xiaoyu233.fml.reload.event.EntityRendererRegistryEvent;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.event.TileEntityRegisterEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

public class UsefulSetFishEvents {
    @Subscribe
    public void onItemRegister(ItemRegistryEvent event) {
        UsefulSetBlocks.registerBlocks(event);
        UsefulSetItems.registerItems(event);
    }

    @Subscribe
    public void onEntityRegister(EntityRegisterEvent event) {
        event.register(EntityMinecartTreeController.class, UsefulSetInit.MOD_ID,
                "tree_controller_minecart", IdUtil.getNextEntityID(), 0xffffff, 0xcccccc);
    }

    @Subscribe
    public void onTileEntityRegister(TileEntityRegisterEvent event) {
        event.register(TileEntityPipe.class, "UsefulSetPipe");
    }

    @Subscribe
    public void onRenderRegister(EntityRendererRegistryEvent event) {
        if (!FishModLoader.isServer()) {
            event.register(EntityMinecartTreeController.class, new RenderMinecart());
        }
    }
}
