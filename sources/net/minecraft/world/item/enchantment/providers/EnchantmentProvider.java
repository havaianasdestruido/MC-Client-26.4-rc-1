package net.minecraft.world.item.enchantment.providers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/* loaded from: client (1).jar:net/minecraft/world/item/enchantment/providers/EnchantmentProvider.class */
public interface EnchantmentProvider {
    public static final Codec<EnchantmentProvider> DIRECT_CODEC = BuiltInRegistries.ENCHANTMENT_PROVIDER_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, Function.identity());

    void enchant(ItemStack item, ItemEnchantments.Mutable itemEnchantments, RandomSource random, final DifficultyInstance difficulty);

    MapCodec<? extends EnchantmentProvider> codec();
}
