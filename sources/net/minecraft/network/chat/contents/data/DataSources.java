package net.minecraft.network.chat.contents.data;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.SpawnData;

/* loaded from: client (1).jar:net/minecraft/network/chat/contents/data/DataSources.class */
public class DataSources {
    private static final ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends DataSource>> ID_MAPPER = new ExtraCodecs.LateBoundIdMapper<>();
    public static final MapCodec<DataSource> CODEC = ComponentSerialization.createLegacyComponentMatcher(ID_MAPPER, (v0) -> {
        return v0.codec();
    }, "source");

    static {
        ID_MAPPER.put(SpawnData.ENTITY_TAG, EntityDataSource.MAP_CODEC);
        ID_MAPPER.put("block", BlockDataSource.MAP_CODEC);
        ID_MAPPER.put("storage", StorageDataSource.MAP_CODEC);
    }
}
