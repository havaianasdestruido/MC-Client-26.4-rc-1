package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.function.Function;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkRenamesFix.class */
public class ChunkRenamesFix extends DataFix {
    public ChunkRenamesFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> chunkType = getInputSchema().getType(References.CHUNK);
        OpticFinder<?> levelFinder = chunkType.findField("Level");
        OpticFinder<?> structureFinder = levelFinder.type().findField("Structures");
        Type<?> newChunkType = getOutputSchema().getType(References.CHUNK);
        Type<?> newStructuresType = newChunkType.findFieldType("structures");
        return fixTypeEverywhereTyped("Chunk Renames; purge Level-tag", chunkType, newChunkType, chunk -> {
            Typed<?> level = chunk.getTyped(levelFinder);
            Typed<?> chunkTyped = appendChunkName(level);
            return renameField(renameField(renameField(renameField(renameField(chunkTyped.set(DSL.remainderFinder(), mergeRemainders(chunk, (Dynamic) level.get(DSL.remainderFinder()))), "TileEntities", "block_entities"), "TileTicks", "block_ticks"), "Entities", StructureTemplate.ENTITIES_TAG), "Sections", SerializableChunkData.SECTIONS_TAG).updateTyped(structureFinder, newStructuresType, structure -> {
                return renameField(structure, "Starts", "starts");
            }), "Structures", "structures").update(DSL.remainderFinder(), remainder -> {
                return remainder.remove("Level");
            });
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Typed<?> renameField(final Typed<?> input, final String oldName, final String newName) {
        return renameFieldHelper(input, oldName, newName, input.getType().findFieldType(oldName)).update(DSL.remainderFinder(), tag -> {
            return tag.remove(oldName);
        });
    }

    private static <A> Typed<?> renameFieldHelper(final Typed<?> input, final String oldName, final String newName, final Type<A> fieldType) {
        Type<Either<A, Unit>> oldType = DSL.optional(DSL.field(oldName, fieldType));
        Type<Either<A, Unit>> newType = DSL.optional(DSL.field(newName, fieldType));
        return input.update(oldType.finder(), newType, Function.identity());
    }

    private static <A> Typed<Pair<String, A>> appendChunkName(final Typed<A> input) {
        return new Typed<>(DSL.named("chunk", input.getType()), input.getOps(), Pair.of("chunk", input.getValue()));
    }

    private static <T> Dynamic<T> mergeRemainders(final Typed<?> chunk, final Dynamic<T> levelRemainder) {
        DynamicOps<T> ops = levelRemainder.getOps();
        Dynamic<T> chunkRemainder = ((Dynamic) chunk.get(DSL.remainderFinder())).convert(ops);
        DataResult<T> toMap = ops.getMap(levelRemainder.getValue()).flatMap(map -> {
            return ops.mergeToMap(chunkRemainder.getValue(), map);
        });
        return (Dynamic) toMap.result().map(v -> {
            return new Dynamic(ops, v);
        }).orElse(levelRemainder);
    }
}
