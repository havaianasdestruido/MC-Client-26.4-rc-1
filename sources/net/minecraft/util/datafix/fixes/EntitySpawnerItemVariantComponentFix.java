package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.renderpearl.backend.opengl.GlConst;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.block.LevelEvent;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntitySpawnerItemVariantComponentFix.class */
public class EntitySpawnerItemVariantComponentFix extends DataFix {
    public EntitySpawnerItemVariantComponentFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public final TypeRewriteRule makeRule() {
        Type<?> itemStackType = getInputSchema().getType(References.ITEM_STACK);
        OpticFinder<Pair<String, String>> idFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        OpticFinder<?> componentsFinder = itemStackType.findField(ItemInstance.FIELD_COMPONENTS);
        return fixTypeEverywhereTyped("ItemStack bucket_entity_data variants to separate components", itemStackType, input -> {
            String id = (String) input.getOptional(idFinder).map((v0) -> {
                return v0.getSecond();
            }).orElse(LocalTime.ROOT_LOCALE);
            int tmp1$ = -1;
            switch (id.hashCode()) {
                case -1591474493:
                    if (id.equals("minecraft:axolotl_bucket")) {
                        tmp1$ = 1;
                        break;
                    }
                    break;
                case -911158845:
                    if (id.equals("minecraft:tropical_fish_bucket")) {
                        tmp1$ = 2;
                        break;
                    }
                    break;
                case 355503566:
                    if (id.equals("minecraft:salmon_bucket")) {
                        tmp1$ = 0;
                        break;
                    }
                    break;
                case 1955469809:
                    if (id.equals("minecraft:painting")) {
                        tmp1$ = 3;
                        break;
                    }
                    break;
            }
            switch (tmp1$) {
                case 0:
                    return input.updateTyped(componentsFinder, EntitySpawnerItemVariantComponentFix::fixSalmonBucket);
                case 1:
                    return input.updateTyped(componentsFinder, EntitySpawnerItemVariantComponentFix::fixAxolotlBucket);
                case 2:
                    return input.updateTyped(componentsFinder, EntitySpawnerItemVariantComponentFix::fixTropicalFishBucket);
                case 3:
                    return input.updateTyped(componentsFinder, components -> {
                        return ExtraDataFixUtils.writeAndReadTypedOrThrow(components, components.getType(), EntitySpawnerItemVariantComponentFix::fixPainting);
                    });
                default:
                    return input;
            }
        });
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntitySpawnerItemVariantComponentFix$Fixer.class */
    private interface Fixer extends Function<Typed<?>, Typed<?>> {
        <T> Dynamic<T> fixRemainder(Dynamic<T> remainder, Dynamic<T> bucketData);

        @Override // java.util.function.Function
        default Typed<?> apply(final Typed<?> components) {
            return components.update(DSL.remainderFinder(), this::fixRemainder);
        }

        default <T> Dynamic<T> fixRemainder(final Dynamic<T> remainder) {
            return (Dynamic) remainder.get("minecraft:bucket_entity_data").result().map(bucketData -> {
                return fixRemainder(remainder, bucketData);
            }).orElse(remainder);
        }
    }

    private static String getBaseColor(final int packedVariant) {
        return ExtraDataFixUtils.dyeColorIdToName((packedVariant >> 16) & 255);
    }

    private static String getPatternColor(final int packedVariant) {
        return ExtraDataFixUtils.dyeColorIdToName((packedVariant >> 24) & 255);
    }

    private static String getPattern(final int packedVariant) {
        switch (packedVariant & 65535) {
            case 1:
                return "flopper";
            case 256:
                return "sunstreak";
            case 257:
                return "stripey";
            case 512:
                return "snooper";
            case GlConst.GL_LESS /* 513 */:
                return "glitter";
            case 768:
                return "dasher";
            case GlConst.GL_ONE_MINUS_SRC_COLOR /* 769 */:
                return "blockfish";
            case 1024:
                return "brinely";
            case LevelEvent.SOUND_BAT_LIFTOFF /* 1025 */:
                return "betty";
            case 1280:
                return "spotty";
            case 1281:
                return "clayfish";
            default:
                return "kob";
        }
    }

    private static <T> Dynamic<T> fixTropicalFishBucket(final Dynamic<T> remainder, final Dynamic<T> bucketData) {
        Optional<Number> oldVariant = bucketData.get("BucketVariantTag").asNumber().result();
        if (oldVariant.isEmpty()) {
            return remainder;
        }
        int packedVariant = oldVariant.get().intValue();
        String pattern = getPattern(packedVariant);
        String baseColor = getBaseColor(packedVariant);
        String patternColor = getPatternColor(packedVariant);
        return remainder.update("minecraft:bucket_entity_data", b -> {
            return b.remove("BucketVariantTag");
        }).set("minecraft:tropical_fish/pattern", remainder.createString(pattern)).set("minecraft:tropical_fish/base_color", remainder.createString(baseColor)).set("minecraft:tropical_fish/pattern_color", remainder.createString(patternColor));
    }

    private static <T> Dynamic<T> fixAxolotlBucket(final Dynamic<T> remainder, final Dynamic<T> bucketData) {
        String str;
        Optional<Number> oldVariant = bucketData.get(Axolotl.VARIANT_TAG).asNumber().result();
        if (oldVariant.isEmpty()) {
            return remainder;
        }
        switch (oldVariant.get().intValue()) {
            case 1:
                str = "wild";
                break;
            case 2:
                str = "gold";
                break;
            case 3:
                str = "cyan";
                break;
            case 4:
                str = "blue";
                break;
            default:
                str = "lucy";
                break;
        }
        String newVariant = str;
        return remainder.update("minecraft:bucket_entity_data", b -> {
            return b.remove(Axolotl.VARIANT_TAG);
        }).set("minecraft:axolotl/variant", remainder.createString(newVariant));
    }

    private static <T> Dynamic<T> fixSalmonBucket(final Dynamic<T> remainder, final Dynamic<T> bucketData) {
        Optional<Dynamic<T>> type = bucketData.get(ChunkRegionIoEvent.Fields.TYPE).result();
        if (type.isEmpty()) {
            return remainder;
        }
        return remainder.update("minecraft:bucket_entity_data", b -> {
            return b.remove(ChunkRegionIoEvent.Fields.TYPE);
        }).set("minecraft:salmon/size", type.get());
    }

    private static <T> Dynamic<T> fixPainting(Dynamic<T> components) {
        Dynamic<T> components2;
        Optional<Dynamic<T>> entityData = components.get("minecraft:entity_data").result();
        if (entityData.isEmpty()) {
            return components;
        }
        if (entityData.get().get("id").asString().result().filter(id -> {
            return id.equals("minecraft:painting");
        }).isEmpty()) {
            return components;
        }
        Optional<Dynamic<T>> result = entityData.get().get(VariantUtils.TAG_VARIANT).result();
        Dynamic<T> entityDataRemainder = entityData.get().remove(VariantUtils.TAG_VARIANT);
        if (entityDataRemainder.remove("id").equals(entityDataRemainder.emptyMap())) {
            components2 = components.remove("minecraft:entity_data");
        } else {
            components2 = components.set("minecraft:entity_data", entityDataRemainder);
        }
        if (result.isPresent()) {
            components2 = components2.set("minecraft:painting/variant", result.get());
        }
        return components2;
    }
}
