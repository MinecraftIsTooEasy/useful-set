package cn.wensc.mitemod.usefulset.item;

import cn.wensc.mitemod.usefulset.UsefulSetInit;
import net.minecraft.CreativeTabs;
import net.minecraft.EnumChatFormatting;
import net.minecraft.EntityPlayer;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Slot;
import net.minecraft.Translator;

import java.util.List;

/** 漏斗上方为岩浆时无限生成的燃料物品。 */
public class ItemLavaInPipes extends Item {
    public ItemLavaInPipes(int id) {
        super(id, Material.lava, UsefulSetInit.RESOURCE_PREFIX + "lava_in_pipes");
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabMaterials);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean extended, Slot slot) {
        super.addInformation(stack, player, info, extended, slot);
        if (extended) {
            info.add(" ");
            info.add(EnumChatFormatting.BROWN + Translator.getFormatted("无限燃料", new Object[0]));
        }
    }
}
