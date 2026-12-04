package net.minecraft.server;

import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.Map;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/ServerAdvancementManager.class */
public class ServerAdvancementManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Map<Identifier, AdvancementHolder> advancements;
    private final AdvancementTree tree;

    public ServerAdvancementManager(final HolderLookup.Provider registries) {
        HolderLookup.RegistryLookup<Advancement> advancements = registries.lookupOrThrow((ResourceKey) Registries.ADVANCEMENT);
        ImmutableMap.Builder<Identifier, AdvancementHolder> builder = ImmutableMap.builder();
        advancements.listElements().forEach(advancement -> {
            validate(advancement);
            builder.put(advancement.key().identifier(), AdvancementHolder.wrap(advancement));
        });
        this.advancements = builder.buildOrThrow();
        AdvancementTree tree = new AdvancementTree();
        tree.addAll(this.advancements.values());
        tree.repositionNodes();
        this.tree = tree;
    }

    private static void validate(final Holder.Reference<Advancement> advancement) {
        ProblemReporter.Collector problemCollector = new ProblemReporter.Collector();
        advancement.value().validate(problemCollector);
        if (problemCollector.hasAnyProblems()) {
            LOGGER.warn("Found validation problems in advancement {}: \n{}", advancement.key().identifier(), problemCollector.getReport());
        }
    }

    public AdvancementHolder get(final Identifier id) {
        return this.advancements.get(id);
    }

    public AdvancementTree tree() {
        return this.tree;
    }

    public Collection<AdvancementHolder> getAllAdvancements() {
        return this.advancements.values();
    }
}
