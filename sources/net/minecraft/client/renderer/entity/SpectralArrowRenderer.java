package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/SpectralArrowRenderer.class */
public class SpectralArrowRenderer extends ArrowRenderer<SpectralArrow, ArrowRenderState> {
    public static final Identifier SPECTRAL_ARROW_LOCATION = Identifier.withDefaultNamespace("textures/entity/projectiles/arrow_spectral.png");

    public SpectralArrowRenderer(final EntityRendererProvider.Context context) {
        super(context);
    }

    @Override // net.minecraft.client.renderer.entity.ArrowRenderer
    protected Identifier getTextureLocation(final ArrowRenderState state) {
        return SPECTRAL_ARROW_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public ArrowRenderState createRenderState() {
        return new ArrowRenderState();
    }
}
