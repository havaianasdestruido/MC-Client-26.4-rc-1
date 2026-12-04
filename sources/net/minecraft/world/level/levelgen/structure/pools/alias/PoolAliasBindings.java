package net.minecraft.world.level.levelgen.structure.pools.alias;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/pools/alias/PoolAliasBindings.class */
public class PoolAliasBindings {
    public static void bootstrap(final WritableRegistry<MapCodec<? extends PoolAliasBinding>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<RandomPoolAlias>>) registry, "random", RandomPoolAlias.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RandomGroupPoolAlias>>) registry, "random_group", RandomGroupPoolAlias.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<DirectPoolAlias>>) registry, "direct", DirectPoolAlias.CODEC);
    }

    public static void registerTargetsAsPools(final BootstrapContext<StructureTemplatePool> context, final Holder<StructureTemplatePool> emptyPool, final List<PoolAliasBinding> aliasBindings) {
        aliasBindings.stream().flatMap((v0) -> {
            return v0.allTargets();
        }).map(key -> {
            return key.identifier().getPath();
        }).forEach(path -> {
            Pools.register(context, path, new StructureTemplatePool(emptyPool, List.of(Pair.of(StructurePoolElement.single(path), 1)), StructureTemplatePool.Projection.RIGID));
        });
    }
}
