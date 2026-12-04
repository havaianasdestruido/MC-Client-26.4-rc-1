package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/RuleTest.class */
public interface RuleTest {
    public static final Codec<RuleTest> CODEC = BuiltInRegistries.RULE_TEST_TYPE.byNameCodec().dispatch("predicate_type", (v0) -> {
        return v0.codec();
    }, c -> {
        return c;
    });

    boolean test(BlockState state, final BlockPos pos, RandomSource random);

    MapCodec<? extends RuleTest> codec();

    default boolean testAgainstWorldState(final LevelReader level, final BlockPos pos, final RandomSource random) {
        return test(level.getBlockState(pos), pos, random);
    }

    static RuleTest allOf(final List<RuleTest> predicates) {
        return new AllOfRuleTest(predicates);
    }

    static RuleTest allOf(final RuleTest... predicates) {
        return allOf(List.of((Object[]) predicates));
    }

    static RuleTest anyOf(final List<RuleTest> predicates) {
        return new AnyOfRuleTest(predicates);
    }

    static RuleTest anyOf(final RuleTest... predicates) {
        return anyOf(List.of((Object[]) predicates));
    }

    static RuleTest not(final RuleTest predicate) {
        return new NotRuleTest(predicate);
    }
}
