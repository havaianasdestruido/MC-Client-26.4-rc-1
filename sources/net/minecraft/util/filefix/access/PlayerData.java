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

/* loaded from: client (1).jar:net/minecraft/util/filefix/access/PlayerData.class */
public class PlayerData extends CompressedNbt {
    private final int targetVersion;

    public PlayerData(final Path path, final int targetVersion) {
        super(path, CompressedNbt.MissingSeverity.NEUTRAL);
        this.targetVersion = targetVersion;
    }

    @Override // net.minecraft.util.filefix.access.CompressedNbt
    public Optional<Dynamic<Tag>> read() throws IOException {
        return readFile().map(readData -> {
            int version = NbtUtils.getDataVersion(readData);
            return DataFixers.getDataFixer().update(References.PLAYER, readData, version, this.targetVersion);
        });
    }

    @Override // net.minecraft.util.filefix.access.CompressedNbt
    public <T> void write(final Dynamic<T> data) {
        Dynamic<T> withDataVersion = NbtUtils.addDataVersion(data, this.targetVersion);
        writeFile(withDataVersion);
    }
}
