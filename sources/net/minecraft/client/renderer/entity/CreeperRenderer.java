package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CreeperPowerLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Creeper;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/CreeperRenderer.class */
public class CreeperRenderer extends MobRenderer<Creeper, CreeperRenderState, CreeperModel> {
    private static final Identifier CREEPER_LOCATION = Identifier.withDefaultNamespace("textures/entity/creeper/creeper.png");

    public CreeperRenderer(final EntityRendererProvider.Context context) {
        super(context, new CreeperModel(context.bakeLayer(ModelLayers.CREEPER)), 0.5f);
        addLayer(new CreeperPowerLayer(this, context.getModelSet()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void scale(final CreeperRenderState state, final PoseStack poseStack) {
        float g = state.swelling;
        float wobble = 1.0f + (Mth.sin(g * 100.0f) * g * 0.01f);
        float g2 = Math.clamp(g, 0.0f, 1.0f);
        float g3 = g2 * g2;
        float g4 = g3 * g3;
        float s = (1.0f + (g4 * 0.4f)) * wobble;
        float hs = (1.0f + (g4 * 0.1f)) / wobble;
        poseStack.scale(s, hs, s);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public float getWhiteOverlayProgress(final CreeperRenderState state) {
        float step = state.swelling;
        if (((int) (step * 10.0f)) % 2 == 0) {
            return 0.0f;
        }
        return Math.clamp(step, 0.5f, 1.0f);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final CreeperRenderState state) {
        return CREEPER_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public CreeperRenderState createRenderState() {
        return new CreeperRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Creeper entity, final CreeperRenderState state, final float partialTicks) {
        super.extractRenderState((CreeperRenderer) entity, (Creeper) state, partialTicks);
        state.swelling = entity.getSwelling(partialTicks);
        state.isPowered = entity.isPowered();
    }
}
