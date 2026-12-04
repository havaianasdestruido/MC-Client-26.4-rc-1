package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EmptyItemInVillagerTradeFix.class */
public class EmptyItemInVillagerTradeFix extends DataFix {
    public EmptyItemInVillagerTradeFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public TypeRewriteRule makeRule() {
        Type<?> tradeType = getInputSchema().getType(References.VILLAGER_TRADE);
        return writeFixAndRead("EmptyItemInVillagerTradeFix", tradeType, tradeType, input -> {
            Dynamic<?> buyB = input.get("buyB").orElseEmptyMap();
            String id = NamespacedSchema.ensureNamespaced(buyB.get("id").asString(JigsawBlockEntity.DEFAULT_FINAL_STATE));
            int count = buyB.get(ItemInstance.FIELD_COUNT).asInt(0);
            if (id.equals(JigsawBlockEntity.DEFAULT_FINAL_STATE) || count == 0) {
                return input.remove("buyB");
            }
            return input;
        });
    }
}
