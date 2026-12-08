package cn.wensc.mitemod.usefulset;

import cn.wensc.mitemod.usefulset.events.UsefulSetFishEvents;
import cn.wensc.mitemod.usefulset.events.UsefulSetRICEvents;
import net.fabricmc.api.ModInitializer;
import net.xiaoyu233.fml.ModResourceManager;
import net.xiaoyu233.fml.reload.event.MITEEvents;

public class UsefulSetInit implements ModInitializer {
    public static final String MOD_ID = "useful_set";
    public static final String MOD_NAME = "实用集合";
    public static final String RESOURCE_PREFIX = MOD_ID + ":";

    // 避开原版、MITE-ITE(14)、传说(30)、Extreme(15) 已占用的窗口类型
    public static final int FILTER_WINDOW_TYPE = 90;
    public static final int PIPE_FILTER_WINDOW_TYPE = 91;

    @Override
    public void onInitialize() {
        MITEEvents.MITE_EVENT_BUS.register(new UsefulSetFishEvents());
        ModResourceManager.addResourcePackDomain(MOD_ID);
        UsefulSetRICEvents.register();
    }
}
