package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.TntRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.item.PrimedTnt;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/TntRenderer.class */
public class TntRenderer extends EntityRenderer<PrimedTnt, TntRenderState> {
    public static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();
    private final BlockModelResolver blockModelResolver;

    public TntRenderer(final EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5f;
        this.blockModelResolver = context.getBlockModelResolver();
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final TntRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.0f, 0.5f, 0.0f);
        float fuse = state.fuseRemainingInTicks;
        if (fuse < 10.0f) {
            float scale = 1.0f + getSwellAmount(fuse);
            poseStack.scale(scale, scale, scale);
        }
        poseStack.rotateDegrees(Axis.YP, -90.0f);
        poseStack.translate(-0.5f, -0.5f, 0.5f);
        poseStack.rotateDegrees(Axis.YP, 90.0f);
        if (!state.blockState.isEmpty()) {
            TntMinecartRenderer.submitWhiteSolidBlock(state.blockState, poseStack, submitNodeCollector, state.lightCoords, isLit(fuse), state.outlineColor);
        }
        poseStack.popPose();
        super.submit((TntRenderer) state, poseStack, submitNodeCollector, camera);
    }

    public static float getSwellAmount(final float fuse) {
        float g = Math.clamp(1.0f - (fuse / 10.0f), 0.0f, 1.0f);
        float g2 = g * g;
        return g2 * g2 * 0.3f;
    }

    public static boolean isLit(final float fuse) {
        return fuse >= 0.0f && ((int) (fuse / 5.0f)) % 2 == 0;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public TntRenderState createRenderState() {
        return new TntRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final PrimedTnt entity, final TntRenderState state, final float partialTicks) {
        super.extractRenderState((TntRenderer) entity, (PrimedTnt) state, partialTicks);
        state.fuseRemainingInTicks = (entity.getFuse() - partialTicks) + 1.0f;
        this.blockModelResolver.update(state.blockState, entity.getBlockState(), BLOCK_DISPLAY_CONTEXT);
    }
}
