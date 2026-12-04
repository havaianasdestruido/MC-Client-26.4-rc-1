package net.minecraft.data.advancements;

import java.util.List;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.registries.SingleRegistryBootstrap;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;

/* loaded from: client (1).jar:net/minecraft/data/advancements/AdvancementProvider.class */
public class AdvancementProvider implements SingleRegistryBootstrap<Advancement> {
    private final List<AdvancementSubProvider.Factory> subProviders;

    public AdvancementProvider(final List<AdvancementSubProvider.Factory> subProviders) {
        this.subProviders = subProviders;
    }

    @Override // net.minecraft.core.registries.SingleRegistryBootstrap
    public void run(final BootstrapContext<Advancement> output) {
        for (AdvancementSubProvider.Factory subProvider : this.subProviders) {
            subProvider.create(output).generate();
        }
    }
}
