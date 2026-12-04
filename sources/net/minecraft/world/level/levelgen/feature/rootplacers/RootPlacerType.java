package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/rootplacers/RootPlacerType.class */
public class RootPlacerType<P extends RootPlacer> {
    public static final RootPlacerType<MangroveRootPlacer> MANGROVE_ROOT_PLACER = register("mangrove_root_placer", MangroveRootPlacer.CODEC);
    private final MapCodec<P> codec;

    private static <P extends RootPlacer> RootPlacerType<P> register(final String name, final MapCodec<P> codec) {
        return (RootPlacerType) Registry.register(BuiltInRegistries.ROOT_PLACER_TYPE, name, new RootPlacerType(codec));
    }

    private RootPlacerType(final MapCodec<P> codec) {
        this.codec = codec;
    }

    public MapCodec<P> codec() {
        return this.codec;
    }
}
