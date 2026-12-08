package cn.wensc.mitemod.usefulset.gui;

import cn.wensc.mitemod.usefulset.UsefulSetInit;
import cn.wensc.mitemod.usefulset.inventory.container.ContainerPipeFilter;
import cn.wensc.mitemod.usefulset.tileentity.TileEntityPipe;
import net.minecraft.EntityPlayer;
import net.minecraft.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiPipeFilter extends net.minecraft.GuiContainer {
    private static final String[] FACE_NAMES = {"下", "上", "北", "南", "西", "东"};
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(UsefulSetInit.MOD_ID, "textures/gui/container/pipe_out.png");

    private final int face;

    public GuiPipeFilter(EntityPlayer player, TileEntityPipe pipe, int face) {
        this(player, pipe, face, new ContainerPipeFilter(player, pipe, face));
    }

    public GuiPipeFilter(EntityPlayer player, TileEntityPipe pipe, int face, ContainerPipeFilter container) {
        super(container);
        this.face = face;
        this.allowUserInput = false;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String name = face >= 0 && face < 6 ? FACE_NAMES[face] : "?";
        this.fontRenderer.drawString("管道过滤器 - " + name + "面", 8, 6, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        int left = (this.width - this.xSize) / 2;
        int top = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(left, top, 0, 0, this.xSize, this.ySize);
    }
}
