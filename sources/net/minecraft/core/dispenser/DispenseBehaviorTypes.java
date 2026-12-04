package net.minecraft.core.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/DispenseBehaviorTypes.class */
public interface DispenseBehaviorTypes {
    static void bootstrap(final WritableRegistry<MapCodec<? extends DispenseBehavior>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<BrushArmadilloDispenseBehavior>>) registry, "brush_armadillo", BrushArmadilloDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ChargeRespawnAnchorDispenseBehavior>>) registry, "charge_respawn_anchor", ChargeRespawnAnchorDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ConvertToMudDispenseBehavior>>) registry, "convert_to_mud", ConvertToMudDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<DropItemDispenseBehavior>>) registry, "drop_item", DropItemDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EmptyBucketDispenseBehavior>>) registry, "empty_bucket", EmptyBucketDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EquipDispenseBehavior>>) registry, "equip", EquipDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EquipChestBehavior>>) registry, "equip_chest", EquipChestBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EquipSulfurCubeDispenseBehavior>>) registry, "equip_sulfur_cube", EquipSulfurCubeDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FillBottleDispenseBehavior>>) registry, "fill_bottle", FillBottleDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FillBucketDispenseBehavior>>) registry, "fill_bucket", FillBucketDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<GrowPlantDispenseBehavior>>) registry, "grow_plant", GrowPlantDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<IgniteDispenseBehavior>>) registry, "ignite", IgniteDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<InsertIntoContainerDispenseBehavior>>) registry, "insert_into_container", InsertIntoContainerDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<PlaceArmorStandDispenseBehavior>>) registry, "place_armor_stand", PlaceArmorStandDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<PlaceBoatDispenseBehavior>>) registry, "place_boat", PlaceBoatDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<PlaceMinecartDispenseBehavior>>) registry, "place_minecart", PlaceMinecartDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<PlaceBlockDispenseBehavior>>) registry, "place_block", PlaceBlockDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ShearDispenseBehavior>>) registry, "shear", ShearDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ShootProjectileDispenseBehavior>>) registry, "shoot_projectile", ShootProjectileDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SpawnGolemFromCarvedPumpkinDispenseBehavior>>) registry, "spawn_golem_from_carved_pumpkin", SpawnGolemFromCarvedPumpkinDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SpawnMobDispenseBehavior>>) registry, "spawn_mob", SpawnMobDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SpawnTNTDispenseBehavior>>) registry, "spawn_tnt", SpawnTNTDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SpawnWitherFromWitherSkeletonSkullDispenseBehavior>>) registry, "spawn_wither_from_wither_skeleton_skull", SpawnWitherFromWitherSkeletonSkullDispenseBehavior.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<TransformBlockDispenseBehavior>>) registry, "transform_block", TransformBlockDispenseBehavior.MAP_CODEC);
    }
}
