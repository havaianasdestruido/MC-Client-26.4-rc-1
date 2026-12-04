package net.minecraft.util.filefix.access;

import com.mojang.datafixers.DSL;
import com.mojang.serialization.Dynamic;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.filefix.access.CompressedNbt;

/* loaded from: client (1).jar:net/minecraft/util/filefix/access/SavedDataNbt.class */
public class SavedDataNbt extends CompressedNbt {
    private final DSL.TypeReference type;
    private final int targetVersion;

    public SavedDataNbt(final DSL.TypeReference type, final Path path, final int targetVersion, final CompressedNbt.MissingSeverity missingSeverity) {
        super(path, missingSeverity);
        this.type = type;
        this.targetVersion = targetVersion;
    }

    @Override // net.minecraft.util.filefix.access.CompressedNbt
    public Optional<Dynamic<Tag>> read() throws IOException {
        return readFile().map(readData -> {
            int version = NbtUtils.getDataVersion(readData);
            return DataFixers.getDataFixer().update(this.type, readData, version, this.targetVersion).get("data").orElseEmptyMap();
        });
    }

    @Override // net.minecraft.util.filefix.access.CompressedNbt
    public <T> void write(final Dynamic<T> data) {
        Dynamic<T> dataTag = data.emptyMap().set("data", data);
        Dynamic<T> wrappedAndWithDataVersion = NbtUtils.addDataVersion(dataTag, this.targetVersion);
        writeFile(wrappedAndWithDataVersion);
    }
}
