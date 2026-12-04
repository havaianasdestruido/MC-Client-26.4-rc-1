package net.minecraft.world.entity.npc.wanderingtrader;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.InteractGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.UseItemGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeSets;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/npc/wanderingtrader/WanderingTrader.class */
public class WanderingTrader extends AbstractVillager {
    private static final int DEFAULT_DESPAWN_DELAY = 0;
    private BlockPos wanderTarget;
    private int despawnDelay;

    public WanderingTrader(final EntityType<? extends WanderingTrader> type, final Level level) {
        super(type, level);
        this.despawnDelay = 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(0, new UseItemGoal(this, PotionContents.createItemStack(Items.POTION, Potions.INVISIBILITY), SoundEvents.WANDERING_TRADER_DISAPPEARED, e -> {
            return level().isDarkOutside() && !e.isInvisible();
        }));
        this.goalSelector.addGoal(0, new UseItemGoal(this, new ItemStack(Items.MILK_BUCKET), SoundEvents.WANDERING_TRADER_REAPPEARED, e2 -> {
            return level().isBrightOutside() && e2.isInvisible();
        }));
        this.goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        this.goalSelector.addGoal(1, new AvoidEntityGoal(this, Zombie.class, 8.0f, 0.5d, 0.5d));
        this.goalSelector.addGoal(1, new AvoidEntityGoal(this, Evoker.class, 12.0f, 0.5d, 0.5d));
        this.goalSelector.addGoal(1, new AvoidEntityGoal(this, Vindicator.class, 8.0f, 0.5d, 0.5d));
        this.goalSelector.addGoal(1, new AvoidEntityGoal(this, Vex.class, 8.0f, 0.5d, 0.5d));
        this.goalSelector.addGoal(1, new AvoidEntityGoal(this, Pillager.class, 15.0f, 0.5d, 0.5d));
        this.goalSelector.addGoal(1, new AvoidEntityGoal(this, Illusioner.class, 12.0f, 0.5d, 0.5d));
        this.goalSelector.addGoal(1, new AvoidEntityGoal(this, Zoglin.class, 10.0f, 0.5d, 0.5d));
        this.goalSelector.addGoal(1, new PanicGoal(this, 0.5d));
        this.goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        this.goalSelector.addGoal(2, new WanderToPositionGoal(this, this, 2.0d, 0.35d));
        this.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.35d));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.35d));
        this.goalSelector.addGoal(9, new InteractGoal(this, Player.class, 3.0f, 1.0f));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0f));
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return null;
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager, net.minecraft.world.item.trading.Merchant
    public boolean showProgressBar() {
        return false;
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        if (isAlive() && !isTrading() && !isBaby()) {
            if (hand == InteractionHand.MAIN_HAND) {
                player.awardStat(Stats.TALKED_TO_VILLAGER);
            }
            if (!level().isClientSide()) {
                if (getOffers().isEmpty()) {
                    return InteractionResult.CONSUME;
                }
                setTradingPlayer(player);
                openTradingScreen(player, getDisplayName(), 1);
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return super.mobInteract(player, hand);
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager
    protected void updateTrades(final ServerLevel level) {
        MerchantOffers offers = getOffers();
        addOffersFromTradeSet(level, offers, TradeSets.WANDERING_TRADER_BUYING);
        addOffersFromTradeSet(level, offers, TradeSets.WANDERING_TRADER_UNCOMMON);
        addOffersFromTradeSet(level, offers, TradeSets.WANDERING_TRADER_COMMON);
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("DespawnDelay", this.despawnDelay);
        output.storeNullable("wander_target", BlockPos.CODEC, this.wanderTarget);
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.despawnDelay = input.getIntOr("DespawnDelay", 0);
        this.wanderTarget = (BlockPos) input.read("wander_target", BlockPos.CODEC).orElse(null);
        setAge(Math.max(0, getAge()));
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        return false;
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager
    protected void rewardTradeXp(final MerchantOffer offer) {
        if (offer.shouldRewardExp()) {
            int popXp = 3 + this.random.nextInt(4);
            level().addFreshEntity(new ExperienceOrb(level(), getX(), getY() + 0.5d, getZ(), popXp));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (isTrading()) {
            return SoundEvents.WANDERING_TRADER_TRADE;
        }
        return SoundEvents.WANDERING_TRADER_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.WANDERING_TRADER_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.WANDERING_TRADER_DEATH;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Optional<Holder<SoundEvent>> getConsumeSoundOverride(final ItemStack itemStack) {
        if (itemStack.is((ItemStack) Items.MILK_BUCKET)) {
            return Optional.of(SoundEvents.WANDERING_TRADER_DRINK_MILK);
        }
        return Optional.of(SoundEvents.WANDERING_TRADER_DRINK_POTION);
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager
    protected SoundEvent getTradeUpdatedSound(final boolean validTrade) {
        return validTrade ? SoundEvents.WANDERING_TRADER_YES : SoundEvents.WANDERING_TRADER_NO;
    }

    @Override // net.minecraft.world.entity.npc.villager.AbstractVillager, net.minecraft.world.item.trading.Merchant
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.WANDERING_TRADER_YES;
    }

    public void setDespawnDelay(final int despawnDelay) {
        this.despawnDelay = despawnDelay;
    }

    public int getDespawnDelay() {
        return this.despawnDelay;
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide()) {
            maybeDespawn();
        }
    }

    private void maybeDespawn() {
        if (this.despawnDelay <= 0 || isTrading()) {
            return;
        }
        int i = this.despawnDelay - 1;
        this.despawnDelay = i;
        if (i == 0) {
            discard();
        }
    }

    public void setWanderTarget(final BlockPos pos) {
        this.wanderTarget = pos;
    }

    private BlockPos getWanderTarget() {
        return this.wanderTarget;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/npc/wanderingtrader/WanderingTrader$WanderToPositionGoal.class */
    private class WanderToPositionGoal extends Goal {
        private final WanderingTrader trader;
        private final double stopDistance;
        private final double speedModifier;
        final /* synthetic */ WanderingTrader this$0;

        public WanderToPositionGoal(final WanderingTrader this$0, final WanderingTrader trader, final double stopDistance, final double speedModifier) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.trader = trader;
            this.stopDistance = stopDistance;
            this.speedModifier = speedModifier;
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.trader.setWanderTarget(null);
            this.this$0.navigation.stop();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            BlockPos wanderPosition = this.trader.getWanderTarget();
            return wanderPosition != null && isTooFarAway(wanderPosition, this.stopDistance);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            BlockPos wanderPosition = this.trader.getWanderTarget();
            if (wanderPosition != null && this.this$0.navigation.isDone()) {
                if (!isTooFarAway(wanderPosition, 10.0d)) {
                    this.this$0.navigation.moveTo(wanderPosition.getX(), wanderPosition.getY(), wanderPosition.getZ(), this.speedModifier);
                    return;
                }
                Vec3 dir = new Vec3(wanderPosition.getX() - this.trader.getX(), wanderPosition.getY() - this.trader.getY(), wanderPosition.getZ() - this.trader.getZ()).normalize();
                Vec3 targetPos = dir.scale(10.0d).add(this.trader.getX(), this.trader.getY(), this.trader.getZ());
                this.this$0.navigation.moveTo(targetPos.x, targetPos.y, targetPos.z, this.speedModifier);
            }
        }

        private boolean isTooFarAway(final BlockPos pos, final double distance) {
            return !pos.closerToCenterThan(this.trader.position(), distance);
        }
    }
}
