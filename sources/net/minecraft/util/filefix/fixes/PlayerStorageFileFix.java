package net.minecraft.util.filefix.fixes;

import com.mojang.datafixers.schemas.Schema;
import net.minecraft.util.filefix.FileFix;
import net.minecraft.util.filefix.operations.FileFixOperations;

/* loaded from: client (1).jar:net/minecraft/util/filefix/fixes/PlayerStorageFileFix.class */
public class PlayerStorageFileFix extends FileFix {
    public PlayerStorageFileFix(final Schema schema) {
        super(schema);
    }

    @Override // net.minecraft.util.filefix.FileFix
    public void makeFixer() {
        addFileFixOperation(FileFixOperations.move("advancements", "players/advancements"));
        addFileFixOperation(FileFixOperations.move("playerdata", "players/data"));
        addFileFixOperation(FileFixOperations.move("stats", "players/stats"));
    }
}
