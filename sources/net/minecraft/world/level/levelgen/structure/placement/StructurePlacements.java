package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/placement/StructurePlacements.class */
public interface StructurePlacements {
    static void bootstrap(final WritableRegistry<MapCodec<? extends StructurePlacement>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<ConcentricRingsStructurePlacement>>) registry, "concentric_rings", ConcentricRingsStructurePlacement.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<DimensionOriginStructurePlacement>>) registry, "dimension_origin", DimensionOriginStructurePlacement.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RandomSpreadStructurePlacement>>) registry, "random_spread", RandomSpreadStructurePlacement.CODEC);
    }
}
