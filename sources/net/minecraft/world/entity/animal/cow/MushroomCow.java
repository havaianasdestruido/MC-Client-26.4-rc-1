package net.minecraft.world.entity.animal.cow;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SuspiciousEffectHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/cow/MushroomCow.class */
public class MushroomCow extends AbstractCow implements Shearable {
    private static final int MUTATE_CHANCE = 1024;
    private static final String TAG_STEW_EFFECTS = "stew_effects";
    private SuspiciousStewEffects stewEffects;
    private UUID lastLightningBoltUUID;
    private static final EntityDataAccessor<Integer> DATA_TYPE = SynchedEntityData.defineId(MushroomCow.class, EntityDataSerializers.INT);
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.45f, 0.7f).withEyeHeight(0.69f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, 0.75f, 0.0f));

    public MushroomCow(final EntityType<? extends MushroomCow> type, final Level level) {
        super(type, level);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.PathfinderMob
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        if (level.getBlockState(pos.below()).is((BlockState) Blocks.MYCELIUM)) {
            return 10.0f;
        }
        return level.getPathfindingCostFromLightLevels(pos);
    }

    public static boolean checkMushroomSpawnRules(final EntityType<MushroomCow> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is((TagKey) BlockTags.MOOSHROOMS_SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
    }

    @Override // net.minecraft.world.entity.Entity
    public void thunderHit(final ServerLevel level, final LightningBolt lightningBolt) {
        UUID lightningBoltUUID = lightningBolt.getUUID();
        if (!lightningBoltUUID.equals(this.lastLightningBoltUUID)) {
            setVariant(getVariant() == Variant.RED ? Variant.BROWN : Variant.RED);
            this.lastLightningBoltUUID = lightningBoltUUID;
            playSound(SoundEvents.MOOSHROOM_CONVERT, 2.0f, 1.0f);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_TYPE, Integer.valueOf(Variant.DEFAULT.id));
    }

    @Override // net.minecraft.world.entity.animal.cow.AbstractCow, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack stew;
        SoundEvent milkSound;
        ItemStack itemStack = player.getItemInHand(hand);
        if (itemStack.is((ItemStack) Items.BOWL) && !isBaby()) {
            boolean isSuspicious = false;
            if (this.stewEffects != null) {
                isSuspicious = true;
                stew = new ItemStack(Items.SUSPICIOUS_STEW);
                stew.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, this.stewEffects);
                this.stewEffects = null;
            } else {
                stew = new ItemStack(Items.MUSHROOM_STEW);
            }
            ItemStack bowlOrStew = ItemUtils.createFilledResult(itemStack, player, stew, false);
            player.setItemInHand(hand, bowlOrStew);
            if (isSuspicious) {
                milkSound = SoundEvents.MOOSHROOM_MILK_SUSPICIOUSLY;
            } else {
                milkSound = SoundEvents.MOOSHROOM_MILK;
            }
            playSound(milkSound);
            return InteractionResult.SUCCESS;
        } else if (itemStack.is((ItemStack) Items.SHEARS) && readyForShearing()) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel level2 = (ServerLevel) level;
                shear(level2, SoundSource.PLAYERS, itemStack);
                gameEvent(GameEvent.SHEAR, player);
                itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
            }
            return InteractionResult.SUCCESS;
        } else if (getVariant() == Variant.BROWN && !isBaby()) {
            Optional<SuspiciousStewEffects> effectsFromItemStack = getEffectsFromItemStack(itemStack);
            if (effectsFromItemStack.isEmpty()) {
                return super.mobInteract(player, hand);
            }
            if (this.stewEffects != null) {
                Level level3 = level();
                if (level3 instanceof ServerLevel) {
                    ServerLevel level4 = (ServerLevel) level3;
                    level4.sendParticles((ServerLevel) ParticleTypes.SMOKE, getX(), getY(0.5d), getZ(), 2, 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.2d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, ClientboundLevelParticlesPacket.RandomizationType.ALTERNATIVE_WITH_SPEED);
                }
            } else {
                itemStack.consume(1, player);
                Level level5 = level();
                if (level5 instanceof ServerLevel) {
                    ServerLevel level6 = (ServerLevel) level5;
                    SpellParticleOption particle = SpellParticleOption.create(ParticleTypes.EFFECT, -1, 1.0f);
                    level6.sendParticles((ServerLevel) particle, getX(), getY(0.5d), getZ(), 4, 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.2d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, ClientboundLevelParticlesPacket.RandomizationType.ALTERNATIVE_WITH_SPEED);
                }
                this.stewEffects = effectsFromItemStack.get();
                playSound(SoundEvents.MOOSHROOM_EAT, 2.0f, 1.0f);
            }
            return InteractionResult.SUCCESS;
        } else {
            return super.mobInteract(player, hand);
        }
    }

    @Override // net.minecraft.world.entity.Shearable
    public void shear(final ServerLevel level, final SoundSource soundSource, final ItemStack tool) {
        level.playSound((Entity) null, this, SoundEvents.MOOSHROOM_SHEAR, soundSource);
        convertTo(EntityTypes.COW, ConversionParams.single(this, false, false), cow -> {
            level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(0.5d), getZ(), 1, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            dropFromShearingLootTable(level, BuiltInLootTables.SHEAR_MOOSHROOM, tool, l, drop -> {
                for (int i = 0; i < drop.getCount(); i++) {
                    l.addFreshEntity(new ItemEntity(level(), getX(), getY(1.0d), getZ(), drop.copyWithCount(1)));
                }
            });
        });
    }

    @Override // net.minecraft.world.entity.Shearable
    public boolean readyForShearing() {
        return !isBaby();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Type", Variant.CODEC, getVariant());
        output.storeNullable(TAG_STEW_EFFECTS, SuspiciousStewEffects.CODEC, this.stewEffects);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setVariant((Variant) input.read("Type", Variant.CODEC).orElse(Variant.DEFAULT));
        this.stewEffects = (SuspiciousStewEffects) input.read(TAG_STEW_EFFECTS, SuspiciousStewEffects.CODEC).orElse(null);
    }

    private Optional<SuspiciousStewEffects> getEffectsFromItemStack(final ItemStack itemStack) {
        SuspiciousEffectHolder effectHolder = SuspiciousEffectHolder.tryGet(itemStack.getItem());
        if (effectHolder != null) {
            return Optional.of(effectHolder.getSuspiciousEffects());
        }
        return Optional.empty();
    }

    private void setVariant(final Variant variant) {
        this.entityData.set(DATA_TYPE, Integer.valueOf(variant.id));
    }

    public Variant getVariant() {
        return Variant.byId(((Integer) this.entityData.get(DATA_TYPE)).intValue());
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.MOOSHROOM_VARIANT) {
            return (T) castComponentValue(type, getVariant());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.MOOSHROOM_VARIANT);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.MOOSHROOM_VARIANT) {
            setVariant((Variant) castComponentValue(DataComponents.MOOSHROOM_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }

    @Override // net.minecraft.world.entity.animal.cow.AbstractCow, net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public MushroomCow getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        MushroomCow baby = EntityTypes.MOOSHROOM.create(level, EntitySpawnReason.BREEDING);
        if (baby != null) {
            baby.setVariant(getOffspringVariant((MushroomCow) partner));
        }
        return baby;
    }

    private Variant getOffspringVariant(final MushroomCow mate) {
        Variant babyVariant;
        Variant variant = getVariant();
        Variant mateVariant = mate.getVariant();
        if (variant == mateVariant && this.random.nextInt(1024) == 0) {
            babyVariant = variant == Variant.BROWN ? Variant.RED : Variant.BROWN;
        } else {
            babyVariant = this.random.nextBoolean() ? variant : mateVariant;
        }
        return babyVariant;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/cow/MushroomCow$Variant.class */
    public enum Variant implements StringRepresentable {
        RED("red", 0, Blocks.RED_MUSHROOM.defaultBlockState()),
        BROWN("brown", 1, Blocks.BROWN_MUSHROOM.defaultBlockState());
        
        private final String type;
        private final int id;
        private final BlockState blockState;
        public static final Variant DEFAULT = RED;
        public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);
        public static final EnumStreamCodec<Variant> STREAM_CODEC = ByteBufCodecs.enumCodec(Variant.class, (v0) -> {
            return v0.id();
        }, ByIdMap.OutOfBoundsStrategy.CLAMP);

        Variant(final String type, final int id, final BlockState blockState) {
            this.type = type;
            this.id = id;
            this.blockState = blockState;
        }

        public BlockState getBlockState() {
            return this.blockState;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.type;
        }

        private int id() {
            return this.id;
        }

        private static Variant byId(final int id) {
            return STREAM_CODEC.byId(id);
        }
    }
}
