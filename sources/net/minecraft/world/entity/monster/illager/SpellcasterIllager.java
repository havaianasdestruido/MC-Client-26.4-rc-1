package net.minecraft.world.entity.monster.illager;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.EnumSet;
import java.util.Objects;
import java.util.function.IntFunction;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/SpellcasterIllager.class */
public abstract class SpellcasterIllager extends AbstractIllager {
    private static final EntityDataAccessor<Byte> DATA_SPELL_CASTING_ID = SynchedEntityData.defineId(SpellcasterIllager.class, EntityDataSerializers.BYTE);
    private static final int DEFAULT_SPELLCASTING_TICKS = 0;
    protected int spellCastingTickCount;
    private IllagerSpell currentSpell;

    protected abstract SoundEvent getCastingSoundEvent();

    /* JADX INFO: Access modifiers changed from: protected */
    public SpellcasterIllager(final EntityType<? extends SpellcasterIllager> type, final Level level) {
        super(type, level);
        this.spellCastingTickCount = 0;
        this.currentSpell = IllagerSpell.NONE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.raid.Raider, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_SPELL_CASTING_ID, (byte) 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.raid.Raider, net.minecraft.world.entity.monster.PatrollingMonster, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.spellCastingTickCount = input.getIntOr("SpellTicks", 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.raid.Raider, net.minecraft.world.entity.monster.PatrollingMonster, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("SpellTicks", this.spellCastingTickCount);
    }

    @Override // net.minecraft.world.entity.monster.illager.AbstractIllager
    public AbstractIllager.IllagerArmPose getArmPose() {
        if (isCastingSpell()) {
            return AbstractIllager.IllagerArmPose.SPELLCASTING;
        }
        if (isCelebrating()) {
            return AbstractIllager.IllagerArmPose.CELEBRATING;
        }
        return AbstractIllager.IllagerArmPose.CROSSED;
    }

    public boolean isCastingSpell() {
        return level().isClientSide() ? ((Byte) this.entityData.get(DATA_SPELL_CASTING_ID)).byteValue() > 0 : this.spellCastingTickCount > 0;
    }

    public void setIsCastingSpell(final IllagerSpell spell) {
        this.currentSpell = spell;
        this.entityData.set(DATA_SPELL_CASTING_ID, Byte.valueOf((byte) spell.id));
    }

    protected IllagerSpell getCurrentSpell() {
        if (!level().isClientSide()) {
            return this.currentSpell;
        }
        return IllagerSpell.byId(((Byte) this.entityData.get(DATA_SPELL_CASTING_ID)).byteValue());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        super.customServerAiStep(level);
        if (this.spellCastingTickCount > 0) {
            this.spellCastingTickCount--;
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (level().isClientSide() && isCastingSpell()) {
            IllagerSpell spell = getCurrentSpell();
            float red = (float) spell.spellColor[0];
            float green = (float) spell.spellColor[1];
            float blue = (float) spell.spellColor[2];
            float bodyAngle = (this.yBodyRot * 0.017453292f) + (Mth.cos(this.tickCount * 0.6662f) * 0.25f);
            float cos = Mth.cos(bodyAngle);
            float sin = Mth.sin(bodyAngle);
            double handDistance = 0.6d * getScale();
            double handHeight = 1.8d * getScale();
            level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, red, green, blue), getX() + (cos * handDistance), getY() + handHeight, getZ() + (sin * handDistance), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, red, green, blue), getX() - (cos * handDistance), getY() + handHeight, getZ() - (sin * handDistance), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    protected int getSpellCastingTime() {
        return this.spellCastingTickCount;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/SpellcasterIllager$SpellcasterCastingSpellGoal.class */
    public class SpellcasterCastingSpellGoal extends Goal {
        final /* synthetic */ SpellcasterIllager this$0;

        public SpellcasterCastingSpellGoal(final SpellcasterIllager this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.this$0.getSpellCastingTime() > 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            super.start();
            this.this$0.navigation.stop();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            super.stop();
            this.this$0.setIsCastingSpell(IllagerSpell.NONE);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.this$0.getTarget() != null) {
                this.this$0.getLookControl().setLookAt(this.this$0.getTarget(), this.this$0.getMaxHeadYRot(), this.this$0.getMaxHeadXRot());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/SpellcasterIllager$SpellcasterUseSpellGoal.class */
    public abstract class SpellcasterUseSpellGoal extends Goal {
        protected int attackWarmupDelay;
        protected int nextAttackTickCount;
        final /* synthetic */ SpellcasterIllager this$0;

        protected abstract void performSpellCasting();

        protected abstract int getCastingTime();

        protected abstract int getCastingInterval();

        protected abstract SoundEvent getSpellPrepareSound();

        protected abstract IllagerSpell getSpell();

        /* JADX INFO: Access modifiers changed from: protected */
        public SpellcasterUseSpellGoal(final SpellcasterIllager this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            LivingEntity target = this.this$0.getTarget();
            if (target == null || !target.isAlive() || this.this$0.isCastingSpell() || this.this$0.tickCount < this.nextAttackTickCount) {
                return false;
            }
            return true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            LivingEntity target = this.this$0.getTarget();
            return target != null && target.isAlive() && this.attackWarmupDelay > 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.attackWarmupDelay = adjustedTickDelay(getCastWarmupTime());
            this.this$0.spellCastingTickCount = getCastingTime();
            this.nextAttackTickCount = this.this$0.tickCount + getCastingInterval();
            SoundEvent spellPrepareSound = getSpellPrepareSound();
            if (spellPrepareSound != null) {
                this.this$0.playSound(spellPrepareSound);
            }
            this.this$0.setIsCastingSpell(getSpell());
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            this.attackWarmupDelay--;
            if (this.attackWarmupDelay == 0) {
                performSpellCasting();
                this.this$0.playSound(this.this$0.getCastingSoundEvent());
            }
        }

        protected int getCastWarmupTime() {
            return 20;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/SpellcasterIllager$IllagerSpell.class */
    public enum IllagerSpell {
        NONE(0, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE),
        SUMMON_VEX(1, 0.7d, 0.7d, 0.8d),
        FANGS(2, 0.4d, 0.3d, 0.35d),
        WOLOLO(3, 0.7d, 0.5d, 0.2d),
        DISAPPEAR(4, 0.3d, 0.3d, 0.8d),
        BLINDNESS(5, 0.1d, 0.1d, 0.2d);
        
        private static final IntFunction<IllagerSpell> BY_ID = ByIdMap.continuous(e -> {
            return e.id;
        }, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        private final int id;
        private final double[] spellColor;

        IllagerSpell(final int id, final double red, final double green, final double blue) {
            this.id = id;
            this.spellColor = new double[]{red, green, blue};
        }

        public static IllagerSpell byId(final int id) {
            return BY_ID.apply(id);
        }
    }
}
