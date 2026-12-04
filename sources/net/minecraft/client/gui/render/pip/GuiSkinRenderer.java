package net.minecraft.client.gui.render.pip;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.gui.pip.GuiSkinRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Unit;

/* loaded from: client (1).jar:net/minecraft/client/gui/render/pip/GuiSkinRenderer.class */
public class GuiSkinRenderer extends PictureInPictureRenderer<GuiSkinRenderState> {
    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    public Class<GuiSkinRenderState> getRenderStateClass() {
        return GuiSkinRenderState.class;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    public void renderToTexture(final GuiSkinRenderState skinState, final PoseStack modelStack, final SubmitNodeCollector submitNodeCollector) {
        Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.PLAYER_SKIN);
        int guiScale = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.guiScale;
        float scale = skinState.scale() * guiScale;
        RenderSystem.getModelViewStack().rotateAround(Axis.XP.rotationDegrees(skinState.rotationX()), 0.0f, scale * (-skinState.pivotY()), 0.0f);
        modelStack.rotateDegrees(Axis.YP, -skinState.rotationY());
        modelStack.translate(0.0f, -1.6010001f, 0.0f);
        submitNodeCollector.submitModel((Model<? super Model.Simple>) skinState.playerModel(), (Model.Simple) Unit.INSTANCE, modelStack, skinState.texture(), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
    }

    @Override // net.minecraft.client.gui.render.pip.PictureInPictureRenderer
    protected String getTextureLabel() {
        return "player skin";
    }
}
