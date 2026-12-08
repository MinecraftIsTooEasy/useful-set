package cn.wensc.mitemod.usefulset.gui;

import cn.wensc.mitemod.usefulset.UsefulSetInit;
import cn.wensc.mitemod.usefulset.inventory.container.ContainerFilter;
import net.minecraft.EntityPlayer;
import net.minecraft.I18n;
import net.minecraft.IInventory;
import net.minecraft.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiFilter extends net.minecraft.GuiContainer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(UsefulSetInit.MOD_ID, "textures/gui/container/generic_54.png");

    private final IInventory upperInventory;
    private final IInventory lowerInventory;
    private int inventoryRows;

    public GuiFilter(EntityPlayer player, IInventory inventory) {
        this(player, inventory, new ContainerFilter(player, inventory));
    }

    public GuiFilter(EntityPlayer player, IInventory inventory, ContainerFilter container) {
        super(container);
        this.upperInventory = player.inventory;
        this.lowerInventory = inventory;
        this.allowUserInput = false;
        this.inventoryRows = inventory.getSizeInventory() / 9;
        this.ySize = 114 + this.inventoryRows * 18;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString(this.lowerInventory.hasCustomName()
                ? this.lowerInventory.getCustomNameOrUnlocalized()
                : I18n.getString(this.lowerInventory.getCustomNameOrUnlocalized()), 8, 6, 4210752);
        this.fontRenderer.drawString(this.upperInventory.hasCustomName()
                ? this.upperInventory.getCustomNameOrUnlocalized()
                : I18n.getString(this.upperInventory.getCustomNameOrUnlocalized()),
                8, this.ySize - 96 + 2, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        int left = (this.width - this.xSize) / 2;
        int top = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(left, top, 0, 0, this.xSize, this.inventoryRows * 18 + 17);
        this.drawTexturedModalRect(left, top + this.inventoryRows * 18 + 17, 0, 126, this.xSize, 96);
    }
}
