package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FailedTestTracker;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.GameTestRunner;
import net.minecraft.gametest.framework.GameTestTicker;
import net.minecraft.gametest.framework.RetryOptions;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.gametest.framework.TestCommand;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BeaconBeamOwner;
import net.minecraft.world.level.block.entity.BoundingBoxRenderable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.loader.TemplatePathFactory;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/TestInstanceBlockEntity.class */
public class TestInstanceBlockEntity extends BlockEntity implements BoundingBoxRenderable, BeaconBeamOwner {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component INVALID_TEST_NAME = Component.translatable("test_instance_block.invalid_test");
    private static final List<BeaconBeamOwner.Section> BEAM_CLEARED = List.of();
    private static final List<BeaconBeamOwner.Section> BEAM_RUNNING = List.of(new BeaconBeamOwner.Section(ARGB.color(128, 128, 128)));
    private static final List<BeaconBeamOwner.Section> BEAM_SUCCESS = List.of(new BeaconBeamOwner.Section(ARGB.color(0, 255, 0)));
    private static final List<BeaconBeamOwner.Section> BEAM_REQUIRED_FAILED = List.of(new BeaconBeamOwner.Section(ARGB.color(255, 0, 0)));
    private static final List<BeaconBeamOwner.Section> BEAM_OPTIONAL_FAILED = List.of(new BeaconBeamOwner.Section(ARGB.color(255, 128, 0)));
    private static final Vec3i STRUCTURE_OFFSET = new Vec3i(0, 1, 1);
    private Data data;
    private final List<ErrorMarker> errorMarkers;

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/TestInstanceBlockEntity$Status.class */
    public enum Status implements StringRepresentable {
        CLEARED("cleared", 0),
        RUNNING("running", 1),
        FINISHED("finished", 2);
        
        public static final Codec<Status> CODEC = StringRepresentable.fromEnum(Status::values);
        public static final StreamCodec<ByteBuf, Status> STREAM_CODEC = ByteBufCodecs.enumCodec(Status.class, s -> {
            return s.index;
        });
        private final String id;
        private final int index;

        Status(final String id, final int index) {
            this.id = id;
            this.index = index;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.id;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/TestInstanceBlockEntity$Data.class */
    public static final class Data extends Record {
        private final Optional<ResourceKey<GameTestInstance>> test;
        private final Vec3i size;
        private final Rotation rotation;
        private final boolean ignoreEntities;
        private final Status status;
        private final Optional<Component> errorMessage;
        public static final Codec<Data> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(ResourceKey.codec(Registries.TEST_INSTANCE).optionalFieldOf("test").forGetter((v0) -> {
                return v0.test();
            }), Vec3i.CODEC.fieldOf(StructureTemplate.SIZE_TAG).forGetter((v0) -> {
                return v0.size();
            }), Rotation.CODEC.fieldOf("rotation").forGetter((v0) -> {
                return v0.rotation();
            }), Codec.BOOL.fieldOf("ignore_entities").forGetter((v0) -> {
                return v0.ignoreEntities();
            }), Status.CODEC.fieldOf("status").forGetter((v0) -> {
                return v0.status();
            }), ComponentSerialization.CODEC.optionalFieldOf("error_message").forGetter((v0) -> {
                return v0.errorMessage();
            })).apply(i, (v1, v2, v3, v4, v5, v6) -> {
                return new Data(v1, v2, v3, v4, v5, v6);
            });
        });
        public static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.optional(ResourceKey.streamCodec(Registries.TEST_INSTANCE)), (v0) -> {
            return v0.test();
        }, Vec3i.STREAM_CODEC, (v0) -> {
            return v0.size();
        }, Rotation.STREAM_CODEC, (v0) -> {
            return v0.rotation();
        }, ByteBufCodecs.BOOL, (v0) -> {
            return v0.ignoreEntities();
        }, Status.STREAM_CODEC, (v0) -> {
            return v0.status();
        }, ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC), (v0) -> {
            return v0.errorMessage();
        }, (v1, v2, v3, v4, v5, v6) -> {
            return new Data(v1, v2, v3, v4, v5, v6);
        });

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.TestInstanceBlockEntity.Data.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.TestInstanceBlockEntity.Data.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.TestInstanceBlockEntity.Data.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.TestInstanceBlockEntity.Data.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.TestInstanceBlockEntity.Data.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.TestInstanceBlockEntity.Data.equals(java.lang.Object):boolean");
        }

        public Data(Optional<ResourceKey<GameTestInstance>> test, Vec3i size, Rotation rotation, boolean ignoreEntities, Status status, Optional<Component> errorMessage) {
            this.test = test;
            this.size = size;
            this.rotation = rotation;
            this.ignoreEntities = ignoreEntities;
            this.status = status;
            this.errorMessage = errorMessage;
        }

        public Optional<ResourceKey<GameTestInstance>> test() {
            return this.test;
        }

        public Vec3i size() {
            return this.size;
        }

        public Rotation rotation() {
            return this.rotation;
        }

        public boolean ignoreEntities() {
            return this.ignoreEntities;
        }

        public Status status() {
            return this.status;
        }

        public Optional<Component> errorMessage() {
            return this.errorMessage;
        }

        public Data withSize(final Vec3i size) {
            return new Data(this.test, size, this.rotation, this.ignoreEntities, this.status, this.errorMessage);
        }

        public Data withStatus(final Status status) {
            return new Data(this.test, this.size, this.rotation, this.ignoreEntities, status, Optional.empty());
        }

        public Data withError(final Component error) {
            return new Data(this.test, this.size, this.rotation, this.ignoreEntities, Status.FINISHED, Optional.of(error));
        }
    }

    public TestInstanceBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.TEST_INSTANCE_BLOCK, worldPosition, blockState);
        this.errorMarkers = new ArrayList();
        this.data = new Data(Optional.empty(), Vec3i.ZERO, Rotation.NONE, false, Status.CLEARED, Optional.empty());
    }

    public void set(final Data data) {
        this.data = data;
        setChanged();
    }

    public static Optional<Vec3i> getStructureSize(final ServerLevel level, final ResourceKey<GameTestInstance> testKey) {
        return getStructureTemplate(level, testKey).map((v0) -> {
            return v0.getSize();
        });
    }

    public BoundingBox getStructureBoundingBox() {
        BlockPos corner1 = getStructurePos();
        BlockPos corner2 = corner1.offset(getTransformedSize()).offset(-1, -1, -1);
        return BoundingBox.fromCorners(corner1, corner2);
    }

    public BoundingBox getTestBoundingBox() {
        return getStructureBoundingBox().inflatedBy(getPadding());
    }

    public AABB getStructureBounds() {
        return AABB.of(getStructureBoundingBox());
    }

    public AABB getTestBounds() {
        return getStructureBounds().inflate(getPadding());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Optional<StructureTemplate> getStructureTemplate(final ServerLevel level, final ResourceKey<GameTestInstance> testKey) {
        return level.registryAccess().get(testKey).map(test -> {
            return ((GameTestInstance) test.value()).structure();
        }).flatMap(template -> {
            return level.getStructureTemplateManager().get(template);
        });
    }

    public Optional<ResourceKey<GameTestInstance>> test() {
        return this.data.test();
    }

    public Component getTestName() {
        return (Component) test().map(key -> {
            return Component.literal(key.identifier().toString());
        }).orElse(INVALID_TEST_NAME);
    }

    private Optional<Holder.Reference<GameTestInstance>> getTestHolder() {
        Optional<ResourceKey<GameTestInstance>> test = test();
        RegistryAccess registryAccess = this.level.registryAccess();
        Objects.requireNonNull(registryAccess);
        return test.flatMap(this::get);
    }

    public boolean ignoreEntities() {
        return this.data.ignoreEntities();
    }

    public Vec3i getSize() {
        return this.data.size();
    }

    public Rotation getRotation() {
        return ((Rotation) getTestHolder().map((v0) -> {
            return v0.value();
        }).map((v0) -> {
            return v0.rotation();
        }).orElse(Rotation.NONE)).getRotated(this.data.rotation());
    }

    public Optional<Component> errorMessage() {
        return this.data.errorMessage();
    }

    public void setErrorMessage(final Component errorMessage) {
        set(this.data.withError(errorMessage));
    }

    public void setSuccess() {
        set(this.data.withStatus(Status.FINISHED));
    }

    public void setRunning() {
        set(this.data.withStatus(Status.RUNNING));
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void setChanged() {
        super.setChanged();
        if (this.level instanceof ServerLevel) {
            this.level.sendBlockUpdated(getBlockPos(), Blocks.AIR.defaultBlockState(), getBlockState(), 3);
        }
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        input.read("data", Data.CODEC).ifPresent(this::set);
        this.errorMarkers.clear();
        this.errorMarkers.addAll((Collection) input.read("errors", ErrorMarker.LIST_CODEC).orElse(List.of()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        output.store("data", Data.CODEC, this.data);
        if (!this.errorMarkers.isEmpty()) {
            output.store("errors", ErrorMarker.LIST_CODEC, this.errorMarkers);
        }
    }

    @Override // net.minecraft.world.level.block.entity.BoundingBoxRenderable
    public BoundingBoxRenderable.Mode renderMode() {
        return BoundingBoxRenderable.Mode.BOX;
    }

    public BlockPos getStructurePos() {
        int padding = getPadding();
        return getStructurePos(getBlockPos().offset(padding, padding, padding));
    }

    public static BlockPos getStructurePos(final BlockPos blockPos) {
        return blockPos.offset(STRUCTURE_OFFSET);
    }

    @Override // net.minecraft.world.level.block.entity.BoundingBoxRenderable
    public BoundingBoxRenderable.RenderableBox getRenderableBox() {
        int padding = getPadding();
        BlockPos offsetPos = new BlockPos(STRUCTURE_OFFSET.getX() + padding, STRUCTURE_OFFSET.getY() + padding, STRUCTURE_OFFSET.getZ() + padding);
        return new BoundingBoxRenderable.RenderableBox(offsetPos, getTransformedSize());
    }

    @Override // net.minecraft.world.level.block.entity.BeaconBeamOwner
    public List<BeaconBeamOwner.Section> getBeamSections() {
        switch (this.data.status().ordinal()) {
            case 0:
                return BEAM_CLEARED;
            case 1:
                return BEAM_RUNNING;
            case 2:
                if (errorMessage().isEmpty()) {
                    return BEAM_SUCCESS;
                }
                if (((Boolean) getTestHolder().map((v0) -> {
                    return v0.value();
                }).map((v0) -> {
                    return v0.required();
                }).orElse(true)).booleanValue()) {
                    return BEAM_REQUIRED_FAILED;
                }
                return BEAM_OPTIONAL_FAILED;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    private Vec3i getTransformedSize() {
        Vec3i size = getSize();
        Rotation rotation = getRotation();
        boolean axesSwitched = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        int xSize = axesSwitched ? size.getZ() : size.getX();
        int zSize = axesSwitched ? size.getX() : size.getZ();
        return new Vec3i(xSize, size.getY(), zSize);
    }

    public void resetTest(final Consumer<Component> feedbackOutput) {
        removeBarriers();
        clearErrorMarkers();
        boolean placed = placeStructure();
        if (placed) {
            feedbackOutput.accept(Component.translatable("test_instance_block.reset_success", getTestName()).withStyle(ChatFormatting.GREEN));
        }
        set(this.data.withStatus(Status.CLEARED));
    }

    public Optional<Identifier> saveTest(final Consumer<Component> feedbackOutput) {
        Optional map;
        Optional<Holder.Reference<GameTestInstance>> test = getTestHolder();
        if (test.isPresent()) {
            map = Optional.of(test.get().value().structure());
        } else {
            map = test().map((v0) -> {
                return v0.identifier();
            });
        }
        if (map.isEmpty()) {
            BlockPos pos = getBlockPos();
            feedbackOutput.accept(Component.translatable("test_instance_block.error.unable_to_save", Integer.valueOf(pos.getX()), Integer.valueOf(pos.getY()), Integer.valueOf(pos.getZ())).withStyle(ChatFormatting.RED));
            return map;
        }
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            StructureBlockEntity.saveStructure(serverLevel, (Identifier) map.get(), getStructurePos(), getSize(), ignoreEntities(), LocalTime.ROOT_LOCALE, true, List.of(Blocks.AIR));
        }
        return map;
    }

    public boolean exportTest(final Consumer<Component> feedbackOutput) {
        Optional<Identifier> saved = saveTest(feedbackOutput);
        if (saved.isEmpty()) {
            return false;
        }
        Level level = this.level;
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        return export(serverLevel, saved.get(), feedbackOutput);
    }

    public static boolean export(final ServerLevel level, final Identifier structureId, final Consumer<Component> feedbackOutput) {
        StructureTemplateManager structureManager = level.getStructureTemplateManager();
        TemplatePathFactory testTemplatePathFactory = structureManager.testTemplates();
        if (testTemplatePathFactory == null) {
            feedbackOutput.accept(Component.literal("Test structure exporting is disabled").withStyle(ChatFormatting.RED));
            return true;
        }
        Optional<StructureTemplate> structureTemplate = structureManager.get(structureId);
        if (structureTemplate.isEmpty()) {
            feedbackOutput.accept(Component.literal("Could not find structure " + String.valueOf(structureId)).withStyle(ChatFormatting.RED));
            return true;
        }
        Path outputFile = testTemplatePathFactory.createAndValidatePathToStructure(structureId, StructureTemplateManager.RESOURCE_TEXT_STRUCTURE_LISTER);
        try {
            StructureTemplateManager.save(outputFile, structureTemplate.get(), true);
            feedbackOutput.accept(Component.literal("Exported " + String.valueOf(structureId) + " to " + String.valueOf(outputFile.toAbsolutePath())));
            return false;
        } catch (Exception e) {
            LOGGER.error("Failed to save structure file {} to {}", new Object[]{structureId, outputFile, e});
            feedbackOutput.accept(Component.literal("Failed to save structure file " + String.valueOf(structureId) + " to " + String.valueOf(outputFile)).withStyle(ChatFormatting.RED));
            return true;
        }
    }

    public void runTest(final Consumer<Component> feedbackOutput) {
        Level level = this.level;
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        Optional<Holder.Reference<GameTestInstance>> test = getTestHolder();
        BlockPos pos = getBlockPos();
        if (test.isEmpty()) {
            feedbackOutput.accept(Component.translatable("test_instance_block.error.no_test", Integer.valueOf(pos.getX()), Integer.valueOf(pos.getY()), Integer.valueOf(pos.getZ())).withStyle(ChatFormatting.RED));
        } else if (!placeStructure()) {
            feedbackOutput.accept(Component.translatable("test_instance_block.error.no_test_structure", Integer.valueOf(pos.getX()), Integer.valueOf(pos.getY()), Integer.valueOf(pos.getZ())).withStyle(ChatFormatting.RED));
        } else {
            clearErrorMarkers();
            GameTestTicker.SINGLETON.clear();
            FailedTestTracker.forgetFailedTests();
            feedbackOutput.accept(Component.translatable("test_instance_block.starting", test.get().getRegisteredName()));
            GameTestInfo gameTestInfo = new GameTestInfo(test.get(), this.data.rotation(), serverLevel, RetryOptions.noRetries());
            gameTestInfo.setTestBlockPos(pos);
            GameTestRunner runner = GameTestRunner.Builder.fromInfo(List.of(gameTestInfo), serverLevel.getServer()).build();
            TestCommand.trackAndStartRunner(serverLevel.getServer().createCommandSourceStack(serverLevel), runner);
        }
    }

    public boolean placeStructure() {
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            Optional<U> flatMap = this.data.test().flatMap(test -> {
                return getStructureTemplate(serverLevel, test);
            });
            if (flatMap.isPresent()) {
                placeStructure(serverLevel, (StructureTemplate) flatMap.get());
                return true;
            }
            return false;
        }
        return false;
    }

    private void placeStructure(final ServerLevel level, final StructureTemplate template) {
        StructurePlaceSettings placeSettings = new StructurePlaceSettings().setRotation(getRotation()).setIgnoreEntities(this.data.ignoreEntities()).setKnownShape(true);
        BlockPos pos = getStartCorner();
        forceLoadChunks();
        getPadding();
        StructureUtils.clearSpaceForStructure(getTestBoundingBox(), level);
        removeEntities();
        template.placeInWorld(level, pos, pos, placeSettings, level.getRandom(), 818);
    }

    private int getPadding() {
        return ((Integer) getTestHolder().map(r -> {
            return Integer.valueOf(((GameTestInstance) r.value()).padding());
        }).orElse(0)).intValue();
    }

    private void removeEntities() {
        this.level.getEntities(null, getTestBounds()).stream().filter(entity -> {
            return !(entity instanceof Player);
        }).forEach((v0) -> {
            v0.discard();
        });
    }

    private void forceLoadChunks() {
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            getStructureBoundingBox().intersectingChunks().forEach(pos -> {
                serverLevel.setChunkForced(pos.x(), pos.z(), true);
            });
        }
    }

    public BlockPos getStartCorner() {
        Vec3i structureSize = getSize();
        Rotation rotation = getRotation();
        BlockPos northWestCorner = getStructurePos();
        switch (rotation) {
            case NONE:
                return northWestCorner;
            case CLOCKWISE_90:
                return northWestCorner.offset(structureSize.getZ() - 1, 0, 0);
            case CLOCKWISE_180:
                return northWestCorner.offset(structureSize.getX() - 1, 0, structureSize.getZ() - 1);
            case COUNTERCLOCKWISE_90:
                return northWestCorner.offset(0, 0, structureSize.getX() - 1);
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public void encaseStructure() {
        processStructureBoundary(blockPos -> {
            if (!this.level.getBlockState(blockPos).is((BlockState) Blocks.TEST_INSTANCE_BLOCK)) {
                this.level.setBlockAndUpdate(blockPos, Blocks.BARRIER.defaultBlockState());
            }
        });
    }

    public void removeBarriers() {
        processStructureBoundary(blockPos -> {
            if (this.level.getBlockState(blockPos).is((BlockState) Blocks.BARRIER)) {
                this.level.setBlockAndUpdate(blockPos, Blocks.AIR.defaultBlockState());
            }
        });
    }

    public void processStructureBoundary(final Consumer<BlockPos> action) {
        AABB bounds = getStructureBounds();
        boolean hasCeiling = !((Boolean) getTestHolder().map(h -> {
            return Boolean.valueOf(((GameTestInstance) h.value()).skyAccess());
        }).orElse(false)).booleanValue();
        BlockPos low = BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ).offset(-1, -1, -1);
        BlockPos high = BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ);
        BlockPos.betweenClosedStream(low, high).forEach(blockPos -> {
            boolean isNonCeilingEdge = blockPos.getX() == low.getX() || blockPos.getX() == high.getX() || blockPos.getZ() == low.getZ() || blockPos.getZ() == high.getZ() || blockPos.getY() == low.getY();
            boolean isCeiling = blockPos.getY() == high.getY();
            if (isNonCeilingEdge || (isCeiling && hasCeiling)) {
                action.accept(blockPos);
            }
        });
    }

    public void markError(final BlockPos pos, final Component text) {
        this.errorMarkers.add(new ErrorMarker(pos, text));
        setChanged();
    }

    public void clearErrorMarkers() {
        if (!this.errorMarkers.isEmpty()) {
            this.errorMarkers.clear();
            setChanged();
        }
    }

    public List<ErrorMarker> getErrorMarkers() {
        return this.errorMarkers;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/TestInstanceBlockEntity$ErrorMarker.class */
    public static final class ErrorMarker extends Record {
        private final BlockPos pos;
        private final Component text;
        public static final Codec<ErrorMarker> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(BlockPos.CODEC.fieldOf("pos").forGetter((v0) -> {
                return v0.pos();
            }), ComponentSerialization.CODEC.fieldOf(Display.TextDisplay.TAG_TEXT).forGetter((v0) -> {
                return v0.text();
            })).apply(i, ErrorMarker::new);
        });
        public static final Codec<List<ErrorMarker>> LIST_CODEC = CODEC.listOf();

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.TestInstanceBlockEntity.ErrorMarker.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.TestInstanceBlockEntity.ErrorMarker.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.TestInstanceBlockEntity.ErrorMarker.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.TestInstanceBlockEntity.ErrorMarker.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.TestInstanceBlockEntity.ErrorMarker.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.TestInstanceBlockEntity.ErrorMarker.equals(java.lang.Object):boolean");
        }

        public ErrorMarker(BlockPos pos, Component text) {
            this.pos = pos;
            this.text = text;
        }

        public BlockPos pos() {
            return this.pos;
        }

        public Component text() {
            return this.text;
        }
    }
}
