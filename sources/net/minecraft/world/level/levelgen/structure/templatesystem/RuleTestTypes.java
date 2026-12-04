package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/RuleTestTypes.class */
public class RuleTestTypes {
    public static void bootstrap(final WritableRegistry<MapCodec<? extends RuleTest>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<AllOfRuleTest>>) registry, "all_of", AllOfRuleTest.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<AlwaysTrueTest>>) registry, "always_true", AlwaysTrueTest.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<AnyOfRuleTest>>) registry, "any_of", AnyOfRuleTest.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BlockMatchTest>>) registry, "block_match", BlockMatchTest.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BlockStateMatchTest>>) registry, "blockstate_match", BlockStateMatchTest.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<HeightMatchTest>>) registry, "height_match", HeightMatchTest.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<NotRuleTest>>) registry, "not", NotRuleTest.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RandomBlockMatchTest>>) registry, "random_block_match", RandomBlockMatchTest.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RandomBlockStateMatchTest>>) registry, "random_blockstate_match", RandomBlockStateMatchTest.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<TagMatchTest>>) registry, "tag_match", TagMatchTest.CODEC);
    }
}
