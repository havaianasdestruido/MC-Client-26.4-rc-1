package net.minecraft.data.worldgen;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;

/* loaded from: client (1).jar:net/minecraft/data/worldgen/AncientCityStructurePieces.class */
public class AncientCityStructurePieces {
    public static final ResourceKey<StructureTemplatePool> START = Pools.createKey("ancient_city/city_center");

    public static void bootstrap(final BootstrapContext<StructureTemplatePool> context) {
        Holder<StructureProcessorList> ancientCityStartDegradation = context.lookup(Registries.PROCESSOR_LIST).getOrThrow((ResourceKey<S>) ProcessorLists.ANCIENT_CITY_START_DEGRADATION);
        Holder<StructureTemplatePool> empty = context.lookup(Registries.TEMPLATE_POOL).getOrThrow((ResourceKey<S>) Pools.EMPTY);
        context.register(START, new StructureTemplatePool(empty, ImmutableList.of(Pair.of(StructurePoolElement.single("ancient_city/city_center/city_center_1", ancientCityStartDegradation), 1), Pair.of(StructurePoolElement.single("ancient_city/city_center/city_center_2", ancientCityStartDegradation), 1), Pair.of(StructurePoolElement.single("ancient_city/city_center/city_center_3", ancientCityStartDegradation), 1)), StructureTemplatePool.Projection.RIGID));
        AncientCityStructurePools.bootstrap(context);
    }
}
