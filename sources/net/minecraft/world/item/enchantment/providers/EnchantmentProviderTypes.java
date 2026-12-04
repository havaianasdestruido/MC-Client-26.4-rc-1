package net.minecraft.world.item.enchantment.providers;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/world/item/enchantment/providers/EnchantmentProviderTypes.class */
public interface EnchantmentProviderTypes {
    static void bootstrap(final WritableRegistry<MapCodec<? extends EnchantmentProvider>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<EnchantmentsByCost>>) registry, "by_cost", EnchantmentsByCost.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EnchantmentsByCostWithDifficulty>>) registry, "by_cost_with_difficulty", EnchantmentsByCostWithDifficulty.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SingleEnchantment>>) registry, "single", SingleEnchantment.CODEC);
    }
}
