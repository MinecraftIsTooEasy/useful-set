package cn.wensc.mitemod.usefulset.register;

import cn.wensc.mitemod.usefulset.UsefulSetInit;
import cn.wensc.mitemod.usefulset.block.BlockPipe;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

public class UsefulSetBlocks {
    public static final BlockPipe pipe = new BlockPipe(getNextBlockID());

    private static int getNextBlockID() {
        return IdUtil.getNextBlockID();
    }

    public static void registerBlocks(ItemRegistryEvent event) {
        event.registerItemBlock(UsefulSetInit.MOD_ID,
                UsefulSetInit.RESOURCE_PREFIX + "pipe", "pipe", pipe);
        pipe.setUnlocalizedName("pipe");
    }
}
