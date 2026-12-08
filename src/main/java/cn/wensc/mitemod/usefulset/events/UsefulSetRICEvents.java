package cn.wensc.mitemod.usefulset.events;

import cn.wensc.mitemod.usefulset.register.UsefulSetItems;
import cn.wensc.mitemod.usefulset.tileentity.TileEntityPipe;
import moddedmite.rustedironcore.api.RicRegistry;
import moddedmite.rustedironcore.api.event.Handlers;
import moddedmite.rustedironcore.property.ItemProperties;

public class UsefulSetRICEvents {
    public static void register() {
        // 客户端 NetClientHandler 只接受注册过的 actionType，否则描述包会被直接丢弃
        TileEntityPipe.descriptionAction = RicRegistry.getInstance().registerTileEntityData(TileEntityPipe.class);

        // 照搬 ItemLavaInPipes: getBurnTime() = 3200, getHeatLevel() = 3
        Handlers.PropertiesRegistry.register(() -> {
            ItemProperties.BurnTime.register(UsefulSetItems.lavaInPipes, 3200);
            ItemProperties.HeatLevel.register(UsefulSetItems.lavaInPipes, 3);
        });
        Handlers.Crafting.register(UsefulSetItems::registerRecipes);
    }
}
