package net.minecraft.util.datafix.fixes;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/BlockPosFormatAndRenamesFix.class */
public class BlockPosFormatAndRenamesFix extends DataFix {
    private static final List<String> PATROLLING_MOBS = List.of("minecraft:witch", "minecraft:ravager", "minecraft:pillager", "minecraft:illusioner", "minecraft:evoker", "minecraft:vindicator");

    public BlockPosFormatAndRenamesFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    private Typed<?> fixFields(final Typed<?> typed, final Map<String, String> fields) {
        return typed.update(DSL.remainderFinder(), tag -> {
            for (Map.Entry<String, String> entry : fields.entrySet()) {
                tag = tag.renameAndFixField(entry.getKey(), entry.getValue(), ExtraDataFixUtils::fixBlockPos);
            }
            return tag;
        });
    }

    private <T> Dynamic<T> fixMapSavedData(final Dynamic<T> data) {
        return data.update("frames", frames -> {
            return frames.createList(frames.asStream().map(frame -> {
                return frame.renameAndFixField(Entity.TAG_POS, "pos", ExtraDataFixUtils::fixBlockPos).renameField(Entity.TAG_ROTATION, "rotation").renameField("EntityId", "entity_id");
            }));
        }).update("banners", banners -> {
            return banners.createList(banners.asStream().map(banner -> {
                return banner.renameField(Entity.TAG_POS, "pos").renameField(DefaultVertexFormat.COLOR_SEMANTIC_NAME, "color").renameField(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, JigsawBlockEntity.NAME);
            }));
        });
    }

    public TypeRewriteRule makeRule() {
        List<TypeRewriteRule> rules = new ArrayList<>();
        addEntityRules(rules);
        addBlockEntityRules(rules);
        rules.add(writeFixAndRead("BlockPos format for map frames", getInputSchema().getType(References.SAVED_DATA_MAP_DATA), getOutputSchema().getType(References.SAVED_DATA_MAP_DATA), input -> {
            return input.update("data", this::fixMapSavedData);
        }));
        Type<?> itemStackType = getInputSchema().getType(References.ITEM_STACK);
        rules.add(fixTypeEverywhereTyped("BlockPos format for compass target", itemStackType, ItemStackTagFix.createFixer(itemStackType, (v1) -> {
            return r5.equals(v1);
        }, typed -> {
            return typed.update(DSL.remainderFinder(), tag -> {
                return tag.update("LodestonePos", ExtraDataFixUtils::fixBlockPos);
            });
        })));
        return TypeRewriteRule.seq(rules);
    }

    private void addEntityRules(final List<TypeRewriteRule> rules) {
        rules.add(createEntityFixer(References.ENTITY, "minecraft:bee", Map.of("HivePos", Bee.TAG_HIVE_POS, "FlowerPos", Bee.TAG_FLOWER_POS)));
        rules.add(createEntityFixer(References.ENTITY, "minecraft:end_crystal", Map.of("BeamTarget", "beam_target")));
        rules.add(createEntityFixer(References.ENTITY, "minecraft:wandering_trader", Map.of("WanderTarget", "wander_target")));
        for (String patrollingMob : PATROLLING_MOBS) {
            rules.add(createEntityFixer(References.ENTITY, patrollingMob, Map.of("PatrolTarget", "patrol_target")));
        }
        rules.add(fixTypeEverywhereTyped("BlockPos format in Leash for mobs", getInputSchema().getType(References.ENTITY), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return tag.renameAndFixField("Leash", Leashable.LEASH_TAG, ExtraDataFixUtils::fixBlockPos);
            });
        }));
    }

    private void addBlockEntityRules(final List<TypeRewriteRule> rules) {
        rules.add(createEntityFixer(References.BLOCK_ENTITY, "minecraft:beehive", Map.of("FlowerPos", Bee.TAG_FLOWER_POS)));
        rules.add(createEntityFixer(References.BLOCK_ENTITY, "minecraft:end_gateway", Map.of("ExitPortal", "exit_portal")));
    }

    private TypeRewriteRule createEntityFixer(final DSL.TypeReference type, final String entityName, final Map<String, String> fields) {
        String name = "BlockPos format in " + String.valueOf(fields.keySet()) + " for " + entityName + " (" + type.typeName() + ")";
        OpticFinder<?> entityF = DSL.namedChoice(entityName, getInputSchema().getChoiceType(type, entityName));
        return fixTypeEverywhereTyped(name, getInputSchema().getType(type), input -> {
            return input.updateTyped(entityF, entity -> {
                return fixFields(entity, fields);
            });
        });
    }
}
