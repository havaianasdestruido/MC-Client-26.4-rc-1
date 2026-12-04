package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/HeightmapRenamingFix.class */
public class HeightmapRenamingFix extends DataFix {
    public HeightmapRenamingFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> inputType = getInputSchema().getType(References.CHUNK);
        OpticFinder<?> levelF = inputType.findField("Level");
        return fixTypeEverywhereTyped("HeightmapRenamingFix", inputType, input -> {
            return input.updateTyped(levelF, level -> {
                return level.update(DSL.remainderFinder(), this::fix);
            });
        });
    }

    private Dynamic<?> fix(final Dynamic<?> tag) {
        Optional<? extends Dynamic<?>> heightmaps = tag.get(SerializableChunkData.HEIGHTMAPS_TAG).result();
        if (heightmaps.isEmpty()) {
            return tag;
        }
        Dynamic<?> heightmapsTag = heightmaps.get();
        Optional<? extends Dynamic<?>> liquid = heightmapsTag.get("LIQUID").result();
        if (liquid.isPresent()) {
            heightmapsTag = heightmapsTag.remove("LIQUID").set("WORLD_SURFACE_WG", (Dynamic) liquid.get());
        }
        Optional<? extends Dynamic<?>> solid = heightmapsTag.get("SOLID").result();
        if (solid.isPresent()) {
            heightmapsTag = heightmapsTag.remove("SOLID").set("OCEAN_FLOOR_WG", (Dynamic) solid.get()).set("OCEAN_FLOOR", (Dynamic) solid.get());
        }
        Optional<? extends Dynamic<?>> light = heightmapsTag.get("LIGHT").result();
        if (light.isPresent()) {
            heightmapsTag = heightmapsTag.remove("LIGHT").set("LIGHT_BLOCKING", (Dynamic) light.get());
        }
        Optional<? extends Dynamic<?>> rain = heightmapsTag.get("RAIN").result();
        if (rain.isPresent()) {
            heightmapsTag = heightmapsTag.remove("RAIN").set("MOTION_BLOCKING", (Dynamic) rain.get()).set("MOTION_BLOCKING_NO_LEAVES", (Dynamic) rain.get());
        }
        return tag.set(SerializableChunkData.HEIGHTMAPS_TAG, heightmapsTag);
    }
}
