package net.minecraft.util.filefix.access;

import com.mojang.serialization.Dynamic;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.filefix.access.CompressedNbt;
import net.minecraft.world.level.storage.LevelStorageSource;

/* loaded from: client (1).jar:net/minecraft/util/filefix/access/LevelDat.class */
public class LevelDat extends CompressedNbt {
    private final int targetVersion;

    public LevelDat(final Path path, final int targetVersion) {
        super(path, CompressedNbt.MissingSeverity.IMPORTANT);
        this.targetVersion = targetVersion;
    }

    @Override // net.minecraft.util.filefix.access.CompressedNbt
    public Optional<Dynamic<Tag>> read() throws IOException {
        return readFile().map(readData -> {
            Dynamic<Tag> content = readData.get(LevelStorageSource.TAG_DATA).orElseEmptyMap();
            int dataVersion = NbtUtils.getDataVersion(content);
            return DataFixers.getDataFixer().update(References.LEVEL, content, dataVersion, this.targetVersion);
        });
    }

    @Override // net.minecraft.util.filefix.access.CompressedNbt
    public <T> void write(final Dynamic<T> data) {
        writeFile(data.emptyMap().set(LevelStorageSource.TAG_DATA, NbtUtils.addDataVersion(data, this.targetVersion)));
    }
}
