package net.minecraft.client.gui.components.debug;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.TypedInstance;
import net.minecraft.nbt.SnbtOperations;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryLookingAt.class */
public abstract class DebugEntryLookingAt implements DebugScreenEntry {
    private static final int RANGE = 20;

    public abstract HitResult getHitResult(final Entity cameraEntity);

    public abstract void extractInfo(final DebugScreenDisplayer displayer, List<String> result, Level level, BlockPos pos);

    public abstract DebugGroup group();

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        Entity cameraEntity = Minecraft.getInstance().getCameraEntity();
        Level clientOrServerLevel = SharedConstants.DEBUG_SHOW_SERVER_DEBUG_VALUES ? serverOrClientLevel : Minecraft.getInstance().level;
        if (cameraEntity == null || clientOrServerLevel == null) {
            return;
        }
        HitResult block = getHitResult(cameraEntity);
        List<String> tags = new ArrayList<>();
        if (block.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = ((BlockHitResult) block).getBlockPos();
            extractInfo(displayer, tags, clientOrServerLevel, pos);
        }
        if (!tags.isEmpty()) {
            displayer.addToGroup(group(), tags);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryLookingAt$DebugEntryLookingAtState.class */
    public static abstract class DebugEntryLookingAtState<OwnerType, StateType extends StateHolder<OwnerType, StateType> & TypedInstance<OwnerType>> extends DebugEntryLookingAt {
        /* JADX WARN: Incorrect return type in method signature: (Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)TStateType; */
        protected abstract StateHolder getInstance(Level level, BlockPos pos);

        protected DebugEntryLookingAtState() {
        }

        @Override // net.minecraft.client.gui.components.debug.DebugEntryLookingAt
        public void extractInfo(final DebugScreenDisplayer displayer, final List<String> result, final Level level, final BlockPos pos) {
            StateHolder<?, ?> debugEntryLookingAtState = getInstance(level, pos);
            displayer.addFactToGroup(group(), "Coordinates", fact -> {
                fact.value(pos.getX()).text(ComponentUtils.DEFAULT_SEPARATOR_TEXT).value(pos.getY()).text(ComponentUtils.DEFAULT_SEPARATOR_TEXT).value(pos.getZ());
            });
            displayer.addFactToGroup(group(), "Type", fact2 -> {
                fact2.value(((TypedInstance) debugEntryLookingAtState).typeHolder().getRegisteredName());
            });
            addStateProperties(displayer, debugEntryLookingAtState);
        }

        private void addStateProperties(final DebugScreenDisplayer displayer, final StateHolder<?, ?> stateHolder) {
            stateHolder.getValues().forEach(entry -> {
                displayer.addFactToGroup(group(), entry.property().getName(), fact -> {
                    if (Boolean.TRUE.equals(entry.value())) {
                        fact.text(Component.literal(SnbtOperations.BUILTIN_TRUE).withColor(CommonColors.GREEN));
                    } else if (Boolean.FALSE.equals(entry.value())) {
                        fact.text(Component.literal(SnbtOperations.BUILTIN_FALSE).withColor(CommonColors.RED));
                    } else {
                        fact.value(entry.valueName());
                    }
                });
            });
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryLookingAt$DebugEntryLookingAtTags.class */
    public static abstract class DebugEntryLookingAtTags<T extends TypedInstance<?>> extends DebugEntryLookingAt {
        protected abstract T getInstance(Level level, BlockPos pos);

        @Override // net.minecraft.client.gui.components.debug.DebugEntryLookingAt
        public void extractInfo(final DebugScreenDisplayer displayer, final List<String> tags, final Level level, final BlockPos pos) {
            T instance = getInstance(level, pos);
            addTagEntries(tags, instance);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryLookingAt$BlockStateInfo.class */
    public static class BlockStateInfo extends DebugEntryLookingAtState<Block, BlockState> {
        @Override // net.minecraft.client.gui.components.debug.DebugEntryLookingAt
        public HitResult getHitResult(final Entity cameraEntity) {
            return cameraEntity.pick(20.0d, 0.0f, false);
        }

        @Override // net.minecraft.client.gui.components.debug.DebugEntryLookingAt.DebugEntryLookingAtState
        public BlockState getInstance(final Level level, final BlockPos pos) {
            return level.getBlockState(pos);
        }

        @Override // net.minecraft.client.gui.components.debug.DebugEntryLookingAt
        public DebugGroup group() {
            return DebugGroups.LOOKING_AT_BLOCK;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryLookingAt$BlockTagInfo.class */
    public static class BlockTagInfo extends DebugEntryLookingAtTags<BlockState> {
        @Override // net.minecraft.client.gui.components.debug.DebugEntryLookingAt
        public HitResult getHitResult(final Entity cameraEntity) {
            return cameraEntity.pick(20.0d, 0.0f, false);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.client.gui.components.debug.DebugEntryLookingAt.DebugEntryLookingAtTags
        public BlockState getInstance(final Level level, final BlockPos pos) {
            return level.getBlockState(pos);
        }

        @Override // net.minecraft.client.gui.components.debug.DebugEntryLookingAt
        public DebugGroup group() {
            return DebugGroups.LOOKING_AT_BLOCK;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryLookingAt$FluidStateInfo.class */
    public static class FluidStateInfo extends DebugEntryLookingAtState<Fluid, FluidState> {
        @Override // net.minecraft.client.gui.components.debug.DebugEntryLookingAt
        public HitResult getHitResult(final Entity cameraEntity) {
            return cameraEntity.pick(20.0d, 0.0f, true);
        }

        @Override // net.minecraft.client.gui.components.debug.DebugEntryLookingAt.DebugEntryLookingAtState
        public FluidState getInstance(final Level level, final BlockPos pos) {
            return level.getFluidState(pos);
        }

        @Override // net.minecraft.client.gui.components.debug.DebugEntryLookingAt
        public DebugGroup group() {
            return DebugGroups.LOOKING_AT_FLUID;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryLookingAt$FluidTagInfo.class */
    public static class FluidTagInfo extends DebugEntryLookingAtTags<FluidState> {
        @Override // net.minecraft.client.gui.components.debug.DebugEntryLookingAt
        public HitResult getHitResult(final Entity cameraEntity) {
            return cameraEntity.pick(20.0d, 0.0f, true);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.client.gui.components.debug.DebugEntryLookingAt.DebugEntryLookingAtTags
        public FluidState getInstance(final Level level, final BlockPos pos) {
            return level.getFluidState(pos);
        }

        @Override // net.minecraft.client.gui.components.debug.DebugEntryLookingAt
        public DebugGroup group() {
            return DebugGroups.LOOKING_AT_FLUID;
        }
    }

    public static void addTagEntries(final List<String> result, final TypedInstance<?> instance) {
        Stream<R> map = instance.tags().map(e -> {
            return "#" + String.valueOf(e.location());
        });
        Objects.requireNonNull(result);
        map.forEach((v1) -> {
            r1.add(v1);
        });
    }
}
