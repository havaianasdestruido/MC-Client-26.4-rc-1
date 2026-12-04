package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/RemoveEmptyItemInBrushableBlockFix.class */
public class RemoveEmptyItemInBrushableBlockFix extends NamedEntityWriteReadFix {
    public RemoveEmptyItemInBrushableBlockFix(final Schema outputSchema) {
        super(outputSchema, false, "RemoveEmptyItemInSuspiciousBlockFix", References.BLOCK_ENTITY, "minecraft:brushable_block");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityWriteReadFix
    protected <T> Dynamic<T> fix(final Dynamic<T> input) {
        Optional<Dynamic<T>> item = input.get(DecoratedPotBlockEntity.TAG_ITEM).result();
        if (item.isPresent() && isEmptyStack(item.get())) {
            return input.remove(DecoratedPotBlockEntity.TAG_ITEM);
        }
        return input;
    }

    private static boolean isEmptyStack(final Dynamic<?> item) {
        String id = NamespacedSchema.ensureNamespaced(item.get("id").asString(JigsawBlockEntity.DEFAULT_FINAL_STATE));
        int count = item.get(ItemInstance.FIELD_COUNT).asInt(0);
        return id.equals(JigsawBlockEntity.DEFAULT_FINAL_STATE) || count == 0;
    }
}
