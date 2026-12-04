package net.minecraft.world.entity.monster;

import java.util.List;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.OfferFlowerGoal;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/ElderGuardian.class */
public class ElderGuardian extends Guardian {
    public static final float ELDER_SIZE_SCALE = EntityTypes.ELDER_GUARDIAN.getWidth() / EntityTypes.GUARDIAN.getWidth();
    private static final int EFFECT_INTERVAL = 1200;
    private static final int EFFECT_RADIUS = 50;
    private static final int EFFECT_DURATION = 6000;
    private static final int EFFECT_AMPLIFIER = 2;
    private static final int EFFECT_DISPLAY_LIMIT = 1200;

    public ElderGuardian(final EntityType<? extends ElderGuardian> type, final Level level) {
        super(type, level);
        setPersistenceRequired();
        if (this.randomStrollGoal != null) {
            this.randomStrollGoal.setInterval(OfferFlowerGoal.OFFER_TICKS);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Guardian.createAttributes().add(Attributes.MOVEMENT_SPEED, 0.30000001192092896d).add(Attributes.ATTACK_DAMAGE, 8.0d).add(Attributes.MAX_HEALTH, 80.0d);
    }

    @Override // net.minecraft.world.entity.monster.Guardian
    public int getAttackDuration() {
        return 60;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.Guardian, net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return isInWater() ? SoundEvents.ELDER_GUARDIAN_AMBIENT : SoundEvents.ELDER_GUARDIAN_AMBIENT_LAND;
    }

    @Override // net.minecraft.world.entity.monster.Guardian, net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return isInWater() ? SoundEvents.ELDER_GUARDIAN_HURT : SoundEvents.ELDER_GUARDIAN_HURT_LAND;
    }

    @Override // net.minecraft.world.entity.monster.Guardian, net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return isInWater() ? SoundEvents.ELDER_GUARDIAN_DEATH : SoundEvents.ELDER_GUARDIAN_DEATH_LAND;
    }

    @Override // net.minecraft.world.entity.monster.Guardian
    protected SoundEvent getFlopSound() {
        return SoundEvents.ELDER_GUARDIAN_FLOP;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        super.customServerAiStep(level);
        if ((this.tickCount + getId()) % 1200 == 0) {
            MobEffectInstance miningFatigue = new MobEffectInstance(MobEffects.MINING_FATIGUE, EFFECT_DURATION, 2);
            List<ServerPlayer> affectedPlayers = MobEffectUtil.addEffectToPlayersAround(level, this, position(), 50.0d, miningFatigue, 1200);
            affectedPlayers.forEach(player -> {
                player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.GUARDIAN_ELDER_EFFECT, isSilent() ? 0.0f : 1.0f));
            });
        }
        if (!hasHome()) {
            setHomeTo(blockPosition(), 16);
        }
    }
}
