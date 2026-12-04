package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/StuckInBodyLayer.class */
public abstract class StuckInBodyLayer<M extends PlayerModel, S> extends RenderLayer<AvatarRenderState, M> {
    private final Model<S> model;
    private final S modelState;
    private final Identifier texture;
    private final PlacementStyle placementStyle;

    /* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/StuckInBodyLayer$PlacementStyle.class */
    public enum PlacementStyle {
        IN_CUBE,
        ON_SURFACE
    }

    protected abstract int numStuck(final AvatarRenderState state);

    public StuckInBodyLayer(final LivingEntityRenderer<?, AvatarRenderState, M> renderer, final Model<S> model, final S modelState, final Identifier texture, final PlacementStyle placementStyle) {
        super(renderer);
        this.model = model;
        this.modelState = modelState;
        this.texture = texture;
        this.placementStyle = placementStyle;
    }

    private void submitStuckItem(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final float directionX, final float directionY, final float directionZ, final int outlineColor) {
        float directionXZ = Mth.sqrt((directionX * directionX) + (directionZ * directionZ));
        float yRot = (float) (Math.atan2(directionX, directionZ) * 57.2957763671875d);
        float xRot = (float) (Math.atan2(directionY, directionXZ) * 57.2957763671875d);
        poseStack.rotateDegrees(Axis.YP, yRot - 90.0f);
        poseStack.rotateDegrees(Axis.ZP, xRot);
        submitNodeCollector.submitModel((Model<? super Model<S>>) this.model, (Model<S>) this.modelState, poseStack, this.texture, lightCoords, OverlayTexture.NO_OVERLAY, outlineColor);
    }

    @Override // net.minecraft.client.renderer.entity.layers.RenderLayer
    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final AvatarRenderState state, final float yRot, final float xRot) {
        int count = numStuck(state);
        if (count <= 0) {
            return;
        }
        RandomSource random = RandomSource.createThreadLocalInstance(state.id);
        for (int i = 0; i < count; i++) {
            poseStack.pushPose();
            ModelPart modelPart = ((PlayerModel) getParentModel()).getRandomBodyPart(random);
            ModelPart.Cube cube = modelPart.getRandomCube(random);
            modelPart.translateAndRotate(poseStack);
            float midX = random.nextFloat();
            float midY = random.nextFloat();
            float midZ = random.nextFloat();
            if (this.placementStyle == PlacementStyle.ON_SURFACE) {
                int plane = random.nextInt(3);
                switch (plane) {
                    case 0:
                        midX = snapToFace(midX);
                        continue;
                    case 1:
                        midY = snapToFace(midY);
                        continue;
                    default:
                        midZ = snapToFace(midZ);
                        continue;
                }
            }
            poseStack.translate(Mth.lerp(midX, cube.minX, cube.maxX) / 16.0f, Mth.lerp(midY, cube.minY, cube.maxY) / 16.0f, Mth.lerp(midZ, cube.minZ, cube.maxZ) / 16.0f);
            submitStuckItem(poseStack, submitNodeCollector, lightCoords, -((midX * 2.0f) - 1.0f), -((midY * 2.0f) - 1.0f), -((midZ * 2.0f) - 1.0f), state.outlineColor);
            poseStack.popPose();
        }
    }

    private static float snapToFace(final float value) {
        return value > 0.5f ? 1.0f : 0.5f;
    }
}
