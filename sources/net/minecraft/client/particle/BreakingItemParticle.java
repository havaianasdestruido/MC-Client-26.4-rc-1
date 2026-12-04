package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.data.AtlasIds;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;

/* loaded from: client (1).jar:net/minecraft/client/particle/BreakingItemParticle.class */
public class BreakingItemParticle extends SingleQuadParticle {
    private final float uo;
    private final float vo;
    private final SingleQuadParticle.Layer layer;

    private BreakingItemParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final TextureAtlasSprite sprite) {
        this(level, x, y, z, sprite);
        this.xd *= 0.10000000149011612d;
        this.yd *= 0.10000000149011612d;
        this.zd *= 0.10000000149011612d;
        this.xd += xa;
        this.yd += ya;
        this.zd += za;
    }

    protected BreakingItemParticle(final ClientLevel level, final double x, final double y, final double z, final TextureAtlasSprite sprite) {
        super(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, sprite);
        this.gravity = 1.0f;
        this.quadSize /= 2.0f;
        this.uo = this.random.nextFloat() * 3.0f;
        this.vo = this.random.nextFloat() * 3.0f;
        this.layer = SingleQuadParticle.Layer.bySprite(sprite);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    protected float getU0() {
        return this.sprite.getU((this.uo + 1.0f) / 4.0f);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    protected float getU1() {
        return this.sprite.getU(this.uo / 4.0f);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    protected float getV0() {
        return this.sprite.getV(this.vo / 4.0f);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    protected float getV1() {
        return this.sprite.getV((this.vo + 1.0f) / 4.0f);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return this.layer;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/BreakingItemParticle$ItemParticleProvider.class */
    public static abstract class ItemParticleProvider<T extends ParticleOptions> implements ParticleProvider<T> {
        private final ItemStackRenderState scratchRenderState = new ItemStackRenderState();

        protected TextureAtlasSprite getSprite(final ItemStackTemplate item, final ClientLevel level, final RandomSource random) {
            Minecraft.getInstance().getItemModelResolver().updateForTopItem(this.scratchRenderState, item.create(), ItemDisplayContext.GROUND, level, null, 0);
            Material.Baked material = this.scratchRenderState.pickParticleMaterial(random);
            return material != null ? material.sprite() : Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.ITEMS).missingSprite();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/BreakingItemParticle$Provider.class */
    public static class Provider extends ItemParticleProvider<ItemParticleOption> {
        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final ItemParticleOption options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new BreakingItemParticle(level, x, y, z, xAux, yAux, zAux, getSprite(options.getItem(), level, random));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/BreakingItemParticle$SlimeProvider.class */
    public static class SlimeProvider extends ItemParticleProvider<SimpleParticleType> {
        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new BreakingItemParticle(level, x, y, z, getSprite(new ItemStackTemplate(Items.SLIME_BALL), level, random));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/BreakingItemParticle$SulfurCubeProvider.class */
    public static class SulfurCubeProvider extends ItemParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public SulfurCubeProvider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new BreakingItemParticle(level, x, y, z, this.sprites.first());
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/BreakingItemParticle$CobwebProvider.class */
    public static class CobwebProvider extends ItemParticleProvider<SimpleParticleType> {
        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new BreakingItemParticle(level, x, y, z, getSprite(new ItemStackTemplate(Items.COBWEB), level, random));
        }
    }
}
