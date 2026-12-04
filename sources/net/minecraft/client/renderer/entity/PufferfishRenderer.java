package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.fish.PufferfishBigModel;
import net.minecraft.client.model.animal.fish.PufferfishMidModel;
import net.minecraft.client.model.animal.fish.PufferfishSmallModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.PufferfishRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.fish.Pufferfish;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/PufferfishRenderer.class */
public class PufferfishRenderer extends MobRenderer<Pufferfish, PufferfishRenderState, EntityModel<EntityRenderState>> {
    private static final Identifier PUFFER_LOCATION = Identifier.withDefaultNamespace("textures/entity/fish/pufferfish.png");
    private final EntityModel<EntityRenderState> small;
    private final EntityModel<EntityRenderState> mid;
    private final EntityModel<EntityRenderState> big;

    /* JADX WARN: Type inference failed for: r1v2, types: [net.minecraft.client.model.EntityModel<net.minecraft.client.renderer.entity.state.EntityRenderState>, net.minecraft.client.model.EntityModel] */
    public PufferfishRenderer(final EntityRendererProvider.Context context) {
        super(context, new PufferfishBigModel(context.bakeLayer(ModelLayers.PUFFERFISH_BIG)), 0.2f);
        this.big = getModel();
        this.mid = new PufferfishMidModel(context.bakeLayer(ModelLayers.PUFFERFISH_MEDIUM));
        this.small = new PufferfishSmallModel(context.bakeLayer(ModelLayers.PUFFERFISH_SMALL));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final PufferfishRenderState state) {
        return PUFFER_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public PufferfishRenderState createRenderState() {
        return new PufferfishRenderState();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.MobRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public float getShadowRadius(final PufferfishRenderState state) {
        return 0.1f + (0.1f * state.puffState);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final PufferfishRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        EntityModel<EntityRenderState> entityModel;
        switch (state.puffState) {
            case 0:
                entityModel = this.small;
                break;
            case 1:
                entityModel = this.mid;
                break;
            default:
                entityModel = this.big;
                break;
        }
        this.model = entityModel;
        super.submit((PufferfishRenderer) state, poseStack, submitNodeCollector, camera);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Pufferfish entity, final PufferfishRenderState state, final float partialTicks) {
        super.extractRenderState((PufferfishRenderer) entity, (Pufferfish) state, partialTicks);
        state.puffState = entity.getPuffState();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void setupRotations(final PufferfishRenderState state, final PoseStack poseStack, final float bodyRot, final float entityScale) {
        poseStack.translate(0.0f, Mth.cos(state.ageInTicks * 0.05f) * 0.08f, 0.0f);
        super.setupRotations((PufferfishRenderer) state, poseStack, bodyRot, entityScale);
    }
}
