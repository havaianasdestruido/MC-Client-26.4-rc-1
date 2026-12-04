package net.minecraft.advancements.predicates.entity;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemInstance;

/* loaded from: client (1).jar:net/minecraft/advancements/predicates/entity/EntitySubPredicates.class */
public class EntitySubPredicates {
    public static void bootstrap(final WritableRegistry<Codec<? extends EntitySubPredicate>> registry) {
        Registry.register((WritableRegistry<? super Codec<EntityTypePredicate>>) registry, "entity_type", EntityTypePredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<EntityLocationPredicate>>) registry, "location", EntityLocationPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<SteppingOnPredicate>>) registry, "stepping_on", SteppingOnPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<MovementAffectedByPredicate>>) registry, "movement_affected_by", MovementAffectedByPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<DistanceToPlayerPredicate>>) registry, "distance", DistanceToPlayerPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<MovementPredicate>>) registry, "movement", MovementPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<EntityEffectsPredicate>>) registry, "effects", EntityEffectsPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<EntityNbtPredicate>>) registry, "nbt", EntityNbtPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<EntityFlagsPredicate>>) registry, "flags", EntityFlagsPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<EntityEquipmentPredicate>>) registry, LivingEntity.TAG_EQUIPMENT, EntityEquipmentPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<PeriodicEntityTickPredicate>>) registry, "periodic_tick", PeriodicEntityTickPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<VehiclePredicate>>) registry, "vehicle", VehiclePredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<PassengerPredicate>>) registry, "passenger", PassengerPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<TargetedEntityPredicate>>) registry, "targeted_entity", TargetedEntityPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<TeamPredicate>>) registry, "team", TeamPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<EntitySlotsPredicate>>) registry, "slots", EntitySlotsPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<EntityExactDataComponentsPredicate>>) registry, ItemInstance.FIELD_COMPONENTS, EntityExactDataComponentsPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<EntityPartialComponentsPredicate>>) registry, "predicates", EntityPartialComponentsPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<EntityTagPredicate>>) registry, "entity_tags", EntityTagPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<LightningBoltPredicate>>) registry, "type_specific/lightning", LightningBoltPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<FishingHookPredicate>>) registry, "type_specific/fishing_hook", FishingHookPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<PlayerPredicate>>) registry, "type_specific/player", PlayerPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<CubeMobPredicate>>) registry, "type_specific/cube_mob", CubeMobPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<RaiderPredicate>>) registry, "type_specific/raider", RaiderPredicate.CODEC);
        Registry.register((WritableRegistry<? super Codec<SheepPredicate>>) registry, "type_specific/sheep", SheepPredicate.CODEC);
    }
}
