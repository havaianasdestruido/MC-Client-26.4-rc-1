package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/StructureProcessorTypes.class */
public class StructureProcessorTypes {
    public static void bootstrap(final WritableRegistry<MapCodec<? extends StructureProcessor>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<BlackstoneReplaceProcessor>>) registry, "blackstone_replace", BlackstoneReplaceProcessor.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BlockAgeProcessor>>) registry, "block_age", BlockAgeProcessor.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BlockIgnoreProcessor>>) registry, "block_ignore", BlockIgnoreProcessor.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BlockRotProcessor>>) registry, "block_rot", BlockRotProcessor.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CappedProcessor>>) registry, "capped", CappedProcessor.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<GravityProcessor>>) registry, "gravity", GravityProcessor.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<JigsawReplacementProcessor>>) registry, "jigsaw_replacement", JigsawReplacementProcessor.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<LavaSubmergedBlockProcessor>>) registry, "lava_submerged_block", LavaSubmergedBlockProcessor.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<NopProcessor>>) registry, "nop", NopProcessor.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ProtectedBlockProcessor>>) registry, "protected_blocks", ProtectedBlockProcessor.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RuleProcessor>>) registry, "rule", RuleProcessor.MAP_CODEC);
    }
}
