package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/placement/ConcentricRingsStructurePlacement.class */
public class ConcentricRingsStructurePlacement extends AbstractSpreadingStructurePlacement {
    public static final MapCodec<ConcentricRingsStructurePlacement> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return codec(i).apply(i, (v1, v2, v3, v4, v5, v6, v7, v8, v9) -> {
            return new ConcentricRingsStructurePlacement(v1, v2, v3, v4, v5, v6, v7, v8, v9);
        });
    });
    private final int distance;
    private final int spread;
    private final int count;
    private final HolderSet<Biome> preferredBiomes;

    private static Products.P9<RecordCodecBuilder.Mu<ConcentricRingsStructurePlacement>, Vec3i, AbstractSpreadingStructurePlacement.FrequencyReductionMethod, Float, Integer, Optional<AbstractSpreadingStructurePlacement.ExclusionZone>, Integer, Integer, Integer, HolderSet<Biome>> codec(final RecordCodecBuilder.Instance<ConcentricRingsStructurePlacement> i) {
        Products.P5<RecordCodecBuilder.Mu<ConcentricRingsStructurePlacement>, Vec3i, AbstractSpreadingStructurePlacement.FrequencyReductionMethod, Float, Integer, Optional<AbstractSpreadingStructurePlacement.ExclusionZone>> placement = placementCodec(i);
        Products.P4<RecordCodecBuilder.Mu<ConcentricRingsStructurePlacement>, Integer, Integer, Integer, HolderSet<Biome>> rings = i.group(Codec.intRange(0, (int) LevelEvent.SOUND_WITHER_BOSS_SPAWN).fieldOf("distance").forGetter((v0) -> {
            return v0.distance();
        }), Codec.intRange(0, (int) LevelEvent.SOUND_WITHER_BOSS_SPAWN).fieldOf("spread").forGetter((v0) -> {
            return v0.spread();
        }), Codec.intRange(1, 4095).fieldOf(ItemInstance.FIELD_COUNT).forGetter((v0) -> {
            return v0.count();
        }), RegistryCodecs.holderSet(Registries.BIOME).fieldOf("preferred_biomes").forGetter((v0) -> {
            return v0.preferredBiomes();
        }));
        return new Products.P9<>(placement.t1(), placement.t2(), placement.t3(), placement.t4(), placement.t5(), rings.t1(), rings.t2(), rings.t3(), rings.t4());
    }

    public ConcentricRingsStructurePlacement(final Vec3i locateOffset, final AbstractSpreadingStructurePlacement.FrequencyReductionMethod frequencyReductionMethod, final float frequency, final int salt, final Optional<AbstractSpreadingStructurePlacement.ExclusionZone> exclusionZone, final int distance, final int spread, final int count, final HolderSet<Biome> preferredBiomes) {
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone);
        this.distance = distance;
        this.spread = spread;
        this.count = count;
        this.preferredBiomes = preferredBiomes;
    }

    public ConcentricRingsStructurePlacement(final int distance, final int spread, final int count, final HolderSet<Biome> preferredBiomes) {
        this(Vec3i.ZERO, AbstractSpreadingStructurePlacement.FrequencyReductionMethod.DEFAULT, 1.0f, 0, Optional.empty(), distance, spread, count, preferredBiomes);
    }

    public int distance() {
        return this.distance;
    }

    public int spread() {
        return this.spread;
    }

    public int count() {
        return this.count;
    }

    public HolderSet<Biome> preferredBiomes() {
        return this.preferredBiomes;
    }

    @Override // net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement
    protected boolean isPlacementChunk(final ChunkGeneratorStructureState generatorState, final int sourceX, final int sourceZ) {
        List<ChunkPos> positions = generatorState.getRingPositionsFor(this);
        if (positions == null) {
            return false;
        }
        return positions.contains(new ChunkPos(sourceX, sourceZ));
    }

    @Override // net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement, net.minecraft.world.level.levelgen.structure.placement.StructurePlacement
    public MapCodec<ConcentricRingsStructurePlacement> codec() {
        return CODEC;
    }
}
