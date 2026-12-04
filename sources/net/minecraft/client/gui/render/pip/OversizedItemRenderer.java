package net.minecraft.client.gui.render.pip;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.OversizedItemRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;

/* loaded from: client (1).jar:net/minecraft/client/gui/render/pip/OversizedItemRenderer.class */
public class OversizedItemRenderer extends PictureInPictureRenderer<OversizedItemRenderState> {
    private boolean usedOnThisFrame;
    private Object modelOnTextureIdentity;

    public boolean usedOnThisFrame() {
        return this.usedOnThisFrame;
    }

    public void resetUsedOnThisFrame() {
        this.usedOnThisFrame = false;
    }

    public void invalidateTexture() {
        this.modelOnTextureIdentity = null;
    }

    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    public Class<OversizedItemRenderState> getRenderStateClass() {
        return OversizedItemRenderState.class;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    public void renderToTexture(final OversizedItemRenderState renderState, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector) {
        poseStack.scale(1.0f, -1.0f, -1.0f);
        GuiItemRenderState guiItemRenderState = renderState.guiItemRenderState();
        ScreenRectangle itemBounds = guiItemRenderState.oversizedItemBounds();
        Objects.requireNonNull(itemBounds);
        float itemBoundsCenterX = (itemBounds.left() + itemBounds.right()) / 2.0f;
        float itemBoundsCenterY = (itemBounds.top() + itemBounds.bottom()) / 2.0f;
        float slotCenterX = guiItemRenderState.x() + 8.0f;
        float slotCenterY = guiItemRenderState.y() + 8.0f;
        poseStack.translate((slotCenterX - itemBoundsCenterX) / 16.0f, (itemBoundsCenterY - slotCenterY) / 16.0f, 0.0f);
        TrackingItemStackRenderState itemStackRenderState = guiItemRenderState.itemStackRenderState();
        boolean flat = !itemStackRenderState.usesBlockLight();
        if (flat) {
            Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_FLAT);
        } else {
            Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
        }
        itemStackRenderState.submit(poseStack, submitNodeCollector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        this.modelOnTextureIdentity = itemStackRenderState.getModelIdentity();
    }

    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    public void blitTexture(final OversizedItemRenderState renderState, final GuiRenderState guiRenderState) {
        super.blitTexture((OversizedItemRenderer) renderState, guiRenderState);
        this.usedOnThisFrame = true;
    }

    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    public boolean textureIsReadyToBlit(final OversizedItemRenderState renderState) {
        TrackingItemStackRenderState itemStackRenderState = renderState.guiItemRenderState().itemStackRenderState();
        return !itemStackRenderState.isAnimated() && itemStackRenderState.getModelIdentity().equals(this.modelOnTextureIdentity);
    }

    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    protected float getTranslateY(final int height, final int guiScale) {
        return height / 2.0f;
    }

    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    protected String getTextureLabel() {
        return "oversized_item";
    }
}
