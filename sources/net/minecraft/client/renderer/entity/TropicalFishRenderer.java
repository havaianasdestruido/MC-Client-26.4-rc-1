package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.fish.TropicalFishLargeModel;
import net.minecraft.client.model.animal.fish.TropicalFishSmallModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.TropicalFishPatternLayer;
import net.minecraft.client.renderer.entity.state.TropicalFishRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.level.block.ColorCollection;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/TropicalFishRenderer.class */
public class TropicalFishRenderer extends MobRenderer<TropicalFish, TropicalFishRenderState, EntityModel<TropicalFishRenderState>> {
    private final EntityModel<TropicalFishRenderState> smallModel;
    private final EntityModel<TropicalFishRenderState> largeModel;
    private static final ColorCollection<Integer> BASE_COLORS = CommonColors.TEXTURE_TINT_COLORS;
    private static final ColorCollection<Integer> PATTERN_COLORS = CommonColors.TEXTURE_TINT_COLORS;
    private static final Identifier SMALL_TEXTURE = Identifier.withDefaultNamespace("textures/entity/fish/tropical_a.png");
    private static final Identifier LARGE_TEXTURE = Identifier.withDefaultNamespace("textures/entity/fish/tropical_b.png");

    /* JADX WARN: Type inference failed for: r1v2, types: [net.minecraft.client.model.EntityModel<net.minecraft.client.renderer.entity.state.TropicalFishRenderState>, net.minecraft.client.model.EntityModel] */
    public TropicalFishRenderer(final EntityRendererProvider.Context context) {
        super(context, new TropicalFishSmallModel(context.bakeLayer(ModelLayers.TROPICAL_FISH_SMALL)), 0.15f);
        this.smallModel = getModel();
        this.largeModel = new TropicalFishLargeModel(context.bakeLayer(ModelLayers.TROPICAL_FISH_LARGE));
        addLayer(new TropicalFishPatternLayer(this, context.getModelSet()));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final TropicalFishRenderState state) {
        switch (state.pattern.base()) {
            case SMALL:
                return SMALL_TEXTURE;
            case LARGE:
                return LARGE_TEXTURE;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public TropicalFishRenderState createRenderState() {
        return new TropicalFishRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final TropicalFish entity, final TropicalFishRenderState state, final float partialTicks) {
        super.extractRenderState((TropicalFishRenderer) entity, (TropicalFish) state, partialTicks);
        state.pattern = entity.getPattern();
        state.baseColor = BASE_COLORS.pick(entity.getBaseColor()).intValue();
        state.patternColor = PATTERN_COLORS.pick(entity.getPatternColor()).intValue();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final TropicalFishRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        EntityModel<TropicalFishRenderState> entityModel;
        switch (state.pattern.base()) {
            case SMALL:
                entityModel = this.smallModel;
                break;
            case LARGE:
                entityModel = this.largeModel;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        this.model = entityModel;
        super.submit((TropicalFishRenderer) state, poseStack, submitNodeCollector, camera);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public int getModelTint(final TropicalFishRenderState state) {
        return state.baseColor;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void setupRotations(final TropicalFishRenderState state, final PoseStack poseStack, final float bodyRot, final float entityScale) {
        super.setupRotations((TropicalFishRenderer) state, poseStack, bodyRot, entityScale);
        float bodyZRot = 4.3f * Mth.sin(0.6f * state.ageInTicks);
        poseStack.rotateDegrees(Axis.YP, bodyZRot);
        if (!state.isInWater) {
            poseStack.translate(0.2f, 0.1f, 0.0f);
            poseStack.rotateDegrees(Axis.ZP, 90.0f);
        }
    }
}
