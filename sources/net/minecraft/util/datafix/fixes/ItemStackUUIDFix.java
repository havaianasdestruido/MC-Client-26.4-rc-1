package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ItemStackUUIDFix.class */
public class ItemStackUUIDFix extends AbstractUUIDFix {
    public ItemStackUUIDFix(final Schema outputSchema) {
        super(outputSchema, References.ITEM_STACK);
    }

    public TypeRewriteRule makeRule() {
        OpticFinder<Pair<String, String>> idF = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        return fixTypeEverywhereTyped("ItemStackUUIDFix", getInputSchema().getType(this.typeReference), input -> {
            OpticFinder<?> itemTagFinder = input.getType().findField("tag");
            return input.updateTyped(itemTagFinder, typedTag -> {
                return typedTag.update(DSL.remainderFinder(), tag -> {
                    Dynamic tag = updateAttributeModifiers(tag);
                    if (((Boolean) input.getOptional(idF).map(idPair -> {
                        return Boolean.valueOf("minecraft:player_head".equals(idPair.getSecond()));
                    }).orElse(false)).booleanValue()) {
                        tag = updateSkullOwner(tag);
                    }
                    return tag;
                });
            });
        });
    }

    private Dynamic<?> updateAttributeModifiers(final Dynamic<?> tag) {
        return tag.update("AttributeModifiers", modifiers -> {
            return tag.createList(modifiers.asStream().map(modifier -> {
                return replaceUUIDLeastMost(modifier, Entity.TAG_UUID, Entity.TAG_UUID).orElse(modifier);
            }));
        });
    }

    private Dynamic<?> updateSkullOwner(final Dynamic<?> tag) {
        return tag.update("SkullOwner", skullOwner -> {
            return replaceUUIDString(skullOwner, "Id", "Id").orElse(skullOwner);
        });
    }
}
