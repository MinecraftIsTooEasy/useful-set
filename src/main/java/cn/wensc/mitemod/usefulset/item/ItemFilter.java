package cn.wensc.mitemod.usefulset.item;

import cn.wensc.mitemod.usefulset.UsefulSetInit;
import cn.wensc.mitemod.usefulset.api.IUsefulSetPlayer;
import net.minecraft.CreativeTabs;
import net.minecraft.EntityPlayer;
import net.minecraft.Item;
import net.minecraft.Material;

/** 白名单过滤器：右键打开 27 格配置界面，内容保存在物品 NBT 的 Items 列表。 */
public class ItemFilter extends Item {
    public ItemFilter(int id) {
        super(id, new Material[]{Material.paper, Material.redstone},
                UsefulSetInit.RESOURCE_PREFIX + "item_filter");
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabMisc);
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrl) {
        if (player.onServer()) {
            ((IUsefulSetPlayer) player).displayGUIFilter();
        }
        return true;
    }
}
