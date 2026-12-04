package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.BaseSpawner;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/MobSpawnerEntityIdentifiersFix.class */
public class MobSpawnerEntityIdentifiersFix extends DataFix {
    public MobSpawnerEntityIdentifiersFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    private Dynamic<?> fix(Dynamic<?> input) {
        if (!"MobSpawner".equals(input.get("id").asString(LocalTime.ROOT_LOCALE))) {
            return input;
        }
        Optional<String> entityId = input.get("EntityId").asString().result();
        if (entityId.isPresent()) {
            Dynamic<?> spawnData = (Dynamic) DataFixUtils.orElse(input.get(BaseSpawner.SPAWN_DATA_TAG).result(), input.emptyMap());
            input = input.set(BaseSpawner.SPAWN_DATA_TAG, spawnData.set("id", spawnData.createString(entityId.get().isEmpty() ? "Pig" : entityId.get()))).remove("EntityId");
        }
        Optional<? extends Stream<? extends Dynamic<?>>> spawnPotentials = input.get("SpawnPotentials").asStreamOpt().result();
        if (spawnPotentials.isPresent()) {
            input = input.set("SpawnPotentials", input.createList(((Stream) spawnPotentials.get()).map(spawnPotential -> {
                Optional<String> type = spawnPotential.get("Type").asString().result();
                if (type.isPresent()) {
                    Dynamic<?> spawnData2 = ((Dynamic) DataFixUtils.orElse(spawnPotential.get(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG).result(), spawnPotential.emptyMap())).set("id", spawnPotential.createString(type.get()));
                    return spawnPotential.set("Entity", spawnData2).remove("Type").remove(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG);
                }
                return spawnPotential;
            })));
        }
        return input;
    }

    public TypeRewriteRule makeRule() {
        Type<?> newType = getOutputSchema().getType(References.UNTAGGED_SPAWNER);
        return fixTypeEverywhereTyped("MobSpawnerEntityIdentifiersFix", getInputSchema().getType(References.UNTAGGED_SPAWNER), newType, input -> {
            Dynamic<?> tag = (Dynamic) input.get(DSL.remainderFinder());
            DataResult<? extends Pair<? extends Typed<?>, ?>> fixed = newType.readTyped(fix(tag.set("id", tag.createString("MobSpawner"))));
            if (fixed.result().isEmpty()) {
                return input;
            }
            return (Typed) ((Pair) fixed.result().get()).getFirst();
        });
    }
}
