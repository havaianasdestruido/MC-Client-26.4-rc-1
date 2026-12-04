package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.item.ItemInstance;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/OminousBannerRarityFix.class */
public class OminousBannerRarityFix extends DataFix {
    public OminousBannerRarityFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public TypeRewriteRule makeRule() {
        Type<?> blockEntityType = getInputSchema().getType(References.BLOCK_ENTITY);
        Type<?> itemStackType = getInputSchema().getType(References.ITEM_STACK);
        TaggedChoice.TaggedChoiceType<?> blockEntityIdFinder = getInputSchema().findChoiceType(References.BLOCK_ENTITY);
        OpticFinder<Pair<String, String>> itemStackIdFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        OpticFinder<?> blockEntityComponentsFieldFinder = blockEntityType.findField(ItemInstance.FIELD_COMPONENTS);
        OpticFinder<?> itemStackComponentsFieldFinder = itemStackType.findField(ItemInstance.FIELD_COMPONENTS);
        OpticFinder<?> itemNameFinder = blockEntityComponentsFieldFinder.type().findField("minecraft:item_name");
        OpticFinder<Pair<String, String>> textComponentFinder = DSL.typeFinder(getInputSchema().getType(References.TEXT_COMPONENT));
        return TypeRewriteRule.seq(fixTypeEverywhereTyped("Ominous Banner block entity common rarity to uncommon rarity fix", blockEntityType, input -> {
            Object blockEntityId = ((Pair) input.get(blockEntityIdFinder.finder())).getFirst();
            return blockEntityId.equals("minecraft:banner") ? fix(input, blockEntityComponentsFieldFinder, itemNameFinder, textComponentFinder) : input;
        }), fixTypeEverywhereTyped("Ominous Banner item stack common rarity to uncommon rarity fix", itemStackType, input2 -> {
            String itemStackId = (String) input2.getOptional(itemStackIdFinder).map((v0) -> {
                return v0.getSecond();
            }).orElse(LocalTime.ROOT_LOCALE);
            return itemStackId.equals("minecraft:white_banner") ? fix(input2, itemStackComponentsFieldFinder, itemNameFinder, textComponentFinder) : input2;
        }));
    }

    private Typed<?> fix(final Typed<?> input, final OpticFinder<?> componentsFieldFinder, final OpticFinder<?> itemNameFinder, final OpticFinder<Pair<String, String>> textComponentFinder) {
        return input.updateTyped(componentsFieldFinder, components -> {
            boolean isOminousBanner = components.getOptionalTyped(itemNameFinder).flatMap(itemName -> {
                return itemName.getOptional(textComponentFinder);
            }).map((v0) -> {
                return v0.getSecond();
            }).flatMap(LegacyComponentDataFixUtils::extractTranslationString).filter(e -> {
                return e.equals("block.minecraft.ominous_banner");
            }).isPresent();
            if (isOminousBanner) {
                return components.updateTyped(itemNameFinder, itemName2 -> {
                    return itemName2.set(textComponentFinder, Pair.of(References.TEXT_COMPONENT.typeName(), LegacyComponentDataFixUtils.createTranslatableComponentJson("block.minecraft.ominous_banner")));
                }).update(DSL.remainderFinder(), remainder -> {
                    return remainder.set("minecraft:rarity", remainder.createString("uncommon"));
                });
            }
            return components;
        });
    }
}
