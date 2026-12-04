package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/MobEffectIdFix.class */
public class MobEffectIdFix extends DataFix {
    private static final Int2ObjectMap<String> ID_MAP = Int2ObjectMap.ofEntries(new Int2ObjectMap.Entry[]{Int2ObjectMap.entry(1, "minecraft:speed"), Int2ObjectMap.entry(2, "minecraft:slowness"), Int2ObjectMap.entry(3, "minecraft:haste"), Int2ObjectMap.entry(4, "minecraft:mining_fatigue"), Int2ObjectMap.entry(5, "minecraft:strength"), Int2ObjectMap.entry(6, "minecraft:instant_health"), Int2ObjectMap.entry(7, "minecraft:instant_damage"), Int2ObjectMap.entry(8, "minecraft:jump_boost"), Int2ObjectMap.entry(9, "minecraft:nausea"), Int2ObjectMap.entry(10, "minecraft:regeneration"), Int2ObjectMap.entry(11, "minecraft:resistance"), Int2ObjectMap.entry(12, "minecraft:fire_resistance"), Int2ObjectMap.entry(13, "minecraft:water_breathing"), Int2ObjectMap.entry(14, "minecraft:invisibility"), Int2ObjectMap.entry(15, "minecraft:blindness"), Int2ObjectMap.entry(16, "minecraft:night_vision"), Int2ObjectMap.entry(17, "minecraft:hunger"), Int2ObjectMap.entry(18, "minecraft:weakness"), Int2ObjectMap.entry(19, "minecraft:poison"), Int2ObjectMap.entry(20, "minecraft:wither"), Int2ObjectMap.entry(21, "minecraft:health_boost"), Int2ObjectMap.entry(22, "minecraft:absorption"), Int2ObjectMap.entry(23, "minecraft:saturation"), Int2ObjectMap.entry(24, "minecraft:glowing"), Int2ObjectMap.entry(25, "minecraft:levitation"), Int2ObjectMap.entry(26, "minecraft:luck"), Int2ObjectMap.entry(27, "minecraft:unluck"), Int2ObjectMap.entry(28, "minecraft:slow_falling"), Int2ObjectMap.entry(29, "minecraft:conduit_power"), Int2ObjectMap.entry(30, "minecraft:dolphins_grace"), Int2ObjectMap.entry(31, "minecraft:bad_omen"), Int2ObjectMap.entry(32, "minecraft:hero_of_the_village"), Int2ObjectMap.entry(33, "minecraft:darkness")});
    private static final Set<String> MOB_EFFECT_INSTANCE_CARRIER_ITEMS = Set.of("minecraft:potion", "minecraft:splash_potion", "minecraft:lingering_potion", "minecraft:tipped_arrow");

    public MobEffectIdFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    private static <T> Optional<Dynamic<T>> getAndConvertMobEffectId(final Dynamic<T> obj, final String fieldName) {
        Optional map = obj.get(fieldName).asNumber().result().map(id -> {
            return (String) ID_MAP.get(id.intValue());
        });
        Objects.requireNonNull(obj);
        return map.map(this::createString);
    }

    private static <T> Dynamic<T> updateMobEffectIdField(final Dynamic<T> input, final String oldFieldName, final Dynamic<T> output, final String newFieldName) {
        Optional<Dynamic<T>> mappedId = getAndConvertMobEffectId(input, oldFieldName);
        return output.replaceField(oldFieldName, newFieldName, mappedId);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <T> Dynamic<T> updateMobEffectIdField(final Dynamic<T> input, final String oldFieldName, final String newFieldName) {
        return updateMobEffectIdField(input, oldFieldName, input, newFieldName);
    }

    private static <T> Dynamic<T> updateMobEffectInstance(Dynamic<T> input) {
        Dynamic<T> input2 = updateMobEffectIdField(input, "Id", "id").renameField("Ambient", "ambient").renameField("Amplifier", "amplifier").renameField("Duration", "duration").renameField("ShowParticles", "show_particles").renameField("ShowIcon", "show_icon");
        Optional<Dynamic<T>> hiddenEffect = input2.get("HiddenEffect").result().map(MobEffectIdFix::updateMobEffectInstance);
        return input2.replaceField("HiddenEffect", "hidden_effect", hiddenEffect);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <T> Dynamic<T> updateMobEffectInstanceList(final Dynamic<T> input, final String oldField, final String newField) {
        Optional<Dynamic<T>> newValue = input.get(oldField).asStreamOpt().result().map(effects -> {
            return input.createList(effects.map(MobEffectIdFix::updateMobEffectInstance));
        });
        return input.replaceField(oldField, newField, newValue);
    }

    private static <T> Dynamic<T> updateSuspiciousStewEntry(final Dynamic<T> input, Dynamic<T> output) {
        Dynamic<T> output2 = updateMobEffectIdField(input, "EffectId", output, "id");
        Optional<Dynamic<T>> duration = input.get("EffectDuration").result();
        return output2.replaceField("EffectDuration", "duration", duration);
    }

    private static <T> Dynamic<T> updateSuspiciousStewEntry(final Dynamic<T> input) {
        return updateSuspiciousStewEntry(input, input);
    }

    private Typed<?> updateNamedChoice(final Typed<?> input, final DSL.TypeReference typeReference, final String name, final Function<Dynamic<?>, Dynamic<?>> function) {
        Type<?> oldType = getInputSchema().getChoiceType(typeReference, name);
        Type<?> newType = getOutputSchema().getChoiceType(typeReference, name);
        return input.updateTyped(DSL.namedChoice(name, oldType), newType, typedTag -> {
            return typedTag.update(DSL.remainderFinder(), function);
        });
    }

    private TypeRewriteRule blockEntityFixer() {
        Type<?> blockEntityType = getInputSchema().getType(References.BLOCK_ENTITY);
        return fixTypeEverywhereTyped("BlockEntityMobEffectIdFix", blockEntityType, input -> {
            return updateNamedChoice(input, References.BLOCK_ENTITY, "minecraft:beacon", tag -> {
                return updateMobEffectIdField(updateMobEffectIdField(tag, "Primary", "primary_effect"), "Secondary", "secondary_effect");
            });
        });
    }

    private static <T> Dynamic<T> fixMooshroomTag(Dynamic<T> entityTag) {
        Dynamic<T> initialEntry = entityTag.emptyMap();
        Dynamic<T> entry = updateSuspiciousStewEntry(entityTag, initialEntry);
        if (!entry.equals(initialEntry)) {
            entityTag = entityTag.set("stew_effects", entityTag.createList(Stream.of(entry)));
        }
        return entityTag.remove("EffectId").remove("EffectDuration");
    }

    private static <T> Dynamic<T> fixArrowTag(final Dynamic<T> data) {
        return updateMobEffectInstanceList(data, "CustomPotionEffects", "custom_potion_effects");
    }

    private static <T> Dynamic<T> fixAreaEffectCloudTag(final Dynamic<T> data) {
        return updateMobEffectInstanceList(data, "Effects", "effects");
    }

    private static Dynamic<?> updateLivingEntityTag(final Dynamic<?> data) {
        return updateMobEffectInstanceList(data, "ActiveEffects", "active_effects");
    }

    private TypeRewriteRule entityFixer() {
        Type<?> entityType = getInputSchema().getType(References.ENTITY);
        return fixTypeEverywhereTyped("EntityMobEffectIdFix", entityType, input -> {
            return updateNamedChoice(updateNamedChoice(updateNamedChoice(input, References.ENTITY, "minecraft:mooshroom", MobEffectIdFix::fixMooshroomTag), References.ENTITY, "minecraft:arrow", MobEffectIdFix::fixArrowTag), References.ENTITY, "minecraft:area_effect_cloud", MobEffectIdFix::fixAreaEffectCloudTag).update(DSL.remainderFinder(), MobEffectIdFix::updateLivingEntityTag);
        });
    }

    private TypeRewriteRule playerFixer() {
        Type<?> playerType = getInputSchema().getType(References.PLAYER);
        return fixTypeEverywhereTyped("PlayerMobEffectIdFix", playerType, input -> {
            return input.update(DSL.remainderFinder(), MobEffectIdFix::updateLivingEntityTag);
        });
    }

    private static <T> Dynamic<T> fixSuspiciousStewTag(final Dynamic<T> tag) {
        Optional<Dynamic<T>> effectsList = tag.get("Effects").asStreamOpt().result().map(list -> {
            return tag.createList(list.map(MobEffectIdFix::updateSuspiciousStewEntry));
        });
        return tag.replaceField("Effects", "effects", effectsList);
    }

    private TypeRewriteRule itemStackFixer() {
        OpticFinder<Pair<String, String>> idF = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        Type<?> itemStackType = getInputSchema().getType(References.ITEM_STACK);
        OpticFinder<?> tagF = itemStackType.findField("tag");
        return fixTypeEverywhereTyped("ItemStackMobEffectIdFix", itemStackType, input -> {
            Optional<Pair<String, String>> idOpt = input.getOptional(idF);
            if (idOpt.isPresent()) {
                String id = (String) idOpt.get().getSecond();
                if (id.equals("minecraft:suspicious_stew")) {
                    return input.updateTyped(tagF, itemTag -> {
                        return itemTag.update(DSL.remainderFinder(), MobEffectIdFix::fixSuspiciousStewTag);
                    });
                }
                if (MOB_EFFECT_INSTANCE_CARRIER_ITEMS.contains(id)) {
                    return input.updateTyped(tagF, itemTag2 -> {
                        return itemTag2.update(DSL.remainderFinder(), tag -> {
                            return updateMobEffectInstanceList(tag, "CustomPotionEffects", "custom_potion_effects");
                        });
                    });
                }
            }
            return input;
        });
    }

    protected TypeRewriteRule makeRule() {
        return TypeRewriteRule.seq(blockEntityFixer(), new TypeRewriteRule[]{entityFixer(), playerFixer(), itemStackFixer()});
    }
}
