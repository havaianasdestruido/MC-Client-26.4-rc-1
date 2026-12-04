package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/* loaded from: client (1).jar:net/minecraft/client/particle/FallingParticle.class */
public class FallingParticle extends SingleQuadParticle {
    private static final float ACCELERATION_SCALE = 0.0025f;
    private static final int INITIAL_LIFETIME = 300;
    private static final int CURVE_ENDPOINT_TIME = 300;
    private float rotSpeed;
    private final float spinAcceleration;
    private final float windBig;
    private final boolean swirl;
    private final boolean flowAway;
    private final double xaFlowScale;
    private final double zaFlowScale;
    private final double swirlPeriod;

    /* JADX INFO: Access modifiers changed from: protected */
    public FallingParticle(final ClientLevel level, final double x, final double y, final double z, final TextureAtlasSprite sprite, final float fallAcceleration, final float sideAcceleration, final boolean swirl, final boolean flowAway, final float scale, final float startVelocity) {
        super(level, x, y, z, sprite);
        this.rotSpeed = (float) Math.toRadians(this.random.nextBoolean() ? -30.0d : 30.0d);
        this.spinAcceleration = (float) Math.toRadians(this.random.nextBoolean() ? -5.0d : 5.0d);
        this.windBig = sideAcceleration;
        this.swirl = swirl;
        this.flowAway = flowAway;
        this.lifetime = 300;
        this.gravity = fallAcceleration * 1.2f * ACCELERATION_SCALE;
        float size = scale * (this.random.nextBoolean() ? 0.05f : 0.075f);
        this.quadSize = size;
        setSize(size, size);
        this.friction = 1.0f;
        this.yd = -startVelocity;
        float particleRandom = this.random.nextFloat();
        this.xaFlowScale = Math.cos(Math.toRadians(particleRandom * 60.0f)) * this.windBig;
        this.zaFlowScale = Math.sin(Math.toRadians(particleRandom * 60.0f)) * this.windBig;
        this.swirlPeriod = Math.toRadians(1000.0f + (particleRandom * 3000.0f));
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        int i = this.lifetime;
        this.lifetime = i - 1;
        if (i <= 0) {
            remove();
        }
        if (this.removed) {
            return;
        }
        float aliveTicks = 300 - this.lifetime;
        float relativeAge = Math.min(aliveTicks / 300.0f, 1.0f);
        double xa = 0.0d;
        double za = 0.0d;
        if (this.flowAway) {
            xa = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE + (this.xaFlowScale * Math.pow(relativeAge, 1.25d));
            za = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE + (this.zaFlowScale * Math.pow(relativeAge, 1.25d));
        }
        if (this.swirl) {
            xa += relativeAge * Math.cos(relativeAge * this.swirlPeriod) * this.windBig;
            za += relativeAge * Math.sin(relativeAge * this.swirlPeriod) * this.windBig;
        }
        this.xd += xa * 0.0024999999441206455d;
        this.zd += za * 0.0024999999441206455d;
        this.yd -= this.gravity;
        this.rotSpeed += this.spinAcceleration / 20.0f;
        this.oRoll = this.roll;
        this.roll += this.rotSpeed / 20.0f;
        move(this.xd, this.yd, this.zd);
        if (this.onGround || (this.lifetime < 299 && (this.xd == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || this.zd == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE))) {
            remove();
        }
        if (this.removed) {
            return;
        }
        this.xd *= this.friction;
        this.yd *= this.friction;
        this.zd *= this.friction;
        this.age++;
    }
}
