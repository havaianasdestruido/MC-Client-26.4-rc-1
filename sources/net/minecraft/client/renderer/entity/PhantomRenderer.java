package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.phantom.PhantomModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.PhantomEyesLayer;
import net.minecraft.client.renderer.entity.state.PhantomRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Phantom;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/PhantomRenderer.class */
public class PhantomRenderer extends MobRenderer<Phantom, PhantomRenderState, PhantomModel> {
    private static final Identifier PHANTOM_LOCATION = Identifier.withDefaultNamespace("textures/entity/phantom/phantom.png");

    public PhantomRenderer(final EntityRendererProvider.Context context) {
        super(context, new PhantomModel(context.bakeLayer(ModelLayers.PHANTOM)), 0.75f);
        addLayer(new PhantomEyesLayer(this));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final PhantomRenderState state) {
        return PHANTOM_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public PhantomRenderState createRenderState() {
        return new PhantomRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Phantom entity, final PhantomRenderState state, final float partialTicks) {
        super.extractRenderState((PhantomRenderer) entity, (Phantom) state, partialTicks);
        state.flapTime = entity.getUniqueFlapTickOffset() + state.ageInTicks;
        state.size = entity.getPhantomSize();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void scale(final PhantomRenderState state, final PoseStack poseStack) {
        float scale = 1.0f + (0.15f * state.size);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(0.0f, 1.3125f, 0.1875f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void setupRotations(final PhantomRenderState state, final PoseStack poseStack, final float bodyRot, final float entityScale) {
        super.setupRotations((PhantomRenderer) state, poseStack, bodyRot, entityScale);
        poseStack.rotateDegrees(Axis.XP, state.xRot);
    }
}
