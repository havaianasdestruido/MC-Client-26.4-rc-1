package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.OptionalDynamic;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.item.ItemInstance;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ItemStackCustomNameToOverrideComponentFix.class */
public class ItemStackCustomNameToOverrideComponentFix extends DataFix {
    private static final Set<String> MAP_NAMES = Set.of((Object[]) new String[]{"filled_map.buried_treasure", "filled_map.explorer_jungle", "filled_map.explorer_swamp", "filled_map.mansion", "filled_map.monument", "filled_map.trial_chambers", "filled_map.village_desert", "filled_map.village_plains", "filled_map.village_savanna", "filled_map.village_snowy", "filled_map.village_taiga"});

    public ItemStackCustomNameToOverrideComponentFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public final TypeRewriteRule makeRule() {
        Type<?> itemStackType = getInputSchema().getType(References.ITEM_STACK);
        OpticFinder<Pair<String, String>> idFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        OpticFinder<?> componentsFinder = itemStackType.findField(ItemInstance.FIELD_COMPONENTS);
        return fixTypeEverywhereTyped("ItemStack custom_name to item_name component fix", itemStackType, input -> {
            Optional<Pair<String, String>> id = input.getOptional(idFinder);
            Optional map = id.map((v0) -> {
                return v0.getSecond();
            });
            if (map.filter(s -> {
                return s.equals("minecraft:white_banner");
            }).isPresent()) {
                return input.updateTyped(componentsFinder, ItemStackCustomNameToOverrideComponentFix::fixBanner);
            }
            if (map.filter(s2 -> {
                return s2.equals("minecraft:filled_map");
            }).isPresent()) {
                return input.updateTyped(componentsFinder, ItemStackCustomNameToOverrideComponentFix::fixMap);
            }
            return input;
        });
    }

    private static <T> Typed<T> fixMap(final Typed<T> value) {
        Set<String> set = MAP_NAMES;
        Objects.requireNonNull(set);
        return fixCustomName(value, (v1) -> {
            return r1.contains(v1);
        });
    }

    private static <T> Typed<T> fixBanner(final Typed<T> value) {
        return fixCustomName(value, e -> {
            return e.equals("block.minecraft.ominous_banner");
        });
    }

    private static <T> Typed<T> fixCustomName(final Typed<T> typed, final Predicate<String> expectedTranslationKey) {
        return ExtraDataFixUtils.writeAndReadTypedOrThrow(typed, typed.getType(), value -> {
            OptionalDynamic<?> customNameTag = value.get("minecraft:custom_name");
            Optional<String> hasCorrectTranslationKey = customNameTag.asString().result().flatMap(LegacyComponentDataFixUtils::extractTranslationString).filter(expectedTranslationKey);
            if (hasCorrectTranslationKey.isPresent()) {
                return value.renameField("minecraft:custom_name", "minecraft:item_name");
            }
            return value;
        });
    }
}
