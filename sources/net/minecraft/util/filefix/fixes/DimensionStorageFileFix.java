package net.minecraft.util.filefix.fixes;

import com.mojang.datafixers.schemas.Schema;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.filefix.FileFix;
import net.minecraft.util.filefix.access.FileRelation;
import net.minecraft.util.filefix.operations.FileFixOperations;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/util/filefix/fixes/DimensionStorageFileFix.class */
public class DimensionStorageFileFix extends FileFix {
    public DimensionStorageFileFix(final Schema schema) {
        super(schema);
    }

    @Override // net.minecraft.util.filefix.FileFix
    public void makeFixer() {
        addFileFixOperation(FileFixOperations.applyInFolders(FileRelation.DIMENSIONS_DATA, List.of(FileFixOperations.move("chunks.dat", "minecraft/chunk_tickets.dat"), FileFixOperations.move("raids.dat", "minecraft/raids.dat"), FileFixOperations.move("world_border.dat", "minecraft/world_border.dat"))));
        addFileFixOperation(FileFixOperations.groupMove(Map.of("data", "dimensions/minecraft/overworld/data/minecraft", "DIM-1/data", "dimensions/minecraft/the_nether/data/minecraft", "DIM1/data", "dimensions/minecraft/the_end/data/minecraft"), List.of(FileFixOperations.move("chunks.dat", "chunk_tickets.dat"), FileFixOperations.moveSimple("raids.dat"), FileFixOperations.move("raids_end.dat", "raids.dat"), FileFixOperations.moveSimple("world_border.dat"))));
        addFileFixOperation(FileFixOperations.delete("DIM1/data"));
        addFileFixOperation(FileFixOperations.delete("DIM-1/data"));
        addFileFixOperation(FileFixOperations.applyInFolders(FileRelation.DATA, List.of(FileFixOperations.move("scoreboard.dat", "minecraft/scoreboard.dat"), FileFixOperations.move("stopwatches.dat", "minecraft/stopwatches.dat"), FileFixOperations.moveRegex("command_storage_([a-z0-9_.-]+)\\.dat", "$1/command_storage\\.dat"), FileFixOperations.move("idcounts.dat", "minecraft/maps/last_id.dat"), FileFixOperations.moveRegex("map_(\\d+)\\.dat", "minecraft/maps/$1\\.dat"), FileFixOperations.move("random_sequences.dat", "minecraft/random_sequences.dat"))));
        addFileFixOperation(FileFixOperations.groupMove(Map.of(LocalTime.ROOT_LOCALE, "dimensions/minecraft/overworld", "DIM-1", "dimensions/minecraft/the_nether", "DIM1", "dimensions/minecraft/the_end"), List.of(FileFixOperations.moveSimple("region"), FileFixOperations.moveSimple(StructureTemplate.ENTITIES_TAG), FileFixOperations.moveSimple("poi"))));
        addFileFixOperation(FileFixOperations.delete("DIM-1"));
        addFileFixOperation(FileFixOperations.delete("DIM1"));
    }
}
