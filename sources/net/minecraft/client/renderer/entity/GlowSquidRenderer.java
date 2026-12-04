package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.animal.squid.SquidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.SquidRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.squid.GlowSquid;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/GlowSquidRenderer.class */
public class GlowSquidRenderer extends SquidRenderer<GlowSquid> {
    private static final Identifier GLOW_SQUID_LOCATION = Identifier.withDefaultNamespace("textures/entity/squid/glow_squid.png");
    private static final Identifier GLOW_SQUID_BABY_LOCATION = Identifier.withDefaultNamespace("textures/entity/squid/glow_squid_baby.png");

    public GlowSquidRenderer(final EntityRendererProvider.Context context, final SquidModel model, final SquidModel babyModel) {
        super(context, model, babyModel);
    }

    @Override // net.minecraft.client.renderer.entity.SquidRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final SquidRenderState state) {
        return state.isBaby ? GLOW_SQUID_BABY_LOCATION : GLOW_SQUID_LOCATION;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public int getBlockLightLevel(final GlowSquid entity, final BlockPos blockPos) {
        int glowLightLevel = (int) Mth.clampedLerp(1.0f - (entity.getDarkTicksRemaining() / 10.0f), 0.0f, 15.0f);
        if (glowLightLevel == 15) {
            return 15;
        }
        return Math.max(glowLightLevel, super.getBlockLightLevel((GlowSquidRenderer) entity, blockPos));
    }
}
