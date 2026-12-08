package cn.wensc.mitemod.usefulset.api;

import cn.wensc.mitemod.usefulset.tileentity.TileEntityPipe;

/**
 * 通过 fml.mod.json 的 loom:injected_interfaces 注入到原版 EntityPlayer，
 * 服务端/客户端分别由 Mixin 实现打开 GUI 的行为。
 */
public interface IUsefulSetPlayer {
    default void displayGUIFilter() {
        throw new AssertionError("should impl in mixins");
    }

    default void displayGUIPipeFilter(TileEntityPipe pipe, int face) {
        throw new AssertionError("should impl in mixins");
    }
}
