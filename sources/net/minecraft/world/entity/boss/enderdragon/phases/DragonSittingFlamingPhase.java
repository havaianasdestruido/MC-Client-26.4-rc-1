package net.minecraft.world.entity.boss.enderdragon.phases;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/boss/enderdragon/phases/DragonSittingFlamingPhase.class */
public class DragonSittingFlamingPhase extends AbstractDragonSittingPhase {
    private static final int FLAME_DURATION = 200;
    private static final int SITTING_FLAME_ATTACKS_COUNT = 4;
    private static final int WARMUP_TIME = 10;
    private int flameTicks;
    private int flameCount;
    private AreaEffectCloud flame;

    public DragonSittingFlamingPhase(final EnderDragon dragon) {
        super(dragon);
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public void doClientTick() {
        this.flameTicks++;
        if (this.flameTicks % 2 == 0 && this.flameTicks < 10) {
            Vec3 look = this.dragon.getHeadLookVector(1.0f).normalize();
            look.yRot(-0.7853982f);
            double particleX = this.dragon.head.getX();
            double particleY = this.dragon.head.getY(0.5d);
            double particleZ = this.dragon.head.getZ();
            for (int i = 0; i < 8; i++) {
                double px = particleX + (this.dragon.getRandom().nextGaussian() / 2.0d);
                double py = particleY + (this.dragon.getRandom().nextGaussian() / 2.0d);
                double pz = particleZ + (this.dragon.getRandom().nextGaussian() / 2.0d);
                for (int j = 0; j < 6; j++) {
                    this.dragon.level().addParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0f), px, py, pz, (-look.x) * 0.07999999821186066d * j, (-look.y) * 0.6000000238418579d, (-look.z) * 0.07999999821186066d * j);
                }
                look.yRot(0.19634955f);
            }
        }
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public void doServerTick(final ServerLevel level) {
        this.flameTicks++;
        if (this.flameTicks >= 200) {
            if (this.flameCount >= 4) {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.TAKEOFF);
            } else {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_SCANNING);
            }
        } else if (this.flameTicks == 10) {
            Vec3 look = new Vec3(this.dragon.head.getX() - this.dragon.getX(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.dragon.head.getZ() - this.dragon.getZ()).normalize();
            double x = this.dragon.head.getX() + ((look.x * 5.0d) / 2.0d);
            double z = this.dragon.head.getZ() + ((look.z * 5.0d) / 2.0d);
            double initialY = this.dragon.head.getY(0.5d);
            double y = initialY;
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y, z);
            while (true) {
                if (!level.isEmptyBlock(pos)) {
                    break;
                }
                y -= 1.0d;
                if (y < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                    y = initialY;
                    break;
                }
                pos.set(x, y, z);
            }
            this.flame = new AreaEffectCloud(level, x, Mth.floor(y) + 1, z);
            this.flame.setOwner(this.dragon);
            this.flame.setRadius(5.0f);
            this.flame.setDuration(200);
            this.flame.setCustomParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0f));
            this.flame.setPotionDurationScale(0.25f);
            this.flame.addEffect(new MobEffectInstance(MobEffects.INSTANT_DAMAGE));
            level.addFreshEntity(this.flame);
        }
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public void begin() {
        this.flameTicks = 0;
        this.flameCount++;
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public void end() {
        if (this.flame != null) {
            this.flame.discard();
            this.flame = null;
        }
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public EnderDragonPhase<DragonSittingFlamingPhase> getPhase() {
        return EnderDragonPhase.SITTING_FLAMING;
    }

    public void resetFlameCount() {
        this.flameCount = 0;
    }
}
