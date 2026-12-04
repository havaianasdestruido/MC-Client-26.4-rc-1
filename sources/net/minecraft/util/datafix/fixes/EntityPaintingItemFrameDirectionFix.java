package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityPaintingItemFrameDirectionFix.class */
public class EntityPaintingItemFrameDirectionFix extends DataFix {
    private static final int[][] DIRECTIONS = {new int[]{0, 0, 1}, new int[]{-1, 0, 0}, new int[]{0, 0, -1}, new int[]{1, 0, 0}};

    public EntityPaintingItemFrameDirectionFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    private Dynamic<?> doFix(Dynamic<?> input, final boolean isPainting, final boolean isItemFrame) {
        int direction;
        Dynamic<?> input2;
        if ((isPainting || isItemFrame) && input.get("Facing").asNumber().result().isEmpty()) {
            if (input.get("Direction").asNumber().result().isPresent()) {
                direction = input.get("Direction").asByte((byte) 0) % DIRECTIONS.length;
                int[] steps = DIRECTIONS[direction];
                Dynamic<?> input3 = input.set("TileX", input.createInt(input.get("TileX").asInt(0) + steps[0]));
                Dynamic<?> input4 = input3.set("TileY", input3.createInt(input3.get("TileY").asInt(0) + steps[1]));
                input2 = input4.set("TileZ", input4.createInt(input4.get("TileZ").asInt(0) + steps[2])).remove("Direction");
                if (isItemFrame && input2.get("ItemRotation").asNumber().result().isPresent()) {
                    input2 = input2.set("ItemRotation", input2.createByte((byte) (input2.get("ItemRotation").asByte((byte) 0) * 2)));
                }
            } else {
                direction = input.get("Dir").asByte((byte) 0) % DIRECTIONS.length;
                input2 = input.remove("Dir");
            }
            input = input2.set("Facing", input2.createByte((byte) direction));
        }
        return input;
    }

    public TypeRewriteRule makeRule() {
        Type<?> paintingType = getInputSchema().getChoiceType(References.ENTITY, "Painting");
        OpticFinder<?> paintingF = DSL.namedChoice("Painting", paintingType);
        Type<?> itemFrameType = getInputSchema().getChoiceType(References.ENTITY, "ItemFrame");
        OpticFinder<?> itemFrameF = DSL.namedChoice("ItemFrame", itemFrameType);
        Type<?> entityType = getInputSchema().getType(References.ENTITY);
        TypeRewriteRule paintingRule = fixTypeEverywhereTyped("EntityPaintingFix", entityType, input -> {
            return input.updateTyped(paintingF, paintingType, entity -> {
                return entity.update(DSL.remainderFinder(), tag -> {
                    return doFix(tag, true, false);
                });
            });
        });
        TypeRewriteRule itemFrameRule = fixTypeEverywhereTyped("EntityItemFrameFix", entityType, input2 -> {
            return input2.updateTyped(itemFrameF, itemFrameType, entity -> {
                return entity.update(DSL.remainderFinder(), tag -> {
                    return doFix(tag, false, true);
                });
            });
        });
        return TypeRewriteRule.seq(paintingRule, itemFrameRule);
    }
}
