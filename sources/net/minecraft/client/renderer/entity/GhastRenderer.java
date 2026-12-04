package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.ghast.GhastModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.GhastRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Ghast;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/GhastRenderer.class */
public class GhastRenderer extends MobRenderer<Ghast, GhastRenderState, GhastModel> {
    private static final Identifier GHAST_LOCATION = Identifier.withDefaultNamespace("textures/entity/ghast/ghast.png");
    private static final Identifier GHAST_SHOOTING_LOCATION = Identifier.withDefaultNamespace("textures/entity/ghast/ghast_shooting.png");

    public GhastRenderer(final EntityRendererProvider.Context context) {
        super(context, new GhastModel(context.bakeLayer(ModelLayers.GHAST)), 1.5f);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final GhastRenderState state) {
        if (state.isCharging) {
            return GHAST_SHOOTING_LOCATION;
        }
        return GHAST_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public GhastRenderState createRenderState() {
        return new GhastRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Ghast entity, final GhastRenderState state, final float partialTicks) {
        super.extractRenderState((GhastRenderer) entity, (Ghast) state, partialTicks);
        state.isCharging = entity.isCharging();
    }
}
