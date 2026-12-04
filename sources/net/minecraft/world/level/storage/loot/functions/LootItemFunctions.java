package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/LootItemFunctions.class */
public class LootItemFunctions {
    public static final Codec<LootItemFunction> TYPED_CODEC = BuiltInRegistries.LOOT_FUNCTION_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, c -> {
        return c;
    });
    public static final Codec<LootItemFunction> DIRECT_CODEC = Codec.lazyInitialized(() -> {
        return Codec.either(TYPED_CODEC, SequenceFunction.INLINE_CODEC).xmap(typedOrList -> {
            return (LootItemFunction) typedOrList.map(f -> {
                return f;
            }, f2 -> {
                return f2;
            });
        }, function -> {
            if (function instanceof SequenceFunction) {
                SequenceFunction sequence = (SequenceFunction) function;
                if (sequence.canUseInlineCodec()) {
                    return Either.right(sequence);
                }
            }
            return Either.left(function);
        });
    });
    public static final Codec<Holder<LootItemFunction>> CODEC = RegistryCodecs.holder(Registries.ITEM_MODIFIER, DIRECT_CODEC);
    public static final Codec<HolderSet<LootItemFunction>> LIST_CODEC = RegistryCodecs.holderSet(Registries.ITEM_MODIFIER, TYPED_CODEC);

    public static void bootstrap(final WritableRegistry<MapCodec<? extends LootItemFunction>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<SetItemCountFunction>>) registry, "set_count", SetItemCountFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetItemFunction>>) registry, "set_item", SetItemFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EnchantWithLevelsFunction>>) registry, "enchant_with_levels", EnchantWithLevelsFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EnchantRandomlyFunction>>) registry, "enchant_randomly", EnchantRandomlyFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetEnchantmentsFunction>>) registry, "set_enchantments", SetEnchantmentsFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetCustomDataFunction>>) registry, "set_custom_data", SetCustomDataFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetComponentsFunction>>) registry, "set_components", SetComponentsFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SmeltItemFunction>>) registry, "furnace_smelt", SmeltItemFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EnchantedCountIncreaseFunction>>) registry, "enchanted_count_increase", EnchantedCountIncreaseFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetItemDamageFunction>>) registry, "set_damage", SetItemDamageFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetAttributesFunction>>) registry, "set_attributes", SetAttributesFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetNameFunction>>) registry, "set_name", SetNameFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ExplorationMapFunction>>) registry, "exploration_map", ExplorationMapFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetStewEffectFunction>>) registry, "set_stew_effect", SetStewEffectFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CopyNameFunction>>) registry, "copy_name", CopyNameFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetContainerContents>>) registry, "set_contents", SetContainerContents.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ModifyContainerContents>>) registry, "modify_contents", ModifyContainerContents.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FilteredFunction>>) registry, "filtered", FilteredFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<LimitCount>>) registry, "limit_count", LimitCount.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ApplyBonusCount>>) registry, "apply_bonus", ApplyBonusCount.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetContainerLootTable>>) registry, "set_loot_table", SetContainerLootTable.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ApplyExplosionDecay>>) registry, "explosion_decay", ApplyExplosionDecay.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetLoreFunction>>) registry, "set_lore", SetLoreFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FillPlayerHead>>) registry, "fill_player_head", FillPlayerHead.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CopyCustomDataFunction>>) registry, "copy_custom_data", CopyCustomDataFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CopyBlockState>>) registry, "copy_state", CopyBlockState.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetBannerPatternFunction>>) registry, "set_banner_pattern", SetBannerPatternFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetPotionFunction>>) registry, "set_potion", SetPotionFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetRandomDyesFunction>>) registry, "set_random_dyes", SetRandomDyesFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetRandomPotionFunction>>) registry, "set_random_potion", SetRandomPotionFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetInstrumentFunction>>) registry, "set_instrument", SetInstrumentFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SequenceFunction>>) registry, "sequence", SequenceFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CopyComponentsFunction>>) registry, "copy_components", CopyComponentsFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetFireworksFunction>>) registry, "set_fireworks", SetFireworksFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetFireworkExplosionFunction>>) registry, "set_firework_explosion", SetFireworkExplosionFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetBookCoverFunction>>) registry, "set_book_cover", SetBookCoverFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetWrittenBookPagesFunction>>) registry, "set_written_book_pages", SetWrittenBookPagesFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetWritableBookPagesFunction>>) registry, "set_writable_book_pages", SetWritableBookPagesFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ToggleTooltips>>) registry, "toggle_tooltips", ToggleTooltips.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetOminousBottleAmplifierFunction>>) registry, "set_ominous_bottle_amplifier", SetOminousBottleAmplifierFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetCustomModelDataFunction>>) registry, "set_custom_model_data", SetCustomModelDataFunction.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<DiscardItem>>) registry, "discard", DiscardItem.MAP_CODEC);
    }
}
