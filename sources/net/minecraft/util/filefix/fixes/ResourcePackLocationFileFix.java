package net.minecraft.util.filefix.fixes;

import com.mojang.datafixers.schemas.Schema;
import net.minecraft.util.filefix.FileFix;
import net.minecraft.util.filefix.operations.FileFixOperations;

/* loaded from: client (1).jar:net/minecraft/util/filefix/fixes/ResourcePackLocationFileFix.class */
public class ResourcePackLocationFileFix extends FileFix {
    public ResourcePackLocationFileFix(final Schema schema) {
        super(schema);
    }

    @Override // net.minecraft.util.filefix.FileFix
    public void makeFixer() {
        addFileFixOperation(FileFixOperations.move("resources.zip", "resourcepacks/resources.zip"));
    }
}
