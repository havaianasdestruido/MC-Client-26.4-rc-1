package net.minecraft.util.datafix.fixes;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/TippedArrowPotionToItemFix.class */
public class TippedArrowPotionToItemFix extends NamedEntityWriteReadFix {
    public TippedArrowPotionToItemFix(final Schema outputSchema) {
        super(outputSchema, false, "TippedArrowPotionToItemFix", References.ENTITY, "minecraft:arrow");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityWriteReadFix
    protected <T> Dynamic<T> fix(final Dynamic<T> input) {
        Optional<Dynamic<T>> potion = input.get("Potion").result();
        Optional<Dynamic<T>> customPotionEffects = input.get("custom_potion_effects").result();
        Optional<Dynamic<T>> color = input.get(DefaultVertexFormat.COLOR_SEMANTIC_NAME).result();
        if (potion.isEmpty() && customPotionEffects.isEmpty() && color.isEmpty()) {
            return input;
        }
        return input.remove("Potion").remove("custom_potion_effects").remove(DefaultVertexFormat.COLOR_SEMANTIC_NAME).update(DecoratedPotBlockEntity.TAG_ITEM, itemStack -> {
            Dynamic<?> tag = itemStack.get("tag").orElseEmptyMap();
            if (potion.isPresent()) {
                tag = tag.set("Potion", (Dynamic) potion.get());
            }
            if (customPotionEffects.isPresent()) {
                tag = tag.set("custom_potion_effects", (Dynamic) customPotionEffects.get());
            }
            if (color.isPresent()) {
                tag = tag.set("CustomPotionColor", (Dynamic) color.get());
            }
            return itemStack.set("tag", tag);
        });
    }
}
