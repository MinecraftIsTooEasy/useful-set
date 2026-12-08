package cn.wensc.mitemod.usefulset.render;

import cn.wensc.mitemod.usefulset.block.BlockPipe;
import cn.wensc.mitemod.usefulset.tileentity.TileEntityPipe;
import net.minecraft.Icon;
import net.minecraft.Minecraft;
import net.minecraft.OpenGlHelper;
import net.minecraft.Tessellator;
import net.minecraft.TextureMap;
import net.minecraft.TileEntity;
import net.minecraft.TileEntitySpecialRenderer;
import org.lwjgl.opengl.GL11;

/** 细管臂 + 宽漏斗 TESR：NONE 淡青，INPUT 蓝色，OUTPUT 橙色。 */
public class TileEntityPipeRenderer extends TileEntitySpecialRenderer {
    private static final int[][] SIDES = {
            {0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}
    };
    private static final int[] AI = {1, 1, 2, 2, 0, 0};
    private static final double[] FC = {0.0, 1.0, 0.0, 1.0, 0.0, 1.0};
    private static final double[] CC = {0.35, 0.65, 0.35, 0.65, 0.35, 0.65};

    private float u0, u1, v0, v1;

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTick) {
        TileEntityPipe pipe = (TileEntityPipe) te;
        float[] noneCol = {0.66F, 0.82F, 1.00F};
        float[] inputCol = {0.35F, 0.65F, 1.00F};
        float[] outputCol = {0.95F, 0.50F, 0.15F};

        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
        Icon gi = BlockPipe.glassIcon;
        if (gi != null) {
            u0 = gi.getMinU(); u1 = gi.getMaxU();
            v0 = gi.getMinV(); v1 = gi.getMaxV();
        } else {
            u0 = 0.0F; u1 = 1.0F; v0 = 0.0F; v1 = 1.0F;
        }
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glTranslatef((float) x, (float) y, (float) z);

        drawBox(0.35D, 0.35D, 0.35D, 0.65D, 0.65D, 0.65D, noneCol);

        for (int d = 0; d < 6; ++d) {
            int[] s = SIDES[d];
            int nid = pipe.getWorldObj().getBlockId(pipe.xCoord + s[0], pipe.yCoord + s[1], pipe.zCoord + s[2]);
            int mode = pipe.getFaceMode(d);
            float[] col = mode == TileEntityPipe.MODE_INPUT ? inputCol
                    : mode == TileEntityPipe.MODE_OUTPUT ? outputCol : noneCol;
            if (BlockPipe.isPipeBlock(nid)) {
                drawArm(d, col);
            } else if (mode != TileEntityPipe.MODE_NONE) {
                drawFunnel(d, col);
            }
        }

        GL11.glDisable(GL11.GL_BLEND);
        OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glPopMatrix();
    }

    private void drawArm(int dir, float[] col) {
        switch (dir) {
            case 0: drawBox(0.35D, 0.0D, 0.35D, 0.65D, 0.35D, 0.65D, col); break;
            case 1: drawBox(0.35D, 0.65D, 0.35D, 0.65D, 1.0D, 0.65D, col); break;
            case 2: drawBox(0.35D, 0.35D, 0.0D, 0.65D, 0.65D, 0.35D, col); break;
            case 3: drawBox(0.35D, 0.35D, 0.65D, 0.65D, 0.65D, 1.0D, col); break;
            case 4: drawBox(0.0D, 0.35D, 0.35D, 0.35D, 0.65D, 0.65D, col); break;
            case 5: drawBox(0.65D, 0.35D, 0.35D, 1.0D, 0.65D, 0.65D, col); break;
        }
    }

    private void drawFunnel(int dir, float[] col) {
        int ai = AI[dir];
        double fc = FC[dir];
        double cc = CC[dir];
        int c1 = (ai + 1) % 3;
        int c2 = (ai + 2) % 3;

        double[] nLo = {0.35, 0.35, 0.35}, nHi = {0.65, 0.65, 0.65};
        double[] fLo = {0.05, 0.05, 0.05}, fHi = {0.95, 0.95, 0.95};
        nLo[ai] = cc; nHi[ai] = cc; fLo[ai] = fc; fHi[ai] = fc;

        beginColored(col);
        quad(pt(ai, cc, c1, nLo[c1], c2, nLo[c2]), pt(ai, cc, c1, nLo[c1], c2, nHi[c2]),
                pt(ai, fc, c1, fLo[c1], c2, fHi[c2]), pt(ai, fc, c1, fLo[c1], c2, fLo[c2]));
        quad(pt(ai, cc, c1, nHi[c1], c2, nLo[c2]), pt(ai, cc, c1, nHi[c1], c2, nHi[c2]),
                pt(ai, fc, c1, fHi[c1], c2, fHi[c2]), pt(ai, fc, c1, fHi[c1], c2, fLo[c2]));
        quad(pt(ai, cc, c1, nLo[c1], c2, nLo[c2]), pt(ai, cc, c1, nHi[c1], c2, nLo[c2]),
                pt(ai, fc, c1, fHi[c1], c2, fLo[c2]), pt(ai, fc, c1, fLo[c1], c2, fLo[c2]));
        quad(pt(ai, cc, c1, nLo[c1], c2, nHi[c2]), pt(ai, cc, c1, nHi[c1], c2, nHi[c2]),
                pt(ai, fc, c1, fHi[c1], c2, fHi[c2]), pt(ai, fc, c1, fLo[c1], c2, fHi[c2]));
        quad(pt(ai, fc, c1, fLo[c1], c2, fLo[c2]), pt(ai, fc, c1, fLo[c1], c2, fHi[c2]),
                pt(ai, fc, c1, fHi[c1], c2, fHi[c2]), pt(ai, fc, c1, fHi[c1], c2, fLo[c2]));
        end();
    }

    private void drawBox(double x0, double y0, double z0, double x1, double y1, double z1, float[] col) {
        beginColored(col);
        quad(x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);
        quad(x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0);
        quad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        quad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
        quad(x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0);
        quad(x0, y0, z1, x0, y0, z0, x0, y1, z0, x0, y1, z1);
        end();
    }

    private void beginColored(float[] col) {
        Tessellator t = Tessellator.instance;
        t.startDrawing(GL11.GL_QUADS);
        t.setColorRGBA((int) (col[0] * 255), (int) (col[1] * 255), (int) (col[2] * 255), 255);
    }

    private void end() {
        Tessellator.instance.draw();
    }

    private void quad(double x0, double y0, double z0, double x1, double y1, double z1,
                      double x2, double y2, double z2, double x3, double y3, double z3) {
        Tessellator t = Tessellator.instance;
        t.addVertexWithUV(x0, y0, z0, u0, v0);
        t.addVertexWithUV(x1, y1, z1, u1, v0);
        t.addVertexWithUV(x2, y2, z2, u1, v1);
        t.addVertexWithUV(x3, y3, z3, u0, v1);
    }

    private double[] pt(int ai, double a, int c1, double v1, int c2, double v2) {
        double[] p = new double[3];
        p[ai] = a;
        p[c1] = v1;
        p[c2] = v2;
        return p;
    }

    private void quad(double[] a, double[] b, double[] c, double[] d) {
        Tessellator t = Tessellator.instance;
        t.addVertexWithUV(a[0], a[1], a[2], u0, v0);
        t.addVertexWithUV(b[0], b[1], b[2], u1, v0);
        t.addVertexWithUV(c[0], c[1], c[2], u1, v1);
        t.addVertexWithUV(d[0], d[1], d[2], u0, v1);
    }
}
