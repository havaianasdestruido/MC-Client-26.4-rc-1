package net.minecraft.util.filefix.fixes;

import com.mojang.datafixers.schemas.Schema;
import java.util.List;
import net.minecraft.util.filefix.FileFix;
import net.minecraft.util.filefix.access.FileRelation;
import net.minecraft.util.filefix.operations.FileFixOperations;

/* loaded from: client (1).jar:net/minecraft/util/filefix/fixes/GeneratedStructuresRenameFileFix.class */
public class GeneratedStructuresRenameFileFix extends FileFix {
    public GeneratedStructuresRenameFileFix(final Schema schema) {
        super(schema);
    }

    @Override // net.minecraft.util.filefix.FileFix
    public void makeFixer() {
        addFileFixOperation(FileFixOperations.applyInFolders(FileRelation.GENERATED_NAMESPACES, List.of(FileFixOperations.move("structures", "structure"))));
    }
}
