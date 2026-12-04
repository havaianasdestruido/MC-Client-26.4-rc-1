package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/predicates/LootItemConditionTypes.class */
public class LootItemConditionTypes {
    public static void bootstrap(final WritableRegistry<MapCodec<? extends LootItemCondition>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<InvertedLootItemCondition>>) registry, "inverted", InvertedLootItemCondition.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<AnyOfCondition>>) registry, "any_of", AnyOfCondition.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<AllOfCondition>>) registry, "all_of", AllOfCondition.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<LootItemRandomChanceCondition>>) registry, "random_chance", LootItemRandomChanceCondition.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<LootItemRandomChanceWithEnchantedBonusCondition>>) registry, "random_chance_with_enchanted_bonus", LootItemRandomChanceWithEnchantedBonusCondition.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<LootItemEntityPropertyCondition>>) registry, "entity_properties", LootItemEntityPropertyCondition.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<LootItemKilledByPlayerCondition>>) registry, "killed_by_player", LootItemKilledByPlayerCondition.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EntityHasScoreCondition>>) registry, "entity_scores", EntityHasScoreCondition.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<MatchBlock>>) registry, "match_block", MatchBlock.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<MatchTool>>) registry, "match_tool", MatchTool.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BonusLevelTableCondition>>) registry, "table_bonus", BonusLevelTableCondition.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ExplosionCondition>>) registry, "survives_explosion", ExplosionCondition.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<DamageSourceCondition>>) registry, "damage_source_properties", DamageSourceCondition.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<LocationCheck>>) registry, "location_check", LocationCheck.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<WeatherCheck>>) registry, "weather_check", WeatherCheck.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<TimeCheck>>) registry, "time_check", TimeCheck.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<IntValueCheck>>) registry, "int_value_check", IntValueCheck.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FloatValueCheck>>) registry, "float_value_check", FloatValueCheck.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EnchantmentActiveCheck>>) registry, "enchantment_active_check", EnchantmentActiveCheck.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EnvironmentAttributeCheck<?>>>) registry, "environment_attribute_check", EnvironmentAttributeCheck.MAP_CODEC);
    }
}
