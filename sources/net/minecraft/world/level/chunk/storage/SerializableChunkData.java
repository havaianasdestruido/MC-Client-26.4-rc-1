package net.minecraft.world.level.chunk.storage;

import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.Optionull;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.visitors.CollectFields;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.NoiseBiomeChunk;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RetroGen;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.ProtoChunkTicks;
import net.minecraft.world.ticks.SavedTick;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/storage/SerializableChunkData.class */
public final class SerializableChunkData extends Record {
    private final PalettedContainerFactory containerFactory;
    private final ChunkPos chunkPos;
    private final int minSectionY;
    private final long lastUpdateTime;
    private final long inhabitedTime;
    private final ChunkStatus chunkStatus;
    private final BlendingData.Packed blendingData;
    private final RetroGen retroGen;
    private final UpgradeData upgradeData;
    private final Map<Heightmap.Types, long[]> heightmaps;
    private final ChunkAccess.PackedTicks packedTicks;
    private final ShortList[] postProcessingSections;
    private final boolean lightCorrect;
    private final List<SectionData> sectionData;
    private final NoiseBiomeChunk noiseBiomeChunk;
    private final List<CompoundTag> entities;
    private final List<CompoundTag> blockEntities;
    private final CompoundTag structureData;
    private static final Codec<List<SavedTick<Block>>> BLOCK_TICKS_CODEC = SavedTick.codec(BuiltInRegistries.BLOCK.byNameCodec()).listOf();
    private static final Codec<List<SavedTick<Fluid>>> FLUID_TICKS_CODEC = SavedTick.codec(BuiltInRegistries.FLUID.byNameCodec()).listOf();
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String TAG_UPGRADE_DATA = "UpgradeData";
    private static final String BLOCK_TICKS_TAG = "block_ticks";
    private static final String FLUID_TICKS_TAG = "fluid_ticks";
    public static final String X_POS_TAG = "xPos";
    public static final String Z_POS_TAG = "zPos";
    public static final String HEIGHTMAPS_TAG = "Heightmaps";
    public static final String IS_LIGHT_ON_TAG = "isLightOn";
    public static final String SECTIONS_TAG = "sections";
    public static final String BLOCK_LIGHT_TAG = "BlockLight";
    public static final String SKY_LIGHT_TAG = "SkyLight";
    public static final String STATUS_TAG = "status";
    private static final String STRUCTURES_TAG = "structures";
    private static final String STRUCTURE_STARTS_TAG = "starts";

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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.chunk.storage.SerializableChunkData.toString():java.lang.String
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.chunk.storage.SerializableChunkData.toString():java.lang.String");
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.chunk.storage.SerializableChunkData.hashCode():int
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.chunk.storage.SerializableChunkData.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.chunk.storage.SerializableChunkData.equals(java.lang.Object):boolean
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.chunk.storage.SerializableChunkData.equals(java.lang.Object):boolean");
    }

    public SerializableChunkData(PalettedContainerFactory containerFactory, ChunkPos chunkPos, int minSectionY, long lastUpdateTime, long inhabitedTime, ChunkStatus chunkStatus, BlendingData.Packed blendingData, RetroGen retroGen, UpgradeData upgradeData, Map<Heightmap.Types, long[]> heightmaps, ChunkAccess.PackedTicks packedTicks, ShortList[] postProcessingSections, boolean lightCorrect, List<SectionData> sectionData, NoiseBiomeChunk noiseBiomeChunk, List<CompoundTag> entities, List<CompoundTag> blockEntities, CompoundTag structureData) {
        this.containerFactory = containerFactory;
        this.chunkPos = chunkPos;
        this.minSectionY = minSectionY;
        this.lastUpdateTime = lastUpdateTime;
        this.inhabitedTime = inhabitedTime;
        this.chunkStatus = chunkStatus;
        this.blendingData = blendingData;
        this.retroGen = retroGen;
        this.upgradeData = upgradeData;
        this.heightmaps = heightmaps;
        this.packedTicks = packedTicks;
        this.postProcessingSections = postProcessingSections;
        this.lightCorrect = lightCorrect;
        this.sectionData = sectionData;
        this.noiseBiomeChunk = noiseBiomeChunk;
        this.entities = entities;
        this.blockEntities = blockEntities;
        this.structureData = structureData;
    }

    public PalettedContainerFactory containerFactory() {
        return this.containerFactory;
    }

    public ChunkPos chunkPos() {
        return this.chunkPos;
    }

    public int minSectionY() {
        return this.minSectionY;
    }

    public long lastUpdateTime() {
        return this.lastUpdateTime;
    }

    public long inhabitedTime() {
        return this.inhabitedTime;
    }

    public ChunkStatus chunkStatus() {
        return this.chunkStatus;
    }

    public BlendingData.Packed blendingData() {
        return this.blendingData;
    }

    public RetroGen retroGen() {
        return this.retroGen;
    }

    public UpgradeData upgradeData() {
        return this.upgradeData;
    }

    public Map<Heightmap.Types, long[]> heightmaps() {
        return this.heightmaps;
    }

    public ChunkAccess.PackedTicks packedTicks() {
        return this.packedTicks;
    }

    public ShortList[] postProcessingSections() {
        return this.postProcessingSections;
    }

    public boolean lightCorrect() {
        return this.lightCorrect;
    }

    public List<SectionData> sectionData() {
        return this.sectionData;
    }

    public NoiseBiomeChunk noiseBiomeChunk() {
        return this.noiseBiomeChunk;
    }

    public List<CompoundTag> entities() {
        return this.entities;
    }

    public List<CompoundTag> blockEntities() {
        return this.blockEntities;
    }

    public CompoundTag structureData() {
        return this.structureData;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/chunk/storage/SerializableChunkData$SectionData.class */
    public static final class SectionData extends Record {
        private final int y;
        private final LevelChunkSection chunkSection;
        private final DataLayer blockLight;
        private final DataLayer skyLight;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.chunk.storage.SerializableChunkData.SectionData.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.chunk.storage.SerializableChunkData.SectionData.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.chunk.storage.SerializableChunkData.SectionData.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.chunk.storage.SerializableChunkData.SectionData.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.chunk.storage.SerializableChunkData.SectionData.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.chunk.storage.SerializableChunkData.SectionData.equals(java.lang.Object):boolean");
        }

        public SectionData(int y, LevelChunkSection chunkSection, DataLayer blockLight, DataLayer skyLight) {
            this.y = y;
            this.chunkSection = chunkSection;
            this.blockLight = blockLight;
            this.skyLight = skyLight;
        }

        public int y() {
            return this.y;
        }

        public LevelChunkSection chunkSection() {
            return this.chunkSection;
        }

        public DataLayer blockLight() {
            return this.blockLight;
        }

        public DataLayer skyLight() {
            return this.skyLight;
        }
    }

    public static SerializableChunkData parse(final LevelHeightAccessor levelHeight, final PalettedContainerFactory containerFactory, final CompoundTag chunkData) {
        LevelChunkSection section;
        if (chunkData.getString("status").isEmpty()) {
            return null;
        }
        ChunkPos chunkPos = new ChunkPos(chunkData.getIntOr(X_POS_TAG, 0), chunkData.getIntOr(Z_POS_TAG, 0));
        long lastUpdateTime = chunkData.getLongOr("LastUpdate", 0L);
        long inhabitedTime = chunkData.getLongOr("InhabitedTime", 0L);
        ChunkStatus status = (ChunkStatus) chunkData.read("status", ChunkStatus.CODEC).orElse(ChunkStatus.EMPTY);
        UpgradeData upgradeData = (UpgradeData) chunkData.getCompound(TAG_UPGRADE_DATA).map(tag -> {
            return new UpgradeData(tag, levelHeight);
        }).orElse(UpgradeData.EMPTY);
        boolean lightCorrect = chunkData.getBooleanOr(IS_LIGHT_ON_TAG, false);
        BlendingData.Packed blendingData = (BlendingData.Packed) chunkData.read("blending_data", BlendingData.Packed.CODEC).orElse(null);
        RetroGen retroGen = (RetroGen) chunkData.read("retrogen", RetroGen.CODEC).orElse(null);
        Map<Heightmap.Types, long[]> heightmaps = new EnumMap<>(Heightmap.Types.class);
        chunkData.getCompound(HEIGHTMAPS_TAG).ifPresent(heightmapsTag -> {
            Heightmap.Types[] arr$ = Heightmap.Types.values();
            for (Heightmap.Types type : arr$) {
                heightmapsTag.getLongArray(type.getSerializationKey()).ifPresent(longs -> {
                    heightmaps.put(type, longs);
                });
            }
        });
        List<SavedTick<Block>> blockTicks = SavedTick.filterTickListForChunk((List) chunkData.read(BLOCK_TICKS_TAG, BLOCK_TICKS_CODEC).orElse(List.of()), chunkPos);
        List<SavedTick<Fluid>> fluidTicks = SavedTick.filterTickListForChunk((List) chunkData.read(FLUID_TICKS_TAG, FLUID_TICKS_CODEC).orElse(List.of()), chunkPos);
        ChunkAccess.PackedTicks packedTicks = new ChunkAccess.PackedTicks(blockTicks, fluidTicks);
        ListTag postProcessTags = chunkData.getListOrEmpty("PostProcessing");
        ShortList[] postProcessingSections = new ShortList[postProcessTags.size()];
        for (int sectionIndex = 0; sectionIndex < postProcessTags.size(); sectionIndex++) {
            ListTag offsetsTag = postProcessTags.getList(sectionIndex).orElse(null);
            if (offsetsTag != null && !offsetsTag.isEmpty()) {
                ShortArrayList shortArrayList = new ShortArrayList(offsetsTag.size());
                for (int i = 0; i < offsetsTag.size(); i++) {
                    shortArrayList.add(offsetsTag.getShortOr(i, (short) 0));
                }
                postProcessingSections[sectionIndex] = shortArrayList;
            }
        }
        List<CompoundTag> entities = chunkData.getList(StructureTemplate.ENTITIES_TAG).stream().flatMap((v0) -> {
            return v0.compoundStream();
        }).toList();
        List<CompoundTag> blockEntities = chunkData.getList("block_entities").stream().flatMap((v0) -> {
            return v0.compoundStream();
        }).toList();
        CompoundTag structureData = chunkData.getCompoundOrEmpty(STRUCTURES_TAG);
        ListTag sectionTags = chunkData.getListOrEmpty(SECTIONS_TAG);
        List<SectionData> sectionData = new ArrayList<>(sectionTags.size());
        Codec<PalettedContainerRO<Holder<Biome>>> noiseBiomeCodec = containerFactory.noiseBiomeContainerCodec();
        Codec<PalettedContainerRO<Holder<Biome>>> biomesCodec = containerFactory.biomeContainerCodec();
        Codec<PalettedContainer<BlockState>> blockStatesCodec = containerFactory.blockStatesContainerCodec();
        NoiseBiomeChunk.Builder noiseBiomeChunkBuilder = new NoiseBiomeChunk.Builder(levelHeight, chunkPos);
        for (int i2 = 0; i2 < sectionTags.size(); i2++) {
            Optional<CompoundTag> maybeSectionTag = sectionTags.getCompound(i2);
            if (!maybeSectionTag.isEmpty()) {
                CompoundTag sectionTag = maybeSectionTag.get();
                int y = sectionTag.getByteOr("Y", (byte) 0);
                if (y >= levelHeight.getMinSectionY() && y <= levelHeight.getMaxSectionY()) {
                    Optional<U> map = sectionTag.getCompound("block_states").map(container -> {
                        return (PalettedContainer) blockStatesCodec.parse(NbtOps.INSTANCE, container).promotePartial(msg -> {
                            logErrors(chunkPos, y, msg);
                        }).getOrThrow(ChunkReadException::new);
                    });
                    Objects.requireNonNull(containerFactory);
                    PalettedContainer<BlockState> blocks = (PalettedContainer) map.orElseGet(this::createForBlockStates);
                    Optional<U> map2 = sectionTag.getCompound("biomes").map(container2 -> {
                        return (PalettedContainerRO) biomesCodec.parse(NbtOps.INSTANCE, container2).promotePartial(msg -> {
                            logErrors(chunkPos, y, msg);
                        }).getOrThrow(ChunkReadException::new);
                    });
                    Objects.requireNonNull(containerFactory);
                    PalettedContainerRO<Holder<Biome>> biomes = (PalettedContainerRO) map2.orElseGet(this::createForBiomes);
                    sectionTag.getCompound("noise_biomes").map(container3 -> {
                        return (PalettedContainerRO) noiseBiomeCodec.parse(NbtOps.INSTANCE, container3).promotePartial(msg -> {
                            logErrors(chunkPos, y, msg);
                        }).getOrThrow(ChunkReadException::new);
                    }).ifPresent(noiseBiomes -> {
                        noiseBiomeChunkBuilder.addSection(y, noiseBiomes);
                    });
                    section = new LevelChunkSection(blocks, biomes);
                } else {
                    section = null;
                }
                DataLayer blockLight = (DataLayer) sectionTag.getByteArray(BLOCK_LIGHT_TAG).map(DataLayer::new).orElse(null);
                DataLayer skyLight = (DataLayer) sectionTag.getByteArray(SKY_LIGHT_TAG).map(DataLayer::new).orElse(null);
                sectionData.add(new SectionData(y, section, blockLight, skyLight));
            }
        }
        NoiseBiomeChunk noiseBiomeChunk = noiseBiomeChunkBuilder.build(containerFactory);
        return new SerializableChunkData(containerFactory, chunkPos, levelHeight.getMinSectionY(), lastUpdateTime, inhabitedTime, status, blendingData, retroGen, upgradeData, heightmaps, packedTicks, postProcessingSections, lightCorrect, sectionData, noiseBiomeChunk, entities, blockEntities, structureData);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public ProtoChunk read(final ServerLevel level, final PoiManager poiManager, final RegionStorageInfo regionInfo, final ChunkPos pos) {
        ChunkAccess chunk;
        if (!Objects.equals(pos, this.chunkPos)) {
            LOGGER.error("Chunk file at {} is in the wrong location; relocating. (Expected {}, got {})", new Object[]{pos, pos, this.chunkPos});
            level.getServer().reportMisplacedChunk(this.chunkPos, pos, regionInfo);
        }
        int sectionCount = level.getSectionsCount();
        LevelChunkSection[] sections = new LevelChunkSection[sectionCount];
        boolean skyLight = level.dimensionType().hasSkyLight();
        ChunkSource chunkSource = level.getChunkSource();
        LevelLightEngine lightEngine = chunkSource.getLightEngine();
        PalettedContainerFactory containerFactory = level.palettedContainerFactory();
        boolean loadedAnyLight = false;
        for (SectionData section : this.sectionData) {
            SectionPos sectionPos = SectionPos.of(pos, section.y);
            if (section.chunkSection != null) {
                sections[level.getSectionIndexFromSectionY(section.y)] = section.chunkSection;
                poiManager.checkConsistencyWithBlocks(sectionPos, section.chunkSection);
            }
            boolean hasBlockLight = section.blockLight != null;
            boolean hasSkyLight = skyLight && section.skyLight != null;
            if (hasBlockLight || hasSkyLight) {
                if (!loadedAnyLight) {
                    lightEngine.retainData(pos, true);
                    loadedAnyLight = true;
                }
                if (hasBlockLight) {
                    lightEngine.queueSectionData(LightLayer.BLOCK, sectionPos, section.blockLight);
                }
                if (hasSkyLight) {
                    lightEngine.queueSectionData(LightLayer.SKY, sectionPos, section.skyLight);
                }
            }
        }
        ChunkType chunkType = this.chunkStatus.getChunkType();
        if (chunkType == ChunkType.LEVELCHUNK) {
            LevelChunkTicks<Block> blockTicks = new LevelChunkTicks<>(this.packedTicks.blocks());
            LevelChunkTicks<Fluid> fluidTicks = new LevelChunkTicks<>(this.packedTicks.fluids());
            chunk = new LevelChunk(level.getLevel(), pos, this.upgradeData, blockTicks, fluidTicks, this.inhabitedTime, sections, postLoadChunk(level, this.entities, this.blockEntities), BlendingData.unpack(this.blendingData));
        } else {
            ProtoChunkTicks<Block> blockTicks2 = ProtoChunkTicks.load(this.packedTicks.blocks());
            ProtoChunkTicks<Fluid> fluidTicks2 = ProtoChunkTicks.load(this.packedTicks.fluids());
            ProtoChunk protoChunk = new ProtoChunk(pos, this.upgradeData, sections, blockTicks2, fluidTicks2, level, containerFactory, BlendingData.unpack(this.blendingData));
            chunk = protoChunk;
            chunk.setInhabitedTime(this.inhabitedTime);
            if (this.retroGen != null) {
                protoChunk.setRetroGen(this.retroGen);
            }
            protoChunk.setPersistedStatus(this.chunkStatus);
            if (this.chunkStatus.isOrAfter(ChunkStatus.INITIALIZE_LIGHT) || (this.retroGen != null && this.retroGen.keepsLight())) {
                protoChunk.setLightEngine(lightEngine);
            }
            protoChunk.setNoiseBiomeChunk(this.noiseBiomeChunk);
        }
        chunk.setLightCorrect(this.lightCorrect);
        Set<Heightmap.Types> toPrime = EnumSet.copyOf((EnumSet) chunk.getPersistedStatus().heightmapsAfter());
        for (Map.Entry<Heightmap.Types, long[]> entry : this.heightmaps.entrySet()) {
            chunk.setHeightmap(entry.getKey(), entry.getValue());
            toPrime.remove(entry.getKey());
        }
        Heightmap.primeHeightmaps(chunk, toPrime);
        chunk.setAllStarts(unpackStructureStart(StructurePieceSerializationContext.fromLevel(level), this.structureData, level.getSeed()));
        chunk.setAllReferences(unpackStructureReferences(level.registryAccess(), pos, this.structureData));
        for (int sectionIndex = 0; sectionIndex < this.postProcessingSections.length; sectionIndex++) {
            ShortList postProcessingSection = this.postProcessingSections[sectionIndex];
            if (postProcessingSection != null) {
                chunk.addPackedPostProcess(postProcessingSection, sectionIndex);
            }
        }
        if (chunkType == ChunkType.LEVELCHUNK) {
            return new ImposterProtoChunk((LevelChunk) chunk);
        }
        ProtoChunk protoChunk2 = (ProtoChunk) chunk;
        for (CompoundTag entity : this.entities) {
            protoChunk2.addEntity(entity);
        }
        for (CompoundTag blockEntity : this.blockEntities) {
            protoChunk2.setBlockEntityNbt(blockEntity);
        }
        return protoChunk2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logErrors(final ChunkPos pos, final int sectionY, final String message) {
        LOGGER.error("Recoverable errors when loading section [{}, {}, {}]: {}", new Object[]{Integer.valueOf(pos.x()), Integer.valueOf(sectionY), Integer.valueOf(pos.z()), message});
    }

    public static SerializableChunkData copyOf(final ServerLevel level, final ChunkAccess chunk) {
        NoiseBiomeChunk noiseBiomeChunk;
        if (!chunk.canBeSerialized()) {
            throw new IllegalArgumentException("Chunk can't be serialized: " + String.valueOf(chunk));
        }
        ChunkPos pos = chunk.getPos();
        List<SectionData> sectionData = new ArrayList<>();
        LevelChunkSection[] chunkSections = chunk.getSections();
        LevelLightEngine lightEngine = level.getChunkSource().getLightEngine();
        for (int sectionY = lightEngine.getMinLightSection(); sectionY < lightEngine.getMaxLightSection(); sectionY++) {
            int sectionIndex = chunk.getSectionIndexFromSectionY(sectionY);
            boolean hasSection = sectionIndex >= 0 && sectionIndex < chunkSections.length;
            DataLayer sourceBlockLight = lightEngine.getLayerListener(LightLayer.BLOCK).getDataLayerData(SectionPos.of(pos, sectionY));
            DataLayer sourceSkyLight = lightEngine.getLayerListener(LightLayer.SKY).getDataLayerData(SectionPos.of(pos, sectionY));
            DataLayer blockLight = (sourceBlockLight == null || sourceBlockLight.isEmpty()) ? null : sourceBlockLight.copy();
            DataLayer skyLight = (sourceSkyLight == null || sourceSkyLight.isEmpty()) ? null : sourceSkyLight.copy();
            if (hasSection || blockLight != null || skyLight != null) {
                LevelChunkSection section = hasSection ? chunkSections[sectionIndex].copy() : null;
                sectionData.add(new SectionData(sectionY, section, blockLight, skyLight));
            }
        }
        List<CompoundTag> blockEntities = new ArrayList<>(chunk.getBlockEntitiesPos().size());
        for (BlockPos blockPos : chunk.getBlockEntitiesPos()) {
            CompoundTag blockEntityTag = chunk.getBlockEntityNbtForSaving(blockPos, level.registryAccess());
            if (blockEntityTag != null) {
                blockEntities.add(blockEntityTag);
            }
        }
        List<CompoundTag> entities = new ArrayList<>();
        if (chunk.getPersistedStatus().getChunkType() == ChunkType.PROTOCHUNK) {
            ProtoChunk protoChunk = (ProtoChunk) chunk;
            entities.addAll(protoChunk.getEntities());
        }
        Map<Heightmap.Types, long[]> heightmaps = new EnumMap<>(Heightmap.Types.class);
        for (Map.Entry<Heightmap.Types, Heightmap> entry : chunk.getHeightmaps()) {
            long[] data = entry.getValue().getRawData();
            heightmaps.put(entry.getKey(), (long[]) data.clone());
        }
        ChunkAccess.PackedTicks ticksForSerialization = chunk.getTicksForSerialization(level.getGameTime());
        ShortList[] postProcessingSections = (ShortList[]) Arrays.stream(chunk.getPostProcessing()).map(shorts -> {
            if (shorts == null || shorts.isEmpty()) {
                return null;
            }
            return new ShortArrayList(shorts);
        }).toArray(x$0 -> {
            return new ShortList[x$0];
        });
        CompoundTag structureData = packStructureData(StructurePieceSerializationContext.fromLevel(level), pos, chunk.getAllStarts(), chunk.getAllReferences());
        if (chunk instanceof ProtoChunk) {
            ProtoChunk protoChunk2 = (ProtoChunk) chunk;
            noiseBiomeChunk = protoChunk2.getNoiseBiomeChunk();
        } else {
            noiseBiomeChunk = null;
        }
        NoiseBiomeChunk noiseBiomeChunk2 = noiseBiomeChunk;
        return new SerializableChunkData(level.palettedContainerFactory(), pos, chunk.getMinSectionY(), level.getGameTime(), chunk.getInhabitedTime(), chunk.getPersistedStatus(), (BlendingData.Packed) Optionull.map(chunk.getBlendingData(), (v0) -> {
            return v0.pack();
        }), chunk.getRetroGen(), chunk.getUpgradeData().copy(), heightmaps, ticksForSerialization, postProcessingSections, chunk.isLightCorrect(), sectionData, noiseBiomeChunk2, entities, blockEntities, structureData);
    }

    public CompoundTag write() {
        PalettedContainerRO<Holder<Biome>> biomeSection;
        CompoundTag tag = NbtUtils.addCurrentDataVersion(new CompoundTag());
        tag.putInt(X_POS_TAG, this.chunkPos.x());
        tag.putInt("yPos", this.minSectionY);
        tag.putInt(Z_POS_TAG, this.chunkPos.z());
        tag.putLong("LastUpdate", this.lastUpdateTime);
        tag.putLong("InhabitedTime", this.inhabitedTime);
        tag.putString("status", BuiltInRegistries.CHUNK_STATUS.getKey(this.chunkStatus).toString());
        tag.storeNullable("blending_data", BlendingData.Packed.CODEC, this.blendingData);
        tag.storeNullable("retrogen", RetroGen.CODEC, this.retroGen);
        if (!this.upgradeData.isEmpty()) {
            tag.put(TAG_UPGRADE_DATA, this.upgradeData.write());
        }
        ListTag sectionTags = new ListTag();
        Codec<PalettedContainerRO<Holder<Biome>>> noiseBiomeCodec = this.containerFactory.noiseBiomeContainerCodec();
        Codec<PalettedContainerRO<Holder<Biome>>> biomeCodec = this.containerFactory.biomeContainerCodec();
        Codec<PalettedContainer<BlockState>> blockStatesCodec = this.containerFactory.blockStatesContainerCodec();
        for (SectionData section : this.sectionData) {
            CompoundTag sectionTag = new CompoundTag();
            LevelChunkSection chunkSection = section.chunkSection;
            if (chunkSection != null) {
                sectionTag.store("block_states", (Codec<Codec<PalettedContainer<BlockState>>>) blockStatesCodec, (Codec<PalettedContainer<BlockState>>) chunkSection.getStates());
                sectionTag.store("biomes", (Codec<Codec<PalettedContainerRO<Holder<Biome>>>>) biomeCodec, (Codec<PalettedContainerRO<Holder<Biome>>>) chunkSection.getBiomes());
            }
            if (this.noiseBiomeChunk != null && (biomeSection = this.noiseBiomeChunk.getSection(section.y)) != null) {
                sectionTag.store("noise_biomes", (Codec<Codec<PalettedContainerRO<Holder<Biome>>>>) noiseBiomeCodec, (Codec<PalettedContainerRO<Holder<Biome>>>) biomeSection);
            }
            if (section.blockLight != null) {
                sectionTag.putByteArray(BLOCK_LIGHT_TAG, section.blockLight.getData());
            }
            if (section.skyLight != null) {
                sectionTag.putByteArray(SKY_LIGHT_TAG, section.skyLight.getData());
            }
            if (!sectionTag.isEmpty()) {
                sectionTag.putByte("Y", (byte) section.y);
                sectionTags.add(sectionTag);
            }
        }
        tag.put(SECTIONS_TAG, sectionTags);
        if (this.lightCorrect) {
            tag.putBoolean(IS_LIGHT_ON_TAG, true);
        }
        ListTag blockEntityTags = new ListTag();
        blockEntityTags.addAll(this.blockEntities);
        tag.put("block_entities", blockEntityTags);
        if (this.chunkStatus.getChunkType() == ChunkType.PROTOCHUNK) {
            ListTag entityTags = new ListTag();
            entityTags.addAll(this.entities);
            tag.put(StructureTemplate.ENTITIES_TAG, entityTags);
        }
        saveTicks(tag, this.packedTicks);
        tag.put("PostProcessing", packOffsets(this.postProcessingSections));
        CompoundTag heightmapsTag = new CompoundTag();
        this.heightmaps.forEach(type, data -> {
            heightmapsTag.put(type.getSerializationKey(), new LongArrayTag(data));
        });
        tag.put(HEIGHTMAPS_TAG, heightmapsTag);
        tag.put(STRUCTURES_TAG, this.structureData);
        return tag;
    }

    private static void saveTicks(final CompoundTag levelData, final ChunkAccess.PackedTicks ticksForSerialization) {
        levelData.store(BLOCK_TICKS_TAG, (Codec<Codec<List<SavedTick<Block>>>>) BLOCK_TICKS_CODEC, (Codec<List<SavedTick<Block>>>) ticksForSerialization.blocks());
        levelData.store(FLUID_TICKS_TAG, (Codec<Codec<List<SavedTick<Fluid>>>>) FLUID_TICKS_CODEC, (Codec<List<SavedTick<Fluid>>>) ticksForSerialization.fluids());
    }

    public static ChunkStatus getChunkStatusFromTag(final CompoundTag tag) {
        return tag != null ? (ChunkStatus) tag.read("status", ChunkStatus.CODEC).orElse(ChunkStatus.EMPTY) : ChunkStatus.EMPTY;
    }

    private static LevelChunk.PostLoadProcessor postLoadChunk(final ServerLevel level, final List<CompoundTag> entities, final List<CompoundTag> blockEntities) {
        if (entities.isEmpty() && blockEntities.isEmpty()) {
            return null;
        }
        return levelChunk -> {
            if (!entities.isEmpty()) {
                ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(levelChunk.problemPath(), LOGGER);
                try {
                    level.addLegacyChunkEntities(EntityType.loadEntitiesRecursive(TagValueInput.create(reporter, level.registryAccess(), entities), level, EntitySpawnReason.LOAD));
                    reporter.close();
                } catch (Throwable t$) {
                    try {
                        reporter.close();
                    } catch (Throwable x2) {
                        t$.addSuppressed(x2);
                    }
                    throw t$;
                }
            }
            Iterator i$ = blockEntities.iterator();
            while (i$.hasNext()) {
                CompoundTag entityTag = (CompoundTag) i$.next();
                boolean keepPacked = entityTag.getBooleanOr("keepPacked", false);
                if (keepPacked) {
                    levelChunk.setBlockEntityNbt(entityTag);
                } else {
                    BlockPos pos = BlockEntity.getPosFromTag(levelChunk.getPos(), entityTag);
                    BlockEntity blockEntity = BlockEntity.loadStatic(pos, levelChunk.getBlockState(pos), entityTag, level.registryAccess());
                    if (blockEntity != null) {
                        levelChunk.setBlockEntity(blockEntity);
                    }
                }
            }
        };
    }

    private static CompoundTag packStructureData(final StructurePieceSerializationContext context, final ChunkPos pos, final Map<Structure, StructureStart> starts, final Map<Structure, LongSet> references) {
        CompoundTag outTag = new CompoundTag();
        CompoundTag startsTag = new CompoundTag();
        Registry<Structure> structuresRegistry = context.registryAccess().lookupOrThrow((ResourceKey) Registries.STRUCTURE);
        for (Map.Entry<Structure, StructureStart> entry : starts.entrySet()) {
            Identifier key = structuresRegistry.getKey(entry.getKey());
            startsTag.put(key.toString(), entry.getValue().createTag(context, pos));
        }
        outTag.put(STRUCTURE_STARTS_TAG, startsTag);
        CompoundTag referencesTag = new CompoundTag();
        for (Map.Entry<Structure, LongSet> entry2 : references.entrySet()) {
            if (!entry2.getValue().isEmpty()) {
                Identifier key2 = structuresRegistry.getKey(entry2.getKey());
                referencesTag.putLongArray(key2.toString(), entry2.getValue().toLongArray());
            }
        }
        outTag.put("References", referencesTag);
        return outTag;
    }

    private static Map<Structure, StructureStart> unpackStructureStart(final StructurePieceSerializationContext context, final CompoundTag tag, final long seed) {
        ImmutableMap.Builder<Structure, StructureStart> starts = ImmutableMap.builder();
        Registry<Structure> structuresRegistry = context.registryAccess().lookupOrThrow((ResourceKey) Registries.STRUCTURE);
        CompoundTag startsTag = tag.getCompoundOrEmpty(STRUCTURE_STARTS_TAG);
        for (String key : startsTag.keySet()) {
            Identifier id = Identifier.tryParse(key);
            Structure structure = structuresRegistry.getValue(id);
            if (structure == null) {
                LOGGER.error("Unknown structure start: {}", id);
            } else {
                StructureStart start = StructureStart.load(context, startsTag.getCompoundOrEmpty(key), seed, structure);
                if (start != null) {
                    starts.put(structure, start);
                }
            }
        }
        return starts.build();
    }

    private static Map<Structure, LongSet> unpackStructureReferences(final HolderGetter.Provider registryAccess, final ChunkPos pos, final CompoundTag tag) {
        Map<Structure, LongSet> outmap = new HashMap<>();
        HolderGetter<Structure> structuresRegistry = registryAccess.lookupOrThrow(Registries.STRUCTURE);
        CompoundTag referencesTag = tag.getCompoundOrEmpty("References");
        referencesTag.forEach(key, entry -> {
            Identifier structureId = Identifier.tryParse(key);
            if (structureId == null) {
                LOGGER.warn("Found reference to a structure with invalid id '{}' in chunk {}, discarding", key, pos);
                return;
            }
            Optional<? extends Holder<Structure>> structureType = structuresRegistry.get(ResourceKey.create(Registries.STRUCTURE, structureId));
            if (structureType.isEmpty()) {
                LOGGER.warn("Found reference to an unknown structure '{}' in chunk {}, discarding", structureId, pos);
                return;
            }
            Optional<long[]> longArray = entry.asLongArray();
            if (longArray.isEmpty()) {
                return;
            }
            outmap.put((Structure) ((Holder) structureType.get()).value(), new LongOpenHashSet(Arrays.stream(longArray.get()).filter(chunkLongPos -> {
                ChunkPos refPos = ChunkPos.unpack(chunkLongPos);
                if (refPos.getChessboardDistance(pos) > 8) {
                    LOGGER.warn("Found invalid structure reference [ {} @ {} ] for chunk {}.", new Object[]{structureId, refPos, pos});
                    return false;
                }
                return true;
            }).toArray()));
        });
        return outmap;
    }

    private static ListTag packOffsets(final ShortList[] sections) {
        ListTag listTag = new ListTag();
        for (ShortList offsetList : sections) {
            ListTag offsetsTag = new ListTag();
            if (offsetList != null) {
                for (int i = 0; i < offsetList.size(); i++) {
                    offsetsTag.add(ShortTag.valueOf(offsetList.getShort(i)));
                }
            }
            listTag.add(offsetsTag);
        }
        return listTag;
    }

    public static CompletableFuture<StructureData> scanStructures(final ChunkStructureScanner scanner, final ChunkPos pos) {
        CollectFields collectFields = new CollectFields(new FieldSelector(IntTag.TYPE, SharedConstants.DATA_VERSION_TAG), new FieldSelector("Level", "Structures", CompoundTag.TYPE, "Starts"), new FieldSelector(STRUCTURES_TAG, CompoundTag.TYPE, STRUCTURE_STARTS_TAG), new FieldSelector(StringTag.TYPE, "status"), new FieldSelector(StringTag.TYPE, "Status"), new FieldSelector("Level", StringTag.TYPE, "Status"));
        return scanner.storageAccess().scanChunk(pos, collectFields).thenApplyAsync(r7 -> {
            Tag result = collectFields.getResult();
            if (!(result instanceof CompoundTag)) {
                return null;
            }
            CompoundTag chunkTag = (CompoundTag) result;
            int version = NbtUtils.getDataVersion(chunkTag);
            SimpleRegionStorage.injectDatafixingContext(chunkTag, ChunkMap.getChunkDataFixContextTag(scanner.dimension(), scanner.typeNameForDataFixer()));
            CompoundTag fixedChunkTag = DataFixTypes.CHUNK.updateToCurrentVersion(scanner.fixerUpper(), chunkTag, version);
            ChunkStatus status = (ChunkStatus) fixedChunkTag.read("status", ChunkStatus.CODEC).orElse(ChunkStatus.EMPTY);
            Optional<CompoundTag> structuresTag = fixedChunkTag.getCompound(STRUCTURES_TAG);
            if (status.isOrBefore(ChunkStatus.STRUCTURE_STARTS) || structuresTag.isEmpty()) {
                return null;
            }
            return new StructureData(scanner.registryAccess(), structuresTag.get());
        }, (Executor) Util.backgroundExecutor());
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/chunk/storage/SerializableChunkData$StructureData.class */
    public static final class StructureData extends Record {
        private final HolderGetter.Provider registryAccess;
        private final CompoundTag structuresTag;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.chunk.storage.SerializableChunkData.StructureData.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.chunk.storage.SerializableChunkData.StructureData.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.chunk.storage.SerializableChunkData.StructureData.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.chunk.storage.SerializableChunkData.StructureData.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.chunk.storage.SerializableChunkData.StructureData.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.chunk.storage.SerializableChunkData.StructureData.equals(java.lang.Object):boolean");
        }

        public StructureData(HolderGetter.Provider registryAccess, CompoundTag structuresTag) {
            this.registryAccess = registryAccess;
            this.structuresTag = structuresTag;
        }

        public HolderGetter.Provider registryAccess() {
            return this.registryAccess;
        }

        public CompoundTag structuresTag() {
            return this.structuresTag;
        }

        public Object2IntMap<Structure> parseStructureStartsWithReferenceCount() {
            Optional<CompoundTag> maybeStartsTag = this.structuresTag.getCompound(SerializableChunkData.STRUCTURE_STARTS_TAG);
            if (maybeStartsTag.isEmpty()) {
                return null;
            }
            CompoundTag startsTag = maybeStartsTag.get();
            if (startsTag.isEmpty()) {
                return Object2IntMaps.emptyMap();
            }
            Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();
            HolderGetter<Structure> structuresRegistry = this.registryAccess.lookupOrThrow(Registries.STRUCTURE);
            startsTag.forEach(key, tag -> {
                Holder<Structure> foundFeature;
                Identifier id = Identifier.tryParse(key);
                if (id == null || (foundFeature = (Holder) structuresRegistry.get(ResourceKey.create(Registries.STRUCTURE, id)).orElse(null)) == null) {
                    return;
                }
                tag.asCompound().ifPresent(structureData -> {
                    int referenceCount = structureData.getIntOr("references", 0);
                    object2IntOpenHashMap.put((Structure) foundFeature.value(), referenceCount);
                });
            });
            return object2IntOpenHashMap;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/chunk/storage/SerializableChunkData$ChunkReadException.class */
    public static class ChunkReadException extends NbtException {
        public ChunkReadException(final String message) {
            super(message);
        }
    }
}
