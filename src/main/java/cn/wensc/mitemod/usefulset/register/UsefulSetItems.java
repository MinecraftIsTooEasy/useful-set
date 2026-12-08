package cn.wensc.mitemod.usefulset.register;

import cn.wensc.mitemod.usefulset.UsefulSetInit;
import cn.wensc.mitemod.usefulset.item.ItemFilter;
import cn.wensc.mitemod.usefulset.item.ItemLavaInPipes;
import cn.wensc.mitemod.usefulset.item.ItemPipeWrench;
import cn.wensc.mitemod.usefulset.item.ItemTreeControllerMinecart;
import moddedmite.rustedironcore.api.event.events.CraftingRecipeRegisterEvent;
import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

import java.lang.reflect.Field;

public class UsefulSetItems {
    public static final Item treeControllerMinecart = new ItemTreeControllerMinecart(IdUtil.getNextItemID());
    public static final Item pipeWrench = new ItemPipeWrench(IdUtil.getNextItemID());
    public static final Item filter = new ItemFilter(IdUtil.getNextItemID());
    public static final Item lavaInPipes = new ItemLavaInPipes(IdUtil.getNextItemID());

    public static void registerItems(ItemRegistryEvent event) {
        register(event, "minecart_tree_controller", "minecart_tree_controller", treeControllerMinecart);
        register(event, "pipe_wrench", "pipe_wrench", pipeWrench);
        register(event, "item_filter", "filter", filter);
        register(event, "lava_in_pipes", "lava_in_pipes", lavaInPipes);
    }

    private static void register(ItemRegistryEvent event, String texture, String name, Item item) {
        event.register(UsefulSetInit.MOD_ID, UsefulSetInit.RESOURCE_PREFIX + texture, name, item);
        item.setUnlocalizedName(name);
    }

    /** MITE 的第二套树苗字段在部分映射中不存在，反射读取以免编译期依赖。 */
    private static Block optionalBlock(String fieldName) {
        try {
            Field field = Block.class.getField(fieldName);
            return (Block) field.get(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** 反射读取 Extreme 的新树苗，未安装该 mod 时返回 null。 */
    private static Block optionalExternalBlock(String className, String fieldName) {
        try {
            Field field = Class.forName(className).getField(fieldName);
            return (Block) field.get(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void registerRecipes(CraftingRecipeRegisterEvent event) {
        // 照搬 CraftingManager L208-210
        event.registerShapedRecipe(new ItemStack(treeControllerMinecart), true,
                new Object[]{"A", "B", "C", 'A', Block.sapling,
                        'B', Block.chest, 'C', Item.minecartEmpty}).difficulty(25);
        Block sapling1 = optionalBlock("sapling1");
        if (sapling1 != null) {
            event.registerShapedRecipe(new ItemStack(treeControllerMinecart), true,
                    new Object[]{"A", "B", "C", 'A', sapling1,
                            'B', Block.chest, 'C', Item.minecartEmpty}).difficulty(25);
        }
        Block extremeSapling = optionalExternalBlock(
                "cn.wensc.mitemod.extreme.register.EXBlocksRegistryInit", "saplingEX");
        if (extremeSapling != null) {
            event.registerShapedRecipe(new ItemStack(treeControllerMinecart), true,
                    new Object[]{"A", "B", "C", 'A', extremeSapling,
                            'B', Block.chest, 'C', Item.minecartEmpty}).difficulty(25);
        }
        event.registerShapedRecipe(new ItemStack(filter), true,
                new Object[]{"ABA", "BBB", "ABA", 'A', Item.ironNugget,
                        'B', Item.redstone}).difficulty(25);
    }
}
