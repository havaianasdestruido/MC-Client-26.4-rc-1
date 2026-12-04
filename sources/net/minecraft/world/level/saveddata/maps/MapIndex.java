package net.minecraft.world.level.saveddata.maps;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/* loaded from: client (1).jar:net/minecraft/world/level/saveddata/maps/MapIndex.class */
public class MapIndex extends SavedData {
    private static final int NO_MAP_ID = -1;
    public static final Codec<MapIndex> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(Codec.INT.optionalFieldOf("map", -1).forGetter(m -> {
            return Integer.valueOf(m.lastMapId);
        })).apply(i, (v1) -> {
            return new MapIndex(v1);
        });
    });
    public static final SavedDataType<MapIndex> TYPE = new SavedDataType<>(Identifier.withDefaultNamespace("maps/last_id"), MapIndex::new, CODEC, DataFixTypes.SAVED_DATA_MAP_INDEX);
    private int lastMapId;

    public MapIndex() {
        this(-1);
    }

    public MapIndex(final int lastMapId) {
        this.lastMapId = lastMapId;
    }

    public MapId getNextMapId() {
        int i = this.lastMapId + 1;
        this.lastMapId = i;
        MapId id = new MapId(i);
        setDirty();
        return id;
    }
}
