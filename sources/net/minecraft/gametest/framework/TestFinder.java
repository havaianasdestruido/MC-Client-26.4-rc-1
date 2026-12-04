package net.minecraft.gametest.framework;

import com.mojang.brigadier.context.CommandContext;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/TestFinder.class */
public class TestFinder implements TestInstanceFinder, TestPosFinder {
    private static final TestInstanceFinder NO_FUNCTIONS = Stream::empty;
    private static final TestPosFinder NO_STRUCTURES = Stream::empty;
    private final TestInstanceFinder testInstanceFinder;
    private final TestPosFinder testPosFinder;
    private final CommandSourceStack source;

    @Override // net.minecraft.gametest.framework.TestPosFinder
    public Stream<GlobalPos> findTestPos() {
        return this.testPosFinder.findTestPos();
    }

    /* loaded from: client (1).jar:net/minecraft/gametest/framework/TestFinder$Builder.class */
    public static class Builder {
        private final UnaryOperator<Supplier<Stream<Holder.Reference<GameTestInstance>>>> testFinderWrapper;
        private final UnaryOperator<Supplier<Stream<GlobalPos>>> structureBlockPosFinderWrapper;

        public Builder() {
            this.testFinderWrapper = f -> {
                return f;
            };
            this.structureBlockPosFinderWrapper = f2 -> {
                return f2;
            };
        }

        private Builder(final UnaryOperator<Supplier<Stream<Holder.Reference<GameTestInstance>>>> testFinderWrapper, final UnaryOperator<Supplier<Stream<GlobalPos>>> structureBlockPosFinderWrapper) {
            this.testFinderWrapper = testFinderWrapper;
            this.structureBlockPosFinderWrapper = structureBlockPosFinderWrapper;
        }

        public Builder createMultipleCopies(final int amount) {
            return new Builder(createCopies(amount), createCopies(amount));
        }

        private static <Q> UnaryOperator<Supplier<Stream<Q>>> createCopies(final int amount) {
            return source -> {
                List list = ((Stream) source.get()).toList();
                ArrayList arrayList = new ArrayList(amount * list.size());
                for (int i = 0; i < amount; i++) {
                    arrayList.addAll(list);
                }
                Objects.requireNonNull(arrayList);
                return this::stream;
            };
        }

        private TestFinder build(final CommandSourceStack source, final TestInstanceFinder testInstanceFinder, final TestPosFinder testPosFinder) {
            List<Holder.Reference<GameTestInstance>> selectedTests = testInstanceFinder.findTests().toList();
            UnaryOperator<Supplier<Stream<Holder.Reference<GameTestInstance>>>> unaryOperator = this.testFinderWrapper;
            Objects.requireNonNull(selectedTests);
            Supplier supplier = (Supplier) unaryOperator.apply(this::stream);
            Objects.requireNonNull(supplier);
            return new TestFinder(source, this::get, () -> {
                UnaryOperator<Supplier<Stream<GlobalPos>>> unaryOperator2 = this.structureBlockPosFinderWrapper;
                Objects.requireNonNull(testPosFinder);
                return (Stream) ((Supplier) unaryOperator2.apply(this::findTestPos)).get();
            });
        }

        public TestFinder radius(final CommandContext<CommandSourceStack> sourceStack, final int radius) {
            CommandSourceStack source = (CommandSourceStack) sourceStack.getSource();
            BlockPos pos = BlockPos.containing(source.getPosition());
            return build(source, TestFinder.NO_FUNCTIONS, () -> {
                return StructureUtils.findTestBlocks(pos, radius, source.getLevel()).map(p -> {
                    return new GlobalPos(source.getLevel().dimension(), p);
                });
            });
        }

        public TestFinder nearest(final CommandContext<CommandSourceStack> sourceStack) {
            CommandSourceStack source = (CommandSourceStack) sourceStack.getSource();
            BlockPos pos = BlockPos.containing(source.getPosition());
            return build(source, TestFinder.NO_FUNCTIONS, () -> {
                return StructureUtils.findNearestTest(pos, 15, source.getLevel()).map(p -> {
                    return new GlobalPos(source.getLevel().dimension(), p);
                }).stream();
            });
        }

        public TestFinder allNearby(final CommandContext<CommandSourceStack> sourceStack) {
            CommandSourceStack source = (CommandSourceStack) sourceStack.getSource();
            BlockPos pos = BlockPos.containing(source.getPosition());
            return build(source, TestFinder.NO_FUNCTIONS, () -> {
                return StructureUtils.findTestBlocks(pos, 250, source.getLevel()).map(p -> {
                    return new GlobalPos(source.getLevel().dimension(), p);
                });
            });
        }

        public TestFinder lookedAt(final CommandContext<CommandSourceStack> sourceStack) {
            CommandSourceStack source = (CommandSourceStack) sourceStack.getSource();
            return build(source, TestFinder.NO_FUNCTIONS, () -> {
                return StructureUtils.lookedAtTestPos(BlockPos.containing(source.getPosition()), source.getPlayer().getCamera(), source.getLevel()).map(p -> {
                    return new GlobalPos(source.getLevel().dimension(), p);
                });
            });
        }

        public TestFinder failedTests(final CommandContext<CommandSourceStack> sourceStack, final boolean onlyRequiredTests) {
            return build((CommandSourceStack) sourceStack.getSource(), () -> {
                return FailedTestTracker.getLastFailedTests().filter(test -> {
                    return !onlyRequiredTests || ((GameTestInstance) test.value()).required();
                });
            }, TestFinder.NO_STRUCTURES);
        }

        public TestFinder byResourceSelection(final CommandContext<CommandSourceStack> sourceStack, final Collection<Holder.Reference<GameTestInstance>> holders) {
            Objects.requireNonNull(holders);
            return build((CommandSourceStack) sourceStack.getSource(), this::stream, TestFinder.NO_STRUCTURES);
        }

        public TestFinder failedTests(final CommandContext<CommandSourceStack> sourceStack) {
            return failedTests(sourceStack, false);
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    private TestFinder(final CommandSourceStack source, final TestInstanceFinder testInstanceFinder, final TestPosFinder testPosFinder) {
        this.source = source;
        this.testInstanceFinder = testInstanceFinder;
        this.testPosFinder = testPosFinder;
    }

    public CommandSourceStack source() {
        return this.source;
    }

    @Override // net.minecraft.gametest.framework.TestInstanceFinder
    public Stream<Holder.Reference<GameTestInstance>> findTests() {
        return this.testInstanceFinder.findTests();
    }
}
