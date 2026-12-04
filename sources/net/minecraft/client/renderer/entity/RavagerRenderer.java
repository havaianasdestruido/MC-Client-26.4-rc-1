package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.ravager.RavagerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.RavagerRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Ravager;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/RavagerRenderer.class */
public class RavagerRenderer extends MobRenderer<Ravager, RavagerRenderState, RavagerModel> {
    private static final Identifier TEXTURE_LOCATION = Identifier.withDefaultNamespace("textures/entity/illager/ravager.png");

    public RavagerRenderer(final EntityRendererProvider.Context context) {
        super(context, new RavagerModel(context.bakeLayer(ModelLayers.RAVAGER)), 1.1f);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final RavagerRenderState state) {
        return TEXTURE_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public RavagerRenderState createRenderState() {
        return new RavagerRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Ravager entity, final RavagerRenderState state, final float partialTicks) {
        super.extractRenderState((RavagerRenderer) entity, (Ravager) state, partialTicks);
        state.stunnedTicksRemaining = ((float) entity.getStunnedTick()) > 0.0f ? entity.getStunnedTick() - partialTicks : 0.0f;
        state.attackTicksRemaining = ((float) entity.getAttackTick()) > 0.0f ? entity.getAttackTick() - partialTicks : 0.0f;
        if (entity.getRoarTick() > 0) {
            state.roarAnimation = ((20 - entity.getRoarTick()) + partialTicks) / 20.0f;
        } else {
            state.roarAnimation = 0.0f;
        }
    }
}
