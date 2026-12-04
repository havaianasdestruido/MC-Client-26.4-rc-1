package net.minecraft.client.gui.render.pip;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.object.banner.BannerFlagModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.state.gui.pip.GuiBannerResultRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.util.LightCoordsUtil;

/* loaded from: client (1).jar:net/minecraft/client/gui/render/pip/GuiBannerResultRenderer.class */
public class GuiBannerResultRenderer extends PictureInPictureRenderer<GuiBannerResultRenderState> {
    private final SpriteGetter sprites;

    public GuiBannerResultRenderer(final SpriteGetter sprites) {
        this.sprites = sprites;
    }

    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    public Class<GuiBannerResultRenderState> getRenderStateClass() {
        return GuiBannerResultRenderState.class;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    public void renderToTexture(final GuiBannerResultRenderState renderState, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector) {
        Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_FLAT);
        poseStack.translate(0.0f, 0.25f, 0.0f);
        submitNodeCollector.submitModel((Model<BannerFlagModel>) renderState.flag(), (BannerFlagModel) Float.valueOf(0.0f), poseStack, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1, Sheets.BANNER_BASE, this.sprites, 0);
        BannerRenderer.submitPatterns(this.sprites, poseStack, submitNodeCollector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, renderState.flag(), Float.valueOf(0.0f), true, renderState.baseColor(), renderState.resultBannerPatterns());
    }

    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    protected String getTextureLabel() {
        return "banner result";
    }
}
