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
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemInstance;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/BannerEntityCustomNameToOverrideComponentFix.class */
public class BannerEntityCustomNameToOverrideComponentFix extends DataFix {
    public BannerEntityCustomNameToOverrideComponentFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public TypeRewriteRule makeRule() {
        Type<?> blockEntityType = getInputSchema().getType(References.BLOCK_ENTITY);
        TaggedChoice.TaggedChoiceType<?> blockEntityIdFinder = getInputSchema().findChoiceType(References.BLOCK_ENTITY);
        OpticFinder<?> customNameFinder = blockEntityType.findField(Entity.TAG_CUSTOM_NAME);
        OpticFinder<Pair<String, String>> textComponentFinder = DSL.typeFinder(getInputSchema().getType(References.TEXT_COMPONENT));
        return fixTypeEverywhereTyped("Banner entity custom_name to item_name component fix", blockEntityType, input -> {
            Object blockEntityId = ((Pair) input.get(blockEntityIdFinder.finder())).getFirst();
            return blockEntityId.equals("minecraft:banner") ? fix(input, textComponentFinder, customNameFinder) : input;
        });
    }

    private Typed<?> fix(final Typed<?> input, final OpticFinder<Pair<String, String>> textComponentFinder, final OpticFinder<?> customNameFinder) {
        Optional<String> customName = input.getOptionalTyped(customNameFinder).flatMap(name -> {
            return name.getOptional(textComponentFinder).map((v0) -> {
                return v0.getSecond();
            });
        });
        boolean isOminousBanner = customName.flatMap(LegacyComponentDataFixUtils::extractTranslationString).filter(e -> {
            return e.equals("block.minecraft.ominous_banner");
        }).isPresent();
        if (isOminousBanner) {
            return ExtraDataFixUtils.writeAndReadTypedOrThrow(input, input.getType(), dynamic -> {
                Dynamic<?> components = dynamic.createMap(Map.of(dynamic.createString("minecraft:item_name"), dynamic.createString((String) customName.get()), dynamic.createString("minecraft:hide_additional_tooltip"), dynamic.emptyMap()));
                return dynamic.set(ItemInstance.FIELD_COMPONENTS, components).remove(Entity.TAG_CUSTOM_NAME);
            });
        }
        return input;
    }
}
