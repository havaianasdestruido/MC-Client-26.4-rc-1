package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityHorseSaddleFix.class */
public class EntityHorseSaddleFix extends NamedEntityFix {
    public EntityHorseSaddleFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "EntityHorseSaddleFix", References.ENTITY, "EntityHorse");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        OpticFinder<Pair<String, String>> idF = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        Type<?> itemStackType = getInputSchema().getTypeRaw(References.ITEM_STACK);
        OpticFinder<?> saddleF = DSL.fieldFinder("SaddleItem", itemStackType);
        Optional<? extends Typed<?>> saddle = entity.getOptionalTyped(saddleF);
        Dynamic<?> tag = (Dynamic) entity.get(DSL.remainderFinder());
        if (saddle.isEmpty() && tag.get("Saddle").asBoolean(false)) {
            Typed<?> newSaddle = (Typed) itemStackType.pointTyped(entity.getOps()).orElseThrow(IllegalStateException::new);
            Typed<?> newSaddle2 = newSaddle.set(idF, Pair.of(References.ITEM_NAME.typeName(), "minecraft:saddle"));
            Dynamic<?> saddleTag = tag.emptyMap();
            Dynamic<?> saddleTag2 = saddleTag.set("Count", saddleTag.createByte((byte) 1));
            Typed<?> newSaddle3 = newSaddle2.set(DSL.remainderFinder(), saddleTag2.set("Damage", saddleTag2.createShort((short) 0)));
            return entity.set(saddleF, newSaddle3).set(DSL.remainderFinder(), tag.remove("Saddle"));
        }
        return entity;
    }
}
