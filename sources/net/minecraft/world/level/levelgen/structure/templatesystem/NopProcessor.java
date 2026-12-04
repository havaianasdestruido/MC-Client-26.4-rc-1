package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.MapCodec;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/NopProcessor.class */
public class NopProcessor implements StructureProcessor {
    public static final MapCodec<NopProcessor> MAP_CODEC = MapCodec.unit(() -> {
        return INSTANCE;
    });
    public static final NopProcessor INSTANCE = new NopProcessor();

    private NopProcessor() {
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
    public MapCodec<NopProcessor> codec() {
        return MAP_CODEC;
    }
}
