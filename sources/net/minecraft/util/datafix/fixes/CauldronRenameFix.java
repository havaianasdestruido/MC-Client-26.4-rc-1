package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.nbt.NbtUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/CauldronRenameFix.class */
public class CauldronRenameFix extends DataFix {
    public CauldronRenameFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    private static Dynamic<?> fix(final Dynamic<?> tag) {
        Optional<String> name = tag.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString().result();
        if (name.equals(Optional.of("minecraft:cauldron"))) {
            Dynamic<?> properties = tag.get(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG).orElseEmptyMap();
            if (properties.get("level").asString("0").equals("0")) {
                return tag.remove(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG);
            }
            return tag.set(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, tag.createString("minecraft:water_cauldron"));
        }
        return tag;
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("cauldron_rename_fix", getInputSchema().getType(References.BLOCK_STATE), input -> {
            return input.update(DSL.remainderFinder(), CauldronRenameFix::fix);
        });
    }
}
