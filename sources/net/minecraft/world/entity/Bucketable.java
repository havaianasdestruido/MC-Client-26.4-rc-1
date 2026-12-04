package net.minecraft.world.entity;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/entity/Bucketable.class */
public interface Bucketable {
    boolean fromBucket();

    void setFromBucket(final boolean fromBucket);

    void saveToBucketTag(final ItemStack bucket);

    void loadFromBucketTag(final CompoundTag tag);

    ItemStack getBucketItemStack();

    SoundEvent getPickupSound();

    @Deprecated
    static void saveDefaultDataToBucketTag(final Mob entity, final ItemStack bucket) {
        bucket.copyFrom(DataComponents.CUSTOM_NAME, entity);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket, tag -> {
            if (entity.isNoAi()) {
                tag.putBoolean(Mob.TAG_NO_AI, entity.isNoAi());
            }
            if (entity.isSilent()) {
                tag.putBoolean(Entity.TAG_SILENT, entity.isSilent());
            }
            if (entity.isNoGravity()) {
                tag.putBoolean(Entity.TAG_NO_GRAVITY, entity.isNoGravity());
            }
            if (entity.hasGlowingTag()) {
                tag.putBoolean(Entity.TAG_GLOWING, entity.hasGlowingTag());
            }
            if (entity.isPermanentlyInvulnerable()) {
                tag.putBoolean(Entity.TAG_INVULNERABLE, entity.isPermanentlyInvulnerable());
            }
            if (entity.isPersistenceRequired()) {
                tag.putBoolean(Mob.TAG_PERSISTENCE_REQUIRED, entity.isPersistenceRequired());
            }
            tag.putFloat(LivingEntity.TAG_HEALTH, entity.getHealth());
        });
    }

    @Deprecated
    static void loadDefaultDataFromBucketTag(final Mob entity, final CompoundTag tag) {
        Optional<Boolean> optional = tag.getBoolean(Mob.TAG_NO_AI);
        Objects.requireNonNull(entity);
        optional.ifPresent((v1) -> {
            r1.setNoAi(v1);
        });
        Optional<Boolean> optional2 = tag.getBoolean(Entity.TAG_SILENT);
        Objects.requireNonNull(entity);
        optional2.ifPresent((v1) -> {
            r1.setSilent(v1);
        });
        Optional<Boolean> optional3 = tag.getBoolean(Entity.TAG_NO_GRAVITY);
        Objects.requireNonNull(entity);
        optional3.ifPresent((v1) -> {
            r1.setNoGravity(v1);
        });
        Optional<Boolean> optional4 = tag.getBoolean(Entity.TAG_GLOWING);
        Objects.requireNonNull(entity);
        optional4.ifPresent((v1) -> {
            r1.setGlowingTag(v1);
        });
        Optional<Boolean> optional5 = tag.getBoolean(Entity.TAG_INVULNERABLE);
        Objects.requireNonNull(entity);
        optional5.ifPresent((v1) -> {
            r1.setPermanentlyInvulnerable(v1);
        });
        tag.getBoolean(Mob.TAG_PERSISTENCE_REQUIRED).ifPresent(required -> {
            if (required.booleanValue()) {
                entity.setPersistenceRequired();
            }
        });
        Optional<Float> optional6 = tag.getFloat(LivingEntity.TAG_HEALTH);
        Objects.requireNonNull(entity);
        optional6.ifPresent((v1) -> {
            r1.setHealth(v1);
        });
    }

    /* JADX WARN: Multi-variable type inference failed */
    static <T extends LivingEntity & Bucketable> Optional<InteractionResult> bucketMobPickup(final Player player, final InteractionHand hand, final T pickupEntity) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (pickupEntity.canBePickedUpWithBucket(itemStack) && pickupEntity.isAlive()) {
            pickupEntity.playSound(pickupEntity.getPickupSound(), 1.0f, 1.0f);
            ItemStack bucket = pickupEntity.getBucketItemStack();
            pickupEntity.saveToBucketTag(bucket);
            ItemStack result = ItemUtils.createFilledResult(itemStack, player, bucket, false);
            player.setItemInHand(hand, result);
            Level level = pickupEntity.level();
            if (!level.isClientSide() && (player instanceof ServerPlayer)) {
                ServerPlayer serverPlayer = (ServerPlayer) player;
                CriteriaTriggers.FILLED_BUCKET.trigger(serverPlayer, bucket);
            }
            if (pickupEntity instanceof Leashable) {
                Leashable leashable = (Leashable) pickupEntity;
                leashable.dropLeash();
            }
            pickupEntity.discard();
            return Optional.of(InteractionResult.SUCCESS);
        }
        return Optional.empty();
    }

    default boolean canBePickedUpWithBucket(final ItemStack itemStack) {
        return itemStack.getItem() == Items.WATER_BUCKET;
    }
}
