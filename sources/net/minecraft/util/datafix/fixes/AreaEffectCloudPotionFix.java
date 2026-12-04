package net.minecraft.util.datafix.fixes;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/AreaEffectCloudPotionFix.class */
public class AreaEffectCloudPotionFix extends NamedEntityFix {
    public AreaEffectCloudPotionFix(final Schema outputSchema) {
        super(outputSchema, false, "AreaEffectCloudPotionFix", References.ENTITY, "minecraft:area_effect_cloud");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), this::fix);
    }

    private <T> Dynamic<T> fix(Dynamic<T> entity) {
        Optional<Dynamic<T>> color = entity.get(DefaultVertexFormat.COLOR_SEMANTIC_NAME).result();
        Optional<Dynamic<T>> effects = entity.get("effects").result();
        Optional<Dynamic<T>> potion = entity.get("Potion").result();
        Dynamic<T> entity2 = entity.remove(DefaultVertexFormat.COLOR_SEMANTIC_NAME).remove("effects").remove("Potion");
        if (color.isEmpty() && effects.isEmpty() && potion.isEmpty()) {
            return entity2;
        }
        Dynamic<T> potionContents = entity2.emptyMap();
        if (color.isPresent()) {
            potionContents = potionContents.set("custom_color", color.get());
        }
        if (effects.isPresent()) {
            potionContents = potionContents.set("custom_effects", effects.get());
        }
        if (potion.isPresent()) {
            potionContents = potionContents.set("potion", potion.get());
        }
        return entity2.set("potion_contents", potionContents);
    }
}
