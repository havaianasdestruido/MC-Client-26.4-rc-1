package net.minecraft.gametest.framework;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TestBlock;
import net.minecraft.world.level.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.TestBlockMode;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/BlockBasedTestInstance.class */
public class BlockBasedTestInstance extends GameTestInstance {
    public static final MapCodec<BlockBasedTestInstance> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(TestData.CODEC.forGetter((v0) -> {
            return v0.info();
        })).apply(i, BlockBasedTestInstance::new);
    });

    public BlockBasedTestInstance(final TestData<Holder<TestEnvironmentDefinition<?>>> testData) {
        super(testData);
    }

    @Override // net.minecraft.gametest.framework.GameTestInstance
    public void run(final GameTestHelper helper) {
        BlockPos startPos = findStartBlock(helper);
        TestBlockEntity blockEntity = (TestBlockEntity) helper.getBlockEntity(startPos, TestBlockEntity.class);
        blockEntity.trigger();
        helper.onEachTick(() -> {
            List<BlockPos> acceptBlocks = findTestBlocks(helper, TestBlockMode.ACCEPT);
            if (acceptBlocks.isEmpty()) {
                helper.fail(Component.translatable("test_block.error.missing", TestBlockMode.ACCEPT.getDisplayName()));
            }
            boolean acceptTriggered = acceptBlocks.stream().map(pos -> {
                return (TestBlockEntity) helper.getBlockEntity(pos, TestBlockEntity.class);
            }).anyMatch((v0) -> {
                return v0.hasTriggered();
            });
            if (acceptTriggered) {
                helper.succeed();
                return;
            }
            forAllTriggeredTestBlocks(helper, TestBlockMode.FAIL, failEntity -> {
                helper.fail(Component.literal(failEntity.getMessage()));
            });
            forAllTriggeredTestBlocks(helper, TestBlockMode.LOG, (v0) -> {
                v0.trigger();
            });
        });
    }

    private void forAllTriggeredTestBlocks(final GameTestHelper helper, final TestBlockMode mode, final Consumer<TestBlockEntity> action) {
        List<BlockPos> failBlocks = findTestBlocks(helper, mode);
        for (BlockPos failBlock : failBlocks) {
            TestBlockEntity blockEntity = (TestBlockEntity) helper.getBlockEntity(failBlock, TestBlockEntity.class);
            if (blockEntity.hasTriggered()) {
                action.accept(blockEntity);
                blockEntity.reset();
            }
        }
    }

    private BlockPos findStartBlock(final GameTestHelper helper) {
        List<BlockPos> testBlocks = findTestBlocks(helper, TestBlockMode.START);
        if (testBlocks.isEmpty()) {
            helper.fail(Component.translatable("test_block.error.missing", TestBlockMode.START.getDisplayName()));
        }
        if (testBlocks.size() != 1) {
            helper.fail(Component.translatable("test_block.error.too_many", TestBlockMode.START.getDisplayName()));
        }
        return (BlockPos) testBlocks.getFirst();
    }

    private List<BlockPos> findTestBlocks(final GameTestHelper helper, final TestBlockMode mode) {
        List<BlockPos> blocks = new ArrayList<>();
        helper.forEveryBlockInStructure(pos -> {
            BlockState state = helper.getBlockState(pos);
            if (state.is((BlockState) Blocks.TEST_BLOCK) && state.getValue(TestBlock.MODE) == mode) {
                blocks.add(pos.immutable());
            }
        });
        return blocks;
    }

    @Override // net.minecraft.gametest.framework.GameTestInstance
    public MapCodec<BlockBasedTestInstance> codec() {
        return CODEC;
    }

    @Override // net.minecraft.gametest.framework.GameTestInstance
    protected MutableComponent typeDescription() {
        return Component.translatable("test_instance.type.block_based");
    }
}
