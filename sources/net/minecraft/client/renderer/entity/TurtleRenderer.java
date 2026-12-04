package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.animal.turtle.AdultTurtleModel;
import net.minecraft.client.model.animal.turtle.BabyTurtleModel;
import net.minecraft.client.model.animal.turtle.TurtleModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.TurtleRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.turtle.Turtle;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/TurtleRenderer.class */
public class TurtleRenderer extends AgeableMobRenderer<Turtle, TurtleRenderState, TurtleModel> {
    private static final Identifier TURTLE_LOCATION = Identifier.withDefaultNamespace("textures/entity/turtle/turtle.png");
    private static final Identifier BABY_TURTLE_LOCATION = Identifier.withDefaultNamespace("textures/entity/turtle/turtle_baby.png");

    public TurtleRenderer(final EntityRendererProvider.Context context) {
        super(context, new AdultTurtleModel(context.bakeLayer(ModelLayers.TURTLE)), new BabyTurtleModel(context.bakeLayer(ModelLayers.TURTLE_BABY)), 0.7f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.MobRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public float getShadowRadius(final TurtleRenderState state) {
        float radius = super.getShadowRadius((TurtleRenderer) state);
        if (state.isBaby) {
            return radius * 0.83f;
        }
        return radius;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public TurtleRenderState createRenderState() {
        return new TurtleRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Turtle entity, final TurtleRenderState state, final float partialTicks) {
        super.extractRenderState((TurtleRenderer) entity, (Turtle) state, partialTicks);
        state.isOnLand = !entity.isInWater() && entity.onGround();
        state.isLayingEgg = entity.isLayingEgg();
        state.hasEgg = !entity.isBaby() && entity.hasEgg();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final TurtleRenderState state) {
        return state.isBaby ? BABY_TURTLE_LOCATION : TURTLE_LOCATION;
    }
}
