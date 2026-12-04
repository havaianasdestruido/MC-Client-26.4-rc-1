package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.GuardianRenderState;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/ElderGuardianRenderer.class */
public class ElderGuardianRenderer extends GuardianRenderer {
    public static final Identifier GUARDIAN_ELDER_LOCATION = Identifier.withDefaultNamespace("textures/entity/guardian/guardian_elder.png");

    public ElderGuardianRenderer(final EntityRendererProvider.Context context) {
        super(context, 1.2f, ModelLayers.ELDER_GUARDIAN);
    }

    @Override // net.minecraft.client.renderer.entity.GuardianRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final GuardianRenderState state) {
        return GUARDIAN_ELDER_LOCATION;
    }
}
