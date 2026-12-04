package net.minecraft.world.level.biome;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FeatureTags;
import net.minecraft.util.Util;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/biome/BiomeGenerationSettings.class */
public class BiomeGenerationSettings {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final BiomeGenerationSettings EMPTY = new BiomeGenerationSettings(HolderSet.empty(), List.of());
    public static final MapCodec<BiomeGenerationSettings> CODEC = RecordCodecBuilder.mapCodec(i -> {
        Codec<HolderSet<WorldCarver>> codec = WorldCarver.LIST_CODEC;
        Logger logger = LOGGER;
        Objects.requireNonNull(logger);
        RecordCodecBuilder forGetter = codec.promotePartial(Util.prefix("Carver: ", this::error)).fieldOf("carvers").forGetter(b -> {
            return b.carvers;
        });
        Codec<List<HolderSet<PlacedFeature>>> codec2 = PlacedFeature.LIST_OF_LISTS_CODEC;
        Logger logger2 = LOGGER;
        Objects.requireNonNull(logger2);
        return i.group(forGetter, codec2.promotePartial(Util.prefix("Features: ", this::error)).fieldOf("features").forGetter(b2 -> {
            return b2.features;
        })).apply(i, BiomeGenerationSettings::new);
    });
    private final HolderSet<WorldCarver> carvers;
    private final List<HolderSet<PlacedFeature>> features;
    private final Supplier<List<Feature>> boneMealFeatures;
    private final Supplier<Set<PlacedFeature>> featureSet;

    private BiomeGenerationSettings(final HolderSet<WorldCarver> carvers, final List<HolderSet<PlacedFeature>> features) {
        this.carvers = carvers;
        this.features = features;
        this.boneMealFeatures = Suppliers.memoize(() -> {
            return (List) features.stream().flatMap((v0) -> {
                return v0.stream();
            }).flatMap(feature -> {
                return ((PlacedFeature) feature.value()).getFeatures();
            }).filter(feature2 -> {
                return feature2.is(FeatureTags.CAN_SPAWN_FROM_BONE_MEAL);
            }).map((v0) -> {
                return v0.value();
            }).collect(ImmutableList.toImmutableList());
        });
        this.featureSet = Suppliers.memoize(() -> {
            return (Set) features.stream().flatMap((v0) -> {
                return v0.stream();
            }).map((v0) -> {
                return v0.value();
            }).collect(Collectors.toSet());
        });
    }

    public Iterable<Holder<WorldCarver>> getCarvers() {
        return this.carvers;
    }

    public List<Feature> getBoneMealFeatures() {
        return this.boneMealFeatures.get();
    }

    public List<HolderSet<PlacedFeature>> features() {
        return this.features;
    }

    public boolean hasFeature(final PlacedFeature feature) {
        return this.featureSet.get().contains(feature);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/biome/BiomeGenerationSettings$PlainBuilder.class */
    public static class PlainBuilder {
        private final List<Holder<WorldCarver>> carvers = new ArrayList();
        private final List<List<Holder<PlacedFeature>>> features = new ArrayList();

        public PlainBuilder addFeature(final GenerationStep.Decoration step, final Holder<PlacedFeature> feature) {
            return addFeature(step.ordinal(), feature);
        }

        public PlainBuilder addFeature(final int index, final Holder<PlacedFeature> feature) {
            addFeatureStepsUpTo(index);
            this.features.get(index).add(feature);
            return this;
        }

        public PlainBuilder addCarver(final Holder<WorldCarver> carver) {
            this.carvers.add(carver);
            return this;
        }

        private void addFeatureStepsUpTo(final int index) {
            while (this.features.size() <= index) {
                this.features.add(new ArrayList());
            }
        }

        public BiomeGenerationSettings build() {
            return new BiomeGenerationSettings(HolderSet.direct(this.carvers), (List) this.features.stream().map(HolderSet::direct).collect(ImmutableList.toImmutableList()));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/biome/BiomeGenerationSettings$Builder.class */
    public static class Builder extends PlainBuilder {
        private final HolderGetter<PlacedFeature> placedFeatures;
        private final HolderGetter<WorldCarver> worldCarvers;

        public Builder(final HolderGetter<PlacedFeature> placedFeatures, final HolderGetter<WorldCarver> worldCarvers) {
            this.placedFeatures = placedFeatures;
            this.worldCarvers = worldCarvers;
        }

        public Builder addFeature(final GenerationStep.Decoration step, final ResourceKey<PlacedFeature> feature) {
            addFeature(step.ordinal(), this.placedFeatures.getOrThrow(feature));
            return this;
        }

        public Builder addCarver(final ResourceKey<WorldCarver> carver) {
            addCarver(this.worldCarvers.getOrThrow(carver));
            return this;
        }
    }
}
