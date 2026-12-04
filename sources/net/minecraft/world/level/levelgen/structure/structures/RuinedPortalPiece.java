package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlackstoneReplaceProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockAgeProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.LavaSubmergedBlockProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProtectedBlockProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.RandomBlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/RuinedPortalPiece.class */
public class RuinedPortalPiece extends TemplateStructurePiece {
    private static final float PROBABILITY_OF_GOLD_GONE = 0.3f;
    private static final float PROBABILITY_OF_MAGMA_INSTEAD_OF_NETHERRACK = 0.07f;
    private static final float PROBABILITY_OF_MAGMA_INSTEAD_OF_LAVA = 0.2f;
    private final VerticalPlacement verticalPlacement;
    private final Properties properties;

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/RuinedPortalPiece$Properties.class */
    public static final class Properties extends Record {
        private final boolean cold;
        private final float mossiness;
        private final boolean airPocket;
        private final boolean overgrown;
        private final boolean vines;
        private final boolean replaceWithBlackstone;
        public static final Codec<Properties> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(Codec.BOOL.fieldOf("cold").forGetter((v0) -> {
                return v0.cold();
            }), Codec.FLOAT.fieldOf("mossiness").forGetter((v0) -> {
                return v0.mossiness();
            }), Codec.BOOL.fieldOf("air_pocket").forGetter((v0) -> {
                return v0.airPocket();
            }), Codec.BOOL.fieldOf("overgrown").forGetter((v0) -> {
                return v0.overgrown();
            }), Codec.BOOL.fieldOf("vines").forGetter((v0) -> {
                return v0.vines();
            }), Codec.BOOL.fieldOf("replace_with_blackstone").forGetter((v0) -> {
                return v0.replaceWithBlackstone();
            })).apply(i, (v1, v2, v3, v4, v5, v6) -> {
                return new Properties(v1, v2, v3, v4, v5, v6);
            });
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.structure.structures.RuinedPortalPiece.Properties.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.structure.structures.RuinedPortalPiece.Properties.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.structure.structures.RuinedPortalPiece.Properties.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.structure.structures.RuinedPortalPiece.Properties.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.structure.structures.RuinedPortalPiece.Properties.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.structure.structures.RuinedPortalPiece.Properties.equals(java.lang.Object):boolean");
        }

        public Properties(boolean cold, float mossiness, boolean airPocket, boolean overgrown, boolean vines, boolean replaceWithBlackstone) {
            this.cold = cold;
            this.mossiness = mossiness;
            this.airPocket = airPocket;
            this.overgrown = overgrown;
            this.vines = vines;
            this.replaceWithBlackstone = replaceWithBlackstone;
        }

        public boolean cold() {
            return this.cold;
        }

        public float mossiness() {
            return this.mossiness;
        }

        public boolean airPocket() {
            return this.airPocket;
        }

        public boolean overgrown() {
            return this.overgrown;
        }

        public boolean vines() {
            return this.vines;
        }

        public boolean replaceWithBlackstone() {
            return this.replaceWithBlackstone;
        }
    }

    public RuinedPortalPiece(final HolderGetter.Provider registries, final StructureTemplateManager structureTemplateManager, final BlockPos templatePosition, final VerticalPlacement verticalPlacement, final Properties properties, final Identifier templateLocation, final StructureTemplate template, final Rotation rotation, final Mirror mirror, final BlockPos pivot) {
        super(StructurePieceType.RUINED_PORTAL, 0, structureTemplateManager, templateLocation, templateLocation.toString(), makeSettings(registries, mirror, rotation, verticalPlacement, pivot, properties), templatePosition);
        this.verticalPlacement = verticalPlacement;
        this.properties = properties;
    }

    public RuinedPortalPiece(final StructurePieceSerializationContext context, final CompoundTag tag) {
        super(StructurePieceType.RUINED_PORTAL, tag, context.structureTemplateManager(), location -> {
            return makeSettings(context.registryAccess(), context.structureTemplateManager(), tag, location);
        });
        this.verticalPlacement = (VerticalPlacement) tag.read("VerticalPlacement", VerticalPlacement.CODEC).orElseThrow();
        this.properties = (Properties) tag.read(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG, Properties.CODEC).orElseThrow();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.levelgen.structure.TemplateStructurePiece, net.minecraft.world.level.levelgen.structure.StructurePiece
    public void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.store(Entity.TAG_ROTATION, (Codec<Codec<Rotation>>) Rotation.LEGACY_CODEC, (Codec<Rotation>) this.placeSettings.getRotation());
        tag.store("Mirror", (Codec<Codec<Mirror>>) Mirror.LEGACY_CODEC, (Codec<Mirror>) this.placeSettings.getMirror());
        tag.store("VerticalPlacement", (Codec<Codec<VerticalPlacement>>) VerticalPlacement.CODEC, (Codec<VerticalPlacement>) this.verticalPlacement);
        tag.store(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG, (Codec<Codec<Properties>>) Properties.CODEC, (Codec<Properties>) this.properties);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static StructurePlaceSettings makeSettings(final HolderGetter.Provider registries, final StructureTemplateManager structureTemplateManager, final CompoundTag tag, final Identifier location) {
        StructureTemplate template = structureTemplateManager.getOrEmpty(location);
        BlockPos pivot = new BlockPos(template.getSize().getX() / 2, 0, template.getSize().getZ() / 2);
        return makeSettings(registries, (Mirror) tag.read("Mirror", Mirror.LEGACY_CODEC).orElseThrow(), (Rotation) tag.read(Entity.TAG_ROTATION, Rotation.LEGACY_CODEC).orElseThrow(), (VerticalPlacement) tag.read("VerticalPlacement", VerticalPlacement.CODEC).orElseThrow(), pivot, (Properties) Properties.CODEC.parse(new Dynamic(NbtOps.INSTANCE, tag.get(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG))).getPartialOrThrow());
    }

    private static StructurePlaceSettings makeSettings(final HolderGetter.Provider registries, final Mirror mirror, final Rotation rotation, final VerticalPlacement verticalPlacement, final BlockPos pivot, final Properties properties) {
        HolderGetter<Block> blocks = registries.lookupOrThrow(Registries.BLOCK);
        BlockIgnoreProcessor ignoreProcessor = properties.airPocket ? BlockIgnoreProcessor.STRUCTURE_BLOCK : BlockIgnoreProcessor.STRUCTURE_AND_AIR;
        List<ProcessorRule> rules = new ArrayList<>();
        rules.add(getBlockReplaceRule(Blocks.GOLD_BLOCK, 0.3f, Blocks.AIR));
        rules.add(getLavaProcessorRule(verticalPlacement, properties));
        if (!properties.cold) {
            rules.add(getBlockReplaceRule(Blocks.NETHERRACK, PROBABILITY_OF_MAGMA_INSTEAD_OF_NETHERRACK, Blocks.MAGMA_BLOCK));
        }
        StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation).setMirror(mirror).setRotationPivot(pivot).addProcessor(ignoreProcessor).addProcessor(new RuleProcessor(rules)).addProcessor(new BlockAgeProcessor(properties.mossiness)).addProcessor(new ProtectedBlockProcessor(blocks.getOrThrow(BlockTags.FEATURES_CANNOT_REPLACE))).addProcessor(new LavaSubmergedBlockProcessor());
        if (properties.replaceWithBlackstone) {
            settings.addProcessor(BlackstoneReplaceProcessor.INSTANCE);
        }
        return settings;
    }

    private static ProcessorRule getLavaProcessorRule(final VerticalPlacement verticalPlacement, final Properties properties) {
        if (verticalPlacement == VerticalPlacement.ON_OCEAN_FLOOR) {
            return getBlockReplaceRule(Blocks.LAVA, Blocks.MAGMA_BLOCK);
        }
        if (properties.cold) {
            return getBlockReplaceRule(Blocks.LAVA, Blocks.NETHERRACK);
        }
        return getBlockReplaceRule(Blocks.LAVA, 0.2f, Blocks.MAGMA_BLOCK);
    }

    @Override // net.minecraft.world.level.levelgen.structure.TemplateStructurePiece, net.minecraft.world.level.levelgen.structure.StructurePiece
    public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox chunkBB, final ChunkPos chunkPos, final BlockPos referencePos) {
        BoundingBox boundingBox = this.template.getBoundingBox(this.placeSettings, this.templatePosition);
        if (!chunkBB.isInside(boundingBox.getCenter())) {
            return;
        }
        chunkBB.encapsulate(boundingBox);
        super.postProcess(level, structureManager, generator, random, chunkBB, chunkPos, referencePos);
        spreadNetherrack(random, level);
        addNetherrackDripColumnsBelowPortal(random, level);
        if (this.properties.vines || this.properties.overgrown) {
            BlockPos.betweenClosedStream(getBoundingBox()).forEach(pos -> {
                if (this.properties.vines) {
                    maybeAddVines(random, level, pos);
                }
                if (this.properties.overgrown) {
                    maybeAddLeavesAbove(random, level, pos);
                }
            });
        }
    }

    @Override // net.minecraft.world.level.levelgen.structure.TemplateStructurePiece
    protected void handleDataMarker(final String markerId, final BlockPos pos, final ServerLevelAccessor level, final RandomSource random, final BoundingBox chunkBB) {
    }

    private void maybeAddVines(final RandomSource random, final LevelAccessor level, final BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.is((BlockState) Blocks.VINE)) {
            return;
        }
        Direction direction = getRandomHorizontalDirection(random);
        BlockPos neighbourPos = pos.relative(direction);
        BlockState neighourState = level.getBlockState(neighbourPos);
        if (!neighourState.isAir() || !Block.isFaceFull(state.getCollisionShape(level, pos), direction)) {
            return;
        }
        BooleanProperty vineDir = VineBlock.getPropertyForFace(direction.getOpposite());
        level.setBlockAndUpdate(neighbourPos, Blocks.VINE.defaultBlockState().setValue(vineDir, true));
    }

    private void maybeAddLeavesAbove(final RandomSource random, final LevelAccessor level, final BlockPos pos) {
        if (random.nextFloat() < 0.5f && level.getBlockState(pos).is((BlockState) Blocks.NETHERRACK) && level.getBlockState(pos.above()).isAir()) {
            level.setBlockAndUpdate(pos.above(), Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        }
    }

    private void addNetherrackDripColumnsBelowPortal(final RandomSource random, final LevelAccessor level) {
        for (int x = this.boundingBox.minX() + 1; x < this.boundingBox.maxX(); x++) {
            for (int z = this.boundingBox.minZ() + 1; z < this.boundingBox.maxZ(); z++) {
                BlockPos pos = new BlockPos(x, this.boundingBox.minY(), z);
                if (level.getBlockState(pos).is((BlockState) Blocks.NETHERRACK)) {
                    addNetherrackDripColumn(random, level, pos.below());
                }
            }
        }
    }

    private void addNetherrackDripColumn(final RandomSource random, final LevelAccessor level, final BlockPos pos) {
        BlockPos.MutableBlockPos currentPos = pos.mutable();
        placeNetherrackOrMagma(random, level, currentPos);
        int remainingCap = 8;
        while (remainingCap > 0 && random.nextFloat() < 0.5f) {
            currentPos.move(Direction.DOWN);
            remainingCap--;
            placeNetherrackOrMagma(random, level, currentPos);
        }
    }

    private void spreadNetherrack(final RandomSource random, final LevelAccessor level) {
        boolean followGroundSurface = this.verticalPlacement == VerticalPlacement.ON_LAND_SURFACE || this.verticalPlacement == VerticalPlacement.ON_OCEAN_FLOOR;
        BlockPos center = this.boundingBox.getCenter();
        int centerX = center.getX();
        int centerZ = center.getZ();
        float[] netherrackProbabilityByDistance = {1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 0.9f, 0.9f, 0.8f, 0.7f, 0.6f, 0.4f, 0.2f};
        int maxDistance = netherrackProbabilityByDistance.length;
        int averageWidth = (this.boundingBox.getXSpan() + this.boundingBox.getZSpan()) / 2;
        int distanceAdjustment = random.nextInt(Math.max(1, 8 - (averageWidth / 2)));
        BlockPos.MutableBlockPos pos = BlockPos.ZERO.mutable();
        for (int x = centerX - maxDistance; x <= centerX + maxDistance; x++) {
            for (int z = centerZ - maxDistance; z <= centerZ + maxDistance; z++) {
                int distance = Math.abs(x - centerX) + Math.abs(z - centerZ);
                int adjustedDistance = Math.max(0, distance + distanceAdjustment);
                if (adjustedDistance < maxDistance) {
                    float probabilityOfNetherrack = netherrackProbabilityByDistance[adjustedDistance];
                    if (random.nextDouble() < probabilityOfNetherrack) {
                        int surfaceY = getSurfaceY(level, x, z, this.verticalPlacement);
                        int y = followGroundSurface ? surfaceY : Math.min(this.boundingBox.minY(), surfaceY);
                        pos.set(x, y, z);
                        if (Math.abs(y - this.boundingBox.minY()) <= 3 && canBlockBeReplacedByNetherrackOrMagma(level, pos)) {
                            placeNetherrackOrMagma(random, level, pos);
                            if (this.properties.overgrown) {
                                maybeAddLeavesAbove(random, level, pos);
                            }
                            addNetherrackDripColumn(random, level, pos.below());
                        }
                    }
                }
            }
        }
    }

    private boolean canBlockBeReplacedByNetherrackOrMagma(final LevelAccessor level, final BlockPos pos) {
        return canBlockBeReplacedByNetherrackOrMagma(level.getBlockState(pos));
    }

    private boolean canBlockBeReplacedByNetherrackOrMagma(final BlockState state) {
        return (state.is((BlockState) Blocks.AIR) || state.is((BlockState) Blocks.OBSIDIAN) || state.is((TagKey) BlockTags.FEATURES_CANNOT_REPLACE) || (this.verticalPlacement != VerticalPlacement.IN_NETHER && state.is((BlockState) Blocks.LAVA))) ? false : true;
    }

    private void placeNetherrackOrMagma(final RandomSource random, final LevelAccessor level, final BlockPos pos) {
        if (canBlockBeReplacedByNetherrackOrMagma(level, pos)) {
            if (!this.properties.cold && random.nextFloat() < PROBABILITY_OF_MAGMA_INSTEAD_OF_NETHERRACK) {
                level.setBlockAndUpdate(pos, Blocks.MAGMA_BLOCK.defaultBlockState());
            } else {
                level.setBlockAndUpdate(pos, Blocks.NETHERRACK.defaultBlockState());
            }
        }
    }

    private static int getSurfaceY(final LevelAccessor level, final int x, final int z, final VerticalPlacement verticalPlacement) {
        return level.getHeight(getHeightMapType(verticalPlacement), x, z) - 1;
    }

    public static Heightmap.Types getHeightMapType(final VerticalPlacement verticalPlacement) {
        return verticalPlacement == VerticalPlacement.ON_OCEAN_FLOOR ? Heightmap.Types.OCEAN_FLOOR_WG : Heightmap.Types.WORLD_SURFACE_WG;
    }

    private static ProcessorRule getBlockReplaceRule(final Block source, final float probability, final Block target) {
        return new ProcessorRule(new RandomBlockMatchTest(source, probability), AlwaysTrueTest.INSTANCE, target.defaultBlockState());
    }

    private static ProcessorRule getBlockReplaceRule(final Block source, final Block target) {
        return new ProcessorRule(new BlockMatchTest(source), AlwaysTrueTest.INSTANCE, target.defaultBlockState());
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/RuinedPortalPiece$VerticalPlacement.class */
    public enum VerticalPlacement implements StringRepresentable {
        ON_LAND_SURFACE("on_land_surface"),
        PARTLY_BURIED("partly_buried"),
        ON_OCEAN_FLOOR("on_ocean_floor"),
        IN_MOUNTAIN("in_mountain"),
        UNDERGROUND("underground"),
        IN_NETHER("in_nether");
        
        public static final Codec<VerticalPlacement> CODEC = StringRepresentable.fromEnum(VerticalPlacement::values);
        private final String name;

        VerticalPlacement(final String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }
}
