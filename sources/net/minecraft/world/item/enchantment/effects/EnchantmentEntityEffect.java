package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.AllOf;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/item/enchantment/effects/EnchantmentEntityEffect.class */
public interface EnchantmentEntityEffect extends EnchantmentLocationBasedEffect {
    public static final Codec<EnchantmentEntityEffect> CODEC = BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, Function.identity());

    void apply(ServerLevel serverLevel, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 position);

    @Override // net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect
    MapCodec<? extends EnchantmentEntityEffect> codec();

    static void bootstrap(final WritableRegistry<MapCodec<? extends EnchantmentEntityEffect>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<AllOf.EntityEffects>>) registry, "all_of", AllOf.EntityEffects.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ApplyMobEffect>>) registry, "apply_mob_effect", ApplyMobEffect.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ChangeItemDamage>>) registry, "change_item_damage", ChangeItemDamage.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<DamageEntity>>) registry, "damage_entity", DamageEntity.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ExplodeEffect>>) registry, "explode", ExplodeEffect.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Ignite>>) registry, "ignite", Ignite.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ApplyEntityImpulse>>) registry, "apply_impulse", ApplyEntityImpulse.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ApplyExhaustion>>) registry, "apply_exhaustion", ApplyExhaustion.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<PlaySoundEffect>>) registry, "play_sound", PlaySoundEffect.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ReplaceBlock>>) registry, "replace_block", ReplaceBlock.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ReplaceDisk>>) registry, "replace_disk", ReplaceDisk.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RunFunction>>) registry, "run_function", RunFunction.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetBlockProperties>>) registry, "set_block_properties", SetBlockProperties.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SpawnParticlesEffect>>) registry, "spawn_particles", SpawnParticlesEffect.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SummonEntityEffect>>) registry, "summon_entity", SummonEntityEffect.CODEC);
    }

    @Override // net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect
    default void onChangedBlock(final ServerLevel serverLevel, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity, final Vec3 position, final boolean becameActive) {
        apply(serverLevel, enchantmentLevel, item, entity, position);
    }
}
