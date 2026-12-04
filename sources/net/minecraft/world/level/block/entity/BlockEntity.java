package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.SectionPos;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/BlockEntity.class */
public abstract class BlockEntity implements DebugValueSource, TypedInstance<BlockEntityType<?>> {
    private static final Codec<BlockEntityType<?>> TYPE_CODEC = BuiltInRegistries.BLOCK_ENTITY_TYPE.byNameCodec();
    private static final Logger LOGGER = LogUtils.getLogger();
    private final BlockEntityType<?> type;
    protected Level level;
    protected final BlockPos worldPosition;
    protected boolean remove;
    private BlockState blockState;
    private DataComponentMap components = DataComponentMap.EMPTY;

    public BlockEntity(final BlockEntityType<?> type, final BlockPos worldPosition, final BlockState blockState) {
        this.type = type;
        this.worldPosition = worldPosition.immutable();
        validateBlockState(blockState);
        this.blockState = blockState;
    }

    private void validateBlockState(final BlockState blockState) {
        if (!isValidBlockState(blockState)) {
            throw new IllegalStateException("Invalid block entity " + getNameForReporting() + " state at " + String.valueOf(this.worldPosition) + ", got " + String.valueOf(blockState));
        }
    }

    public boolean isValidBlockState(final BlockState blockState) {
        return this.type.isValid(blockState);
    }

    public static BlockPos getPosFromTag(final ChunkPos base, final CompoundTag entityTag) {
        int x = entityTag.getIntOr("x", 0);
        int y = entityTag.getIntOr("y", 0);
        int z = entityTag.getIntOr("z", 0);
        int sectionX = SectionPos.blockToSectionCoord(x);
        int sectionZ = SectionPos.blockToSectionCoord(z);
        if (sectionX != base.x() || sectionZ != base.z()) {
            LOGGER.warn("Block entity {} found in a wrong chunk, expected position from chunk {}", entityTag, base);
            x = base.getBlockX(SectionPos.sectionRelative(x));
            z = base.getBlockZ(SectionPos.sectionRelative(z));
        }
        return new BlockPos(x, y, z);
    }

    public Level getLevel() {
        return this.level;
    }

    public void setLevel(final Level level) {
        this.level = level;
    }

    public boolean hasLevel() {
        return this.level != null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void loadAdditional(final ValueInput input) {
    }

    public final void loadWithComponents(final ValueInput input) {
        loadAdditional(input);
        this.components = (DataComponentMap) input.read(ItemInstance.FIELD_COMPONENTS, DataComponentMap.CODEC).orElse(DataComponentMap.EMPTY);
    }

    public final void loadCustomOnly(final ValueInput input) {
        loadAdditional(input);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void saveAdditional(final ValueOutput output) {
    }

    public final CompoundTag saveWithFullMetadata(final HolderGetter.Provider registries) {
        ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER);
        try {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, registries);
            saveWithFullMetadata(output);
            CompoundTag buildResult = output.buildResult();
            reporter.close();
            return buildResult;
        } catch (Throwable th) {
            try {
                reporter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public void saveWithFullMetadata(final ValueOutput output) {
        saveWithoutMetadata(output);
        saveMetadata(output);
    }

    public void saveWithId(final ValueOutput output) {
        saveWithoutMetadata(output);
        saveId(output);
    }

    public final CompoundTag saveWithoutMetadata(final HolderGetter.Provider registries) {
        ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER);
        try {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, registries);
            saveWithoutMetadata(output);
            CompoundTag buildResult = output.buildResult();
            reporter.close();
            return buildResult;
        } catch (Throwable th) {
            try {
                reporter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public void saveWithoutMetadata(final ValueOutput output) {
        saveAdditional(output);
        output.store(ItemInstance.FIELD_COMPONENTS, DataComponentMap.CODEC, this.components);
    }

    public final CompoundTag saveCustomOnly(final HolderGetter.Provider registries) {
        ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER);
        try {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, registries);
            saveCustomOnly(output);
            CompoundTag buildResult = output.buildResult();
            reporter.close();
            return buildResult;
        } catch (Throwable th) {
            try {
                reporter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public void saveCustomOnly(final ValueOutput output) {
        saveAdditional(output);
    }

    private void saveId(final ValueOutput output) {
        addEntityType(output, getType());
    }

    public static void addEntityType(final ValueOutput output, final BlockEntityType<?> type) {
        output.store("id", TYPE_CODEC, type);
    }

    private void saveMetadata(final ValueOutput output) {
        saveId(output);
        output.putInt("x", this.worldPosition.getX());
        output.putInt("y", this.worldPosition.getY());
        output.putInt("z", this.worldPosition.getZ());
    }

    public static BlockEntity loadStatic(final BlockPos pos, final BlockState state, final CompoundTag tag, final HolderGetter.Provider registries) {
        BlockEntityType<?> type = (BlockEntityType) tag.read("id", TYPE_CODEC).orElse(null);
        if (type == null) {
            LOGGER.error("Skipping block entity with invalid type: {}", tag.get("id"));
            return null;
        }
        try {
            BlockEntity entity = type.create(pos, state);
            try {
                ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(entity.problemPath(), LOGGER);
                entity.loadWithComponents(TagValueInput.create(reporter, registries, tag));
                reporter.close();
                return entity;
            } catch (Throwable t) {
                LOGGER.error("Failed to load data for block entity {} for block {} at position {}", new Object[]{type, state, pos, t});
                return null;
            }
        } catch (Throwable t2) {
            LOGGER.error("Failed to create block entity {} for block {} at position {} ", new Object[]{type, state, pos, t2});
            return null;
        }
    }

    public void setChanged() {
        if (this.level != null) {
            setChanged(this.level, this.worldPosition, this.blockState);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void setChanged(final Level level, final BlockPos worldPosition, final BlockState blockState) {
        level.blockEntityChanged(worldPosition);
        if (!blockState.isAir()) {
            level.updateNeighbourForOutputSignal(worldPosition, blockState.getBlock());
        }
    }

    public BlockPos getBlockPos() {
        return this.worldPosition;
    }

    public BlockState getBlockState() {
        return this.blockState;
    }

    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return null;
    }

    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return new CompoundTag();
    }

    public boolean isRemoved() {
        return this.remove;
    }

    public void setRemoved() {
        this.remove = true;
    }

    public void clearRemoved() {
        this.remove = false;
    }

    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        if (this instanceof Container) {
            Container container = (Container) this;
            if (this.level != null) {
                Containers.dropContents(this.level, pos, container);
            }
        }
    }

    public boolean triggerEvent(final int b0, final int b1) {
        return false;
    }

    public void fillCrashReportCategory(final CrashReportCategory category) {
        category.setDetail(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, this::getNameForReporting);
        BlockState blockState = getBlockState();
        Objects.requireNonNull(blockState);
        category.setDetail("Cached block", this::toString);
        if (this.level == null) {
            category.setDetail("Block location", () -> {
                return String.valueOf(this.worldPosition) + " (world missing)";
            });
            return;
        }
        BlockState blockState2 = this.level.getBlockState(this.worldPosition);
        Objects.requireNonNull(blockState2);
        category.setDetail("Actual block", this::toString);
        CrashReportUtil.populateBlockLocationDetails(category, this.level, this.worldPosition);
    }

    public String getNameForReporting() {
        return typeHolder().getRegisteredName() + " // " + getClass().getCanonicalName();
    }

    public BlockEntityType<?> getType() {
        return this.type;
    }

    @Override // net.minecraft.core.TypedInstance
    public Holder<BlockEntityType<?>> typeHolder() {
        return this.type.builtInRegistryHolder();
    }

    @Deprecated
    public void setBlockState(final BlockState blockState) {
        validateBlockState(blockState);
        this.blockState = blockState;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void applyImplicitComponents(final DataComponentGetter components) {
    }

    public final void applyComponentsFromItemStack(final ItemStack stack) {
        applyComponents(stack.getPrototype(), stack.getComponentsPatch());
    }

    public final void applyComponents(final DataComponentMap prototype, final DataComponentPatch patch) {
        final Set<DataComponentType<?>> implicitComponents = new HashSet<>();
        implicitComponents.add(DataComponents.BLOCK_ENTITY_DATA);
        implicitComponents.add(DataComponents.BLOCK_STATE);
        final DataComponentMap fullView = PatchedDataComponentMap.fromPatch(prototype, patch);
        applyImplicitComponents(new DataComponentGetter(this) { // from class: net.minecraft.world.level.block.entity.BlockEntity.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.core.component.DataComponentGetter
            public <T> T get(final DataComponentType<? extends T> type) {
                implicitComponents.add(type);
                return (T) fullView.get(type);
            }

            @Override // net.minecraft.core.component.DataComponentGetter
            public <T> T getOrDefault(final DataComponentType<? extends T> type, final T defaultValue) {
                implicitComponents.add(type);
                return (T) fullView.getOrDefault(type, defaultValue);
            }
        });
        Objects.requireNonNull(implicitComponents);
        DataComponentPatch newPatch = patch.forget((v1) -> {
            return r1.contains(v1);
        });
        this.components = newPatch.split().added();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void collectImplicitComponents(final DataComponentMap.Builder components) {
    }

    @Deprecated
    public void removeComponentsFromTag(final ValueOutput output) {
    }

    public final DataComponentMap collectComponents() {
        DataComponentMap.Builder result = DataComponentMap.builder();
        result.addAll(this.components);
        collectImplicitComponents(result);
        return result.build();
    }

    public DataComponentMap components() {
        return this.components;
    }

    public void setComponents(final DataComponentMap components) {
        this.components = components;
    }

    public static Component parseCustomNameSafe(final ValueInput input, final String name) {
        return (Component) input.read(name, ComponentSerialization.CODEC).orElse(null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/BlockEntity$BlockEntityPathElement.class */
    public static final class BlockEntityPathElement extends Record implements ProblemReporter.PathElement {
        private final BlockEntity blockEntity;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.BlockEntity.BlockEntityPathElement.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.BlockEntity.BlockEntityPathElement.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.BlockEntity.BlockEntityPathElement.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.BlockEntity.BlockEntityPathElement.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.BlockEntity.BlockEntityPathElement.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.BlockEntity.BlockEntityPathElement.equals(java.lang.Object):boolean");
        }

        private BlockEntityPathElement(BlockEntity blockEntity) {
            this.blockEntity = blockEntity;
        }

        public BlockEntity blockEntity() {
            return this.blockEntity;
        }

        @Override // net.minecraft.util.ProblemReporter.PathElement
        public String get() {
            return this.blockEntity.getNameForReporting() + "@" + String.valueOf(this.blockEntity.getBlockPos());
        }
    }

    public ProblemReporter.PathElement problemPath() {
        return new BlockEntityPathElement(this);
    }

    @Override // net.minecraft.util.debug.DebugValueSource
    public void registerDebugValues(final ServerLevel level, final DebugValueSource.Registration registration) {
    }
}
