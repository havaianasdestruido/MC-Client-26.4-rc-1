package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.animal.fish.SalmonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.SalmonRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.fish.Salmon;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/SalmonRenderer.class */
public class SalmonRenderer extends MobRenderer<Salmon, SalmonRenderState, SalmonModel> {
    private static final Identifier SALMON_LOCATION = Identifier.withDefaultNamespace("textures/entity/fish/salmon.png");
    private final SalmonModel smallSalmonModel;
    private final SalmonModel mediumSalmonModel;
    private final SalmonModel largeSalmonModel;

    public SalmonRenderer(final EntityRendererProvider.Context context) {
        super(context, new SalmonModel(context.bakeLayer(ModelLayers.SALMON)), 0.4f);
        this.smallSalmonModel = new SalmonModel(context.bakeLayer(ModelLayers.SALMON_SMALL));
        this.mediumSalmonModel = new SalmonModel(context.bakeLayer(ModelLayers.SALMON));
        this.largeSalmonModel = new SalmonModel(context.bakeLayer(ModelLayers.SALMON_LARGE));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Salmon entity, final SalmonRenderState state, final float partialTicks) {
        super.extractRenderState((SalmonRenderer) entity, (Salmon) state, partialTicks);
        state.variant = entity.getVariant();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final SalmonRenderState state) {
        return SALMON_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public SalmonRenderState createRenderState() {
        return new SalmonRenderState();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void setupRotations(final SalmonRenderState state, final PoseStack poseStack, final float bodyRot, final float entityScale) {
        super.setupRotations((SalmonRenderer) state, poseStack, bodyRot, entityScale);
        float amplitudeMultiplier = 1.0f;
        float angleMultiplier = 1.0f;
        if (!state.isInWater) {
            amplitudeMultiplier = 1.3f;
            angleMultiplier = 1.7f;
        }
        float bodyZRot = amplitudeMultiplier * 4.3f * Mth.sin(angleMultiplier * 0.6f * state.ageInTicks);
        poseStack.rotateDegrees(Axis.YP, bodyZRot);
        if (!state.isInWater) {
            poseStack.translate(0.2f, 0.1f, 0.0f);
            poseStack.rotateDegrees(Axis.ZP, 90.0f);
        }
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final SalmonRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        SalmonModel salmonModel;
        switch (state.variant) {
            case SMALL:
                salmonModel = this.smallSalmonModel;
                break;
            case MEDIUM:
                salmonModel = this.mediumSalmonModel;
                break;
            case LARGE:
                salmonModel = this.largeSalmonModel;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        this.model = salmonModel;
        super.submit((SalmonRenderer) state, poseStack, submitNodeCollector, camera);
    }
}
