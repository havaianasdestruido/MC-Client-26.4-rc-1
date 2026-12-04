package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.effects.AllOf;

/* loaded from: client (1).jar:net/minecraft/world/item/enchantment/effects/EnchantmentValueEffect.class */
public interface EnchantmentValueEffect {
    public static final Codec<EnchantmentValueEffect> CODEC = BuiltInRegistries.ENCHANTMENT_VALUE_EFFECT_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, Function.identity());

    float process(int enchantmentLevel, RandomSource random, float inputValue);

    MapCodec<? extends EnchantmentValueEffect> codec();

    static void bootstrap(final WritableRegistry<MapCodec<? extends EnchantmentValueEffect>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<AddValue>>) registry, "add", AddValue.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<AllOf.ValueEffects>>) registry, "all_of", AllOf.ValueEffects.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<MultiplyValue>>) registry, "multiply", MultiplyValue.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RemoveBinomial>>) registry, "remove_binomial", RemoveBinomial.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ScaleExponentially>>) registry, "exponential", ScaleExponentially.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SetValue>>) registry, "set", SetValue.CODEC);
    }
}
