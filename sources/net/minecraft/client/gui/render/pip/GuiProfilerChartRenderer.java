package net.minecraft.client.gui.render.pip;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.gui.pip.GuiProfilerChartRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ResultField;

/* loaded from: client (1).jar:net/minecraft/client/gui/render/pip/GuiProfilerChartRenderer.class */
public class GuiProfilerChartRenderer extends PictureInPictureRenderer<GuiProfilerChartRenderState> {
    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    public Class<GuiProfilerChartRenderState> getRenderStateClass() {
        return GuiProfilerChartRenderState.class;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    public void renderToTexture(final GuiProfilerChartRenderState chartState, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector) {
        double totalPercentage = 0.0d;
        poseStack.translate(0.0f, -5.0f, 0.0f);
        for (ResultField result : chartState.chartData()) {
            double slicePercentage = result.percentage;
            double currentPercentage = totalPercentage;
            totalPercentage += slicePercentage;
            int steps = Mth.floor(slicePercentage / 4.0d) + 1;
            int color = ARGB.opaque(result.getColor());
            int shadeColor = ARGB.multiply(color, (int) CommonColors.GRAY);
            submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.debugTriangleFan(), pose, buffer -> {
                buffer.addVertex(pose, 0.0f, 0.0f, 0.0f).setColor(color);
                for (int j = steps; j >= 0; j--) {
                    float dir = (float) (((currentPercentage + ((slicePercentage * j) / steps)) * 6.2831854820251465d) / 100.0d);
                    float xx = Mth.sin(dir) * 105.0f;
                    float yy = Mth.cos(dir) * 105.0f * 0.5f;
                    buffer.addVertex(pose, xx, yy, 0.0f).setColor(color);
                }
            });
            submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), pose2, buffer2 -> {
                for (int j = steps; j > 0; j--) {
                    float dir0 = (float) (((currentPercentage + ((slicePercentage * j) / steps)) * 6.2831854820251465d) / 100.0d);
                    float x0 = Mth.sin(dir0) * 105.0f;
                    float y0 = Mth.cos(dir0) * 105.0f * 0.5f;
                    float dir1 = (float) (((currentPercentage + ((slicePercentage * (j - 1)) / steps)) * 6.2831854820251465d) / 100.0d);
                    float x1 = Mth.sin(dir1) * 105.0f;
                    float y1 = Mth.cos(dir1) * 105.0f * 0.5f;
                    if ((y0 + y1) / 2.0f >= 0.0f) {
                        buffer2.addVertex(pose2, x0, y0, 0.0f).setColor(shadeColor);
                        buffer2.addVertex(pose2, x0, y0 + 10.0f, 0.0f).setColor(shadeColor);
                        buffer2.addVertex(pose2, x1, y1 + 10.0f, 0.0f).setColor(shadeColor);
                        buffer2.addVertex(pose2, x1, y1, 0.0f).setColor(shadeColor);
                    }
                }
            });
        }
    }

    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    protected float getTranslateY(final int height, final int guiScale) {
        return height / 2.0f;
    }

    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    protected String getTextureLabel() {
        return "profiler chart";
    }
}
