package net.minecraft.client.gui.render.pip;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.object.book.BookModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.gui.pip.GuiBookModelRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/gui/render/pip/GuiBookModelRenderer.class */
public class GuiBookModelRenderer extends PictureInPictureRenderer<GuiBookModelRenderState> {
    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    public Class<GuiBookModelRenderState> getRenderStateClass() {
        return GuiBookModelRenderState.class;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    public void renderToTexture(final GuiBookModelRenderState bookModelState, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector) {
        Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        poseStack.rotateDegrees(Axis.YP, 180.0f);
        poseStack.rotateDegrees(Axis.XP, 25.0f);
        float open = bookModelState.open();
        poseStack.translate((1.0f - open) * 0.2f, (1.0f - open) * 0.1f, (1.0f - open) * 0.25f);
        poseStack.rotateDegrees(Axis.YP, ((-(1.0f - open)) * 90.0f) - 90.0f);
        poseStack.rotateDegrees(Axis.XP, 180.0f);
        float flip = bookModelState.flip();
        float pageFlip1 = Math.clamp((Mth.frac(flip + 0.25f) * 1.6f) - 0.3f, 0.0f, 1.0f);
        float pageFlip2 = Math.clamp((Mth.frac(flip + 0.75f) * 1.6f) - 0.3f, 0.0f, 1.0f);
        BookModel.State state = BookModel.State.forAnimation(0.0f, pageFlip1, pageFlip2, open);
        submitNodeCollector.submitModel((Model<? super BookModel>) bookModelState.bookModel(), (BookModel) state, poseStack, bookModelState.texture(), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
    }

    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    protected float getTranslateY(final int height, final int guiScale) {
        return 17 * guiScale;
    }

    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    protected String getTextureLabel() {
        return "book model";
    }
}
