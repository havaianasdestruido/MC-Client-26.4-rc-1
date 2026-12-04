package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.MinecartTntRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/TntMinecartRenderer.class */
public class TntMinecartRenderer extends AbstractMinecartRenderer<MinecartTNT, MinecartTntRenderState> {
    public TntMinecartRenderer(final EntityRendererProvider.Context context) {
        super(context, ModelLayers.TNT_MINECART);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.AbstractMinecartRenderer
    public void submitMinecartContents(final MinecartTntRenderState state, final BlockModelRenderState blockModel, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords) {
        float fuse = state.fuseRemainingInTicks;
        if (fuse > -1.0f && fuse < 10.0f) {
            float swell = TntRenderer.getSwellAmount(fuse);
            poseStack.translate((-swell) * 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (-swell) * 0.5d);
            float scale = 1.0f + swell;
            poseStack.scale(scale, scale, scale);
        }
        submitWhiteSolidBlock(blockModel, poseStack, submitNodeCollector, lightCoords, TntRenderer.isLit(fuse), state.outlineColor);
    }

    public static void submitWhiteSolidBlock(final BlockModelRenderState blockModel, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final boolean white, final int outlineColor) {
        int overlayCoords;
        if (white) {
            overlayCoords = OverlayTexture.pack(OverlayTexture.u(1.0f), 10);
        } else {
            overlayCoords = OverlayTexture.NO_OVERLAY;
        }
        blockModel.submit(poseStack, submitNodeCollector, lightCoords, overlayCoords, outlineColor);
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public MinecartTntRenderState createRenderState() {
        return new MinecartTntRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.AbstractMinecartRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final MinecartTNT entity, final MinecartTntRenderState state, final float partialTicks) {
        super.extractRenderState((TntMinecartRenderer) entity, (MinecartTNT) state, partialTicks);
        state.fuseRemainingInTicks = entity.getFuse() > -1 ? (entity.getFuse() - partialTicks) + 1.0f : -1.0f;
    }
}
