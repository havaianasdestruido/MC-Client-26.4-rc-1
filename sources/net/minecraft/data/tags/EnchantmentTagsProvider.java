package net.minecraft.data.tags;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantment;

/* loaded from: client (1).jar:net/minecraft/data/tags/EnchantmentTagsProvider.class */
public abstract class EnchantmentTagsProvider extends TagsProvider<Enchantment> {
    public EnchantmentTagsProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.ENCHANTMENT, lookupProvider);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void tooltipOrder(final HolderLookup.Provider registries, final ResourceKey<Enchantment>... order) {
        tag(EnchantmentTags.TOOLTIP_ORDER).add(order);
        Set<ResourceKey<Enchantment>> set = Set.of((Object[]) order);
        List<String> unlisted = (List) registries.lookupOrThrow((ResourceKey) Registries.ENCHANTMENT).listElements().filter(e -> {
            return !set.contains(e.unwrapKey().get());
        }).map((v0) -> {
            return v0.getRegisteredName();
        }).collect(Collectors.toList());
        if (!unlisted.isEmpty()) {
            throw new IllegalStateException("Not all enchantments were registered for tooltip ordering. Missing: " + String.join(ComponentUtils.DEFAULT_SEPARATOR_TEXT, unlisted));
        }
    }
}
