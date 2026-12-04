package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/BoatSplitFix.class */
public class BoatSplitFix extends DataFix {
    public BoatSplitFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    private static boolean isNormalBoat(final String id) {
        return id.equals("minecraft:boat");
    }

    private static boolean isChestBoat(final String id) {
        return id.equals("minecraft:chest_boat");
    }

    private static boolean isAnyBoat(final String id) {
        return isNormalBoat(id) || isChestBoat(id);
    }

    private static String mapVariantToNormalBoat(final String id) {
        boolean z = true;
        switch (id.hashCode()) {
            case -1423522852:
                if (id.equals("acacia")) {
                    z = true;
                    break;
                }
                break;
            case -1396384012:
                if (id.equals("bamboo")) {
                    z = true;
                    break;
                }
                break;
            case -1361513063:
                if (id.equals("cherry")) {
                    z = true;
                    break;
                }
                break;
            case -1148845891:
                if (id.equals("jungle")) {
                    z = true;
                    break;
                }
                break;
            case -895668798:
                if (id.equals("spruce")) {
                    z = true;
                    break;
                }
                break;
            case 93745840:
                if (id.equals("birch")) {
                    z = true;
                    break;
                }
                break;
            case 129145209:
                if (id.equals("mangrove")) {
                    z = true;
                    break;
                }
                break;
            case 1741365392:
                if (id.equals("dark_oak")) {
                    z = true;
                    break;
                }
                break;
        }
        switch (z) {
            case true:
                return "minecraft:spruce_boat";
            case true:
                return "minecraft:birch_boat";
            case true:
                return "minecraft:jungle_boat";
            case true:
                return "minecraft:acacia_boat";
            case true:
                return "minecraft:cherry_boat";
            case true:
                return "minecraft:dark_oak_boat";
            case true:
                return "minecraft:mangrove_boat";
            case true:
                return "minecraft:bamboo_raft";
            default:
                return "minecraft:oak_boat";
        }
    }

    private static String mapVariantToChestBoat(final String id) {
        boolean z = true;
        switch (id.hashCode()) {
            case -1423522852:
                if (id.equals("acacia")) {
                    z = true;
                    break;
                }
                break;
            case -1396384012:
                if (id.equals("bamboo")) {
                    z = true;
                    break;
                }
                break;
            case -1361513063:
                if (id.equals("cherry")) {
                    z = true;
                    break;
                }
                break;
            case -1148845891:
                if (id.equals("jungle")) {
                    z = true;
                    break;
                }
                break;
            case -895668798:
                if (id.equals("spruce")) {
                    z = true;
                    break;
                }
                break;
            case 93745840:
                if (id.equals("birch")) {
                    z = true;
                    break;
                }
                break;
            case 129145209:
                if (id.equals("mangrove")) {
                    z = true;
                    break;
                }
                break;
            case 1741365392:
                if (id.equals("dark_oak")) {
                    z = true;
                    break;
                }
                break;
        }
        switch (z) {
            case true:
                return "minecraft:spruce_chest_boat";
            case true:
                return "minecraft:birch_chest_boat";
            case true:
                return "minecraft:jungle_chest_boat";
            case true:
                return "minecraft:acacia_chest_boat";
            case true:
                return "minecraft:cherry_chest_boat";
            case true:
                return "minecraft:dark_oak_chest_boat";
            case true:
                return "minecraft:mangrove_chest_boat";
            case true:
                return "minecraft:bamboo_chest_raft";
            default:
                return "minecraft:oak_chest_boat";
        }
    }

    public TypeRewriteRule makeRule() {
        OpticFinder<String> idF = DSL.fieldFinder("id", NamespacedSchema.namespacedString());
        Type<?> oldType = getInputSchema().getType(References.ENTITY);
        Type<?> newType = getOutputSchema().getType(References.ENTITY);
        return fixTypeEverywhereTyped("BoatSplitFix", oldType, newType, input -> {
            String newId;
            Optional<String> id = input.getOptional(idF);
            if (id.isPresent() && isAnyBoat(id.get())) {
                Dynamic<?> tag = (Dynamic) input.getOrCreate(DSL.remainderFinder());
                Optional<String> maybeBoatId = tag.get("Type").asString().result();
                if (isChestBoat(id.get())) {
                    newId = (String) maybeBoatId.map(BoatSplitFix::mapVariantToChestBoat).orElse("minecraft:oak_chest_boat");
                } else {
                    newId = (String) maybeBoatId.map(BoatSplitFix::mapVariantToNormalBoat).orElse("minecraft:oak_boat");
                }
                return ExtraDataFixUtils.cast(newType, input).update(DSL.remainderFinder(), remainder -> {
                    return remainder.remove("Type");
                }).set(idF, newId);
            }
            return ExtraDataFixUtils.cast(newType, input);
        });
    }
}
