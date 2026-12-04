package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/BlockEntityJukeboxFix.class */
public class BlockEntityJukeboxFix extends NamedEntityFix {
    public BlockEntityJukeboxFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "BlockEntityJukeboxFix", References.BLOCK_ENTITY, "minecraft:jukebox");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        Type<?> jukeboxType = getInputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:jukebox");
        Type<?> itemStackType = jukeboxType.findFieldType(JukeboxBlockEntity.SONG_ITEM_TAG_ID);
        OpticFinder<?> recordItemF = DSL.fieldFinder(JukeboxBlockEntity.SONG_ITEM_TAG_ID, itemStackType);
        Dynamic<?> tag = (Dynamic) entity.get(DSL.remainderFinder());
        int recordId = tag.get("Record").asInt(0);
        if (recordId > 0) {
            Dynamic<?> tag2 = tag.remove("Record");
            String id = ItemStackTheFlatteningFix.updateItem(ItemIdFix.getItem(recordId), 0);
            if (id != null) {
                Dynamic<?> itemTag = tag2.emptyMap();
                Dynamic<?> itemTag2 = itemTag.set("id", itemTag.createString(id));
                return entity.set(recordItemF, (Typed) ((Pair) itemStackType.readTyped(itemTag2.set("Count", itemTag2.createByte((byte) 1))).result().orElseThrow(() -> {
                    return new IllegalStateException("Could not create record item stack.");
                })).getFirst()).set(DSL.remainderFinder(), tag2);
            }
        }
        return entity;
    }
}
