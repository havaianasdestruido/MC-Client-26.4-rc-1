package net.minecraft.util.filefix.access;

import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.filefix.access.CompressedNbt;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;

/* loaded from: client (1).jar:net/minecraft/util/filefix/access/FileResourceTypes.class */
public class FileResourceTypes {
    public static final FileResourceType<LevelDat> LEVEL_DAT = new FileResourceType<>(LevelDat::new);
    public static final FileResourceType<PlayerData> PLAYER_DATA = new FileResourceType<>(PlayerData::new);

    public static FileResourceType<SavedDataNbt> savedData(final DSL.TypeReference type) {
        return savedData(type, CompressedNbt.MissingSeverity.NEUTRAL);
    }

    public static FileResourceType<SavedDataNbt> savedData(final DSL.TypeReference type, final CompressedNbt.MissingSeverity missingSeverity) {
        return new FileResourceType<>(path, dataVersion -> {
            return new SavedDataNbt(type, path, dataVersion, missingSeverity);
        });
    }

    public static FileResourceType<ChunkNbt> chunk(final DataFixTypes type, final RegionStorageInfo info) {
        return new FileResourceType<>(path, dataVersion -> {
            return new ChunkNbt(info, path, type, dataVersion);
        });
    }
}
