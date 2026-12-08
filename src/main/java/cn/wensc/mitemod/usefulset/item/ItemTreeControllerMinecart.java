package cn.wensc.mitemod.usefulset.item;

import cn.wensc.mitemod.usefulset.UsefulSetInit;
import cn.wensc.mitemod.usefulset.entity.EntityMinecartTreeController;
import net.minecraft.Block;
import net.minecraft.BlockRailBase;
import net.minecraft.CreativeTabs;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.RaycastCollision;
import net.minecraft.Slot;
import net.minecraft.Translator;
import net.minecraft.World;

import java.util.List;

/** 林业矿车物品：在铁轨上放置树木控制矿车，并继承 DestoryCount 破坏次数。 */
public class ItemTreeControllerMinecart extends Item {
    public ItemTreeControllerMinecart(int id) {
        super(id, Material.iron, UsefulSetInit.RESOURCE_PREFIX + "minecart_tree_controller");
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabTransport);
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrl) {
        RaycastCollision rc = player.getSelectedObject(partialTick, false);
        if (rc != null && rc.isBlock() && BlockRailBase.isRailBlock(rc.getBlockHitID())
                && rc.canPlayerEditBlockHit(player, player.getHeldItemStack())) {
            if (player.onClient()) {
                player.swingArm();
            } else {
                World world = player.getWorld();
                EntityMinecartTreeController cart = new EntityMinecartTreeController(world,
                        (double) rc.block_hit_x + 0.5D,
                        (double) rc.block_hit_y + 0.5D,
                        (double) rc.block_hit_z + 0.5D);
                ItemStack held = player.getHeldItemStack();
                if (held.hasDisplayName()) {
                    cart.setMinecartName(held.getDisplayName());
                }
                if (held.stackTagCompound != null && held.stackTagCompound.hasKey("DestoryCount")) {
                    cart.setDestoryCount(held.stackTagCompound.getByte("DestoryCount"));
                }
                world.spawnEntityInWorld(cart);
                Block.rail.makeSoundWhenPlaced(world, rc.block_hit_x, rc.block_hit_y, rc.block_hit_z, 0);
                if (!player.inCreativeMode()) {
                    player.convertOneOfHeldItem(null);
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean extended, Slot slot) {
        super.addInformation(stack, player, info, extended, slot);
        info.add("");
        info.add(EnumChatFormatting.LIGHT_PURPLE
                + Translator.getFormatted("item.tooltip.minecartTreeController.destoryCount", new Object[0]));
    }
}
