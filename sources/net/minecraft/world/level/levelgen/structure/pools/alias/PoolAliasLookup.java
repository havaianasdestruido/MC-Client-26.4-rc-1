package net.minecraft.world.level.levelgen.structure.pools.alias;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/pools/alias/PoolAliasLookup.class */
public interface PoolAliasLookup {
    public static final PoolAliasLookup EMPTY = key -> {
        return key;
    };

    ResourceKey<StructureTemplatePool> lookup(final ResourceKey<StructureTemplatePool> alias);

    static PoolAliasLookup create(final List<PoolAliasBinding> poolAliasBindings, final BlockPos pos, final long seed) {
        if (poolAliasBindings.isEmpty()) {
            return EMPTY;
        }
        RandomSource random = RandomSource.create(seed).forkPositional().at(pos);
        ImmutableMap.Builder<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> builder = ImmutableMap.builder();
        poolAliasBindings.forEach(binding -> {
            Objects.requireNonNull(builder);
            binding.forEachResolved(random, (v1, v2) -> {
                r2.put(v1, v2);
            });
        });
        ImmutableMap build = builder.build();
        return resourceKey -> {
            return (ResourceKey) Objects.requireNonNull((ResourceKey) build.getOrDefault(resourceKey, resourceKey), () -> {
                return "alias " + String.valueOf(resourceKey.identifier()) + " was mapped to null value";
            });
        };
    }
}
