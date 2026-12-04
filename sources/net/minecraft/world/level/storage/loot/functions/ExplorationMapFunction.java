package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/ExplorationMapFunction.class */
public class ExplorationMapFunction extends LootItemConditionalFunction.ContextUser {
    public static final byte DEFAULT_ZOOM = 2;
    public static final int DEFAULT_SEARCH_RADIUS = 50;
    public static final boolean DEFAULT_SKIP_EXISTING = true;
    private final HolderSet<Structure> destination;
    private final Holder<MapDecorationType> mapDecoration;
    private final byte zoom;
    private final int searchRadius;
    private final boolean skipKnownStructures;
    public static final Holder<MapDecorationType> DEFAULT_DECORATION = MapDecorationTypes.WOODLAND_MANSION;
    public static final MapCodec<ExplorationMapFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(RegistryCodecs.holderSet(Registries.STRUCTURE).fieldOf("destination").forGetter(f -> {
            return f.destination;
        }), MapDecorationType.CODEC.optionalFieldOf("decoration", DEFAULT_DECORATION).forGetter(f2 -> {
            return f2.mapDecoration;
        }), Codec.BYTE.optionalFieldOf("zoom", (byte) 2).forGetter(f3 -> {
            return Byte.valueOf(f3.zoom);
        }), Codec.INT.optionalFieldOf("search_radius", 50).forGetter(f4 -> {
            return Integer.valueOf(f4.searchRadius);
        }), Codec.BOOL.optionalFieldOf("skip_existing_chunks", true).forGetter(f5 -> {
            return Boolean.valueOf(f5.skipKnownStructures);
        }))).apply(i, (v1, v2, v3, v4, v5, v6) -> {
            return new ExplorationMapFunction(v1, v2, v3, v4, v5, v6);
        });
    });

    private ExplorationMapFunction(final Optional<Holder<LootItemCondition>> condition, final HolderSet<Structure> destination, final Holder<MapDecorationType> mapDecoration, final byte zoom, final int searchRadius, final boolean skipKnownStructures) {
        super(condition);
        this.destination = destination;
        this.mapDecoration = mapDecoration;
        this.zoom = zoom;
        this.searchRadius = searchRadius;
        this.skipKnownStructures = skipKnownStructures;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.ContextUser, net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<ExplorationMapFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.LootContextUser
    public Set<ContextKey<?>> getRequiredParams() {
        return Set.of(LootContextParams.ORIGIN);
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        if (itemStack.isEmpty()) {
            return itemStack;
        }
        Vec3 lootPos = (Vec3) context.getOptional(LootContextParams.ORIGIN);
        if (lootPos == null) {
            return itemStack;
        }
        ServerLevel level = context.getLevel();
        BlockPos lootBlockPos = BlockPos.containing(lootPos);
        if (this.skipKnownStructures) {
            claimStructureAt(level, lootBlockPos);
        }
        BlockPos nearestMapStructure = level.findNearestMapStructure(this.destination, lootBlockPos, this.searchRadius, this.skipKnownStructures);
        if (nearestMapStructure == null) {
            return itemStack;
        }
        MapItem.applyNewSavedData(level, itemStack, nearestMapStructure.getX(), nearestMapStructure.getZ(), this.zoom, true, true);
        MapItem.renderBiomePreviewMap(level, itemStack);
        MapItemSavedData.addTargetDecoration(itemStack, nearestMapStructure, "+", this.mapDecoration);
        return itemStack;
    }

    private void claimStructureAt(final ServerLevel level, final BlockPos pos) {
        StructureManager structureManager = level.structureManager();
        StructureStart start = structureManager.getStructureAt(pos, this.destination);
        if (start != null && start.canBeReferenced()) {
            structureManager.addReference(start);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/ExplorationMapFunction$Builder.class */
    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final HolderSet<Structure> destination;
        private Holder<MapDecorationType> mapDecoration = ExplorationMapFunction.DEFAULT_DECORATION;
        private byte zoom = 2;
        private int searchRadius = 50;
        private boolean skipKnownStructures = true;

        public Builder(final HolderSet<Structure> destination) {
            this.destination = destination;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.Builder
        public Builder getThis() {
            return this;
        }

        public Builder setMapDecoration(final Holder<MapDecorationType> mapDecoration) {
            this.mapDecoration = mapDecoration;
            return this;
        }

        public Builder setZoom(final byte zoom) {
            this.zoom = zoom;
            return this;
        }

        public Builder setSearchRadius(final int searchRadius) {
            this.searchRadius = searchRadius;
            return this;
        }

        public Builder setSkipKnownStructures(final boolean skipKnownStructures) {
            this.skipKnownStructures = skipKnownStructures;
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder
        public LootItemFunction build() {
            return new ExplorationMapFunction(getCondition(), this.destination, this.mapDecoration, this.zoom, this.searchRadius, this.skipKnownStructures);
        }
    }

    public static Builder makeExplorationMap(final HolderSet<Structure> destination) {
        return new Builder(destination);
    }
}
