package cn.wensc.mitemod.usefulset.item;

import cn.wensc.mitemod.usefulset.UsefulSetInit;
import net.minecraft.CreativeTabs;
import net.minecraft.EnumChatFormatting;
import net.minecraft.EntityPlayer;
import net.minecraft.I18n;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Slot;

import java.util.List;

/**
 * 管道扳手：实际交互在 BlockPipe 中——右键循环面模式，左键拆除管道并掉落过滤器。
 */
public class ItemPipeWrench extends Item {
    public ItemPipeWrench(int id) {
        super(id, new Material[]{Material.iron, Material.wood},
                UsefulSetInit.RESOURCE_PREFIX + "pipe_wrench");
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabMisc);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean extended, Slot slot) {
        super.addInformation(stack, player, info, extended, slot);
        info.add("");
        info.add(EnumChatFormatting.LIGHT_PURPLE + I18n.getString("item.pipe_wrench.tooltip.right"));
        info.add(EnumChatFormatting.GRAY + I18n.getString("item.pipe_wrench.tooltip.left"));
        info.add(EnumChatFormatting.GRAY + I18n.getString("item.pipe_wrench.tooltip.filter"));
        info.add(EnumChatFormatting.GRAY + I18n.getString("item.pipe_wrench.tooltip.modes"));
    }
}
