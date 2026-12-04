package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.animal.parrot.ParrotModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.parrot.Parrot;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/ParrotRenderer.class */
public class ParrotRenderer extends MobRenderer<Parrot, ParrotRenderState, ParrotModel> {
    private static final Identifier RED_BLUE = Identifier.withDefaultNamespace("textures/entity/parrot/parrot_red_blue.png");
    private static final Identifier BLUE = Identifier.withDefaultNamespace("textures/entity/parrot/parrot_blue.png");
    private static final Identifier GREEN = Identifier.withDefaultNamespace("textures/entity/parrot/parrot_green.png");
    private static final Identifier YELLOW_BLUE = Identifier.withDefaultNamespace("textures/entity/parrot/parrot_yellow_blue.png");
    private static final Identifier GREY = Identifier.withDefaultNamespace("textures/entity/parrot/parrot_grey.png");

    public ParrotRenderer(final EntityRendererProvider.Context context) {
        super(context, new ParrotModel(context.bakeLayer(ModelLayers.PARROT)), 0.3f);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final ParrotRenderState state) {
        return getVariantTexture(state.variant);
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public ParrotRenderState createRenderState() {
        return new ParrotRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Parrot entity, final ParrotRenderState state, final float partialTicks) {
        super.extractRenderState((ParrotRenderer) entity, (Parrot) state, partialTicks);
        state.variant = entity.getVariant();
        float flap = Mth.lerp(partialTicks, entity.oFlap, entity.flap);
        float flapSpeed = Mth.lerp(partialTicks, entity.oFlapSpeed, entity.flapSpeed);
        state.flapAngle = (Mth.sin(flap) + 1.0f) * flapSpeed;
        state.pose = ParrotModel.getPose(entity);
    }

    public static Identifier getVariantTexture(final Parrot.Variant variant) {
        switch (variant) {
            case RED_BLUE:
                return RED_BLUE;
            case BLUE:
                return BLUE;
            case GREEN:
                return GREEN;
            case YELLOW_BLUE:
                return YELLOW_BLUE;
            case GRAY:
                return GREY;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }
}
