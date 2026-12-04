package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.TippableArrowRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.arrow.Arrow;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/TippableArrowRenderer.class */
public class TippableArrowRenderer extends ArrowRenderer<Arrow, TippableArrowRenderState> {
    public static final Identifier NORMAL_ARROW_LOCATION = Identifier.withDefaultNamespace("textures/entity/projectiles/arrow.png");
    public static final Identifier TIPPED_ARROW_LOCATION = Identifier.withDefaultNamespace("textures/entity/projectiles/arrow_tipped.png");

    public TippableArrowRenderer(final EntityRendererProvider.Context context) {
        super(context);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.ArrowRenderer
    public Identifier getTextureLocation(final TippableArrowRenderState state) {
        return state.isTipped ? TIPPED_ARROW_LOCATION : NORMAL_ARROW_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public TippableArrowRenderState createRenderState() {
        return new TippableArrowRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.ArrowRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Arrow entity, final TippableArrowRenderState state, final float partialTicks) {
        super.extractRenderState((TippableArrowRenderer) entity, (Arrow) state, partialTicks);
        state.isTipped = entity.getColor() > 0;
    }
}
