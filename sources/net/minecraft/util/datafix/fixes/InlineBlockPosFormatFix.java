package net.minecraft.util.datafix.fixes;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/InlineBlockPosFormatFix.class */
public class InlineBlockPosFormatFix extends DataFix {
    public InlineBlockPosFormatFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public TypeRewriteRule makeRule() {
        OpticFinder<?> vexFinder = entityFinder("minecraft:vex");
        OpticFinder<?> phantomFinder = entityFinder("minecraft:phantom");
        OpticFinder<?> turtleFinder = entityFinder("minecraft:turtle");
        List<OpticFinder<?>> blockAttachedFinders = List.of(entityFinder("minecraft:item_frame"), entityFinder("minecraft:glow_item_frame"), entityFinder("minecraft:painting"), entityFinder("minecraft:leash_knot"));
        return TypeRewriteRule.seq(fixTypeEverywhereTyped("InlineBlockPosFormatFix - player", getInputSchema().getType(References.PLAYER), player -> {
            return player.update(DSL.remainderFinder(), this::fixPlayer);
        }), fixTypeEverywhereTyped("InlineBlockPosFormatFix - entity", getInputSchema().getType(References.ENTITY), entity -> {
            Typed entity = entity.update(DSL.remainderFinder(), this::fixLivingEntity).updateTyped(vexFinder, vex -> {
                return vex.update(DSL.remainderFinder(), this::fixVex);
            }).updateTyped(phantomFinder, phantom -> {
                return phantom.update(DSL.remainderFinder(), this::fixPhantom);
            }).updateTyped(turtleFinder, turtle -> {
                return turtle.update(DSL.remainderFinder(), this::fixTurtle);
            });
            Iterator i$ = blockAttachedFinders.iterator();
            while (i$.hasNext()) {
                OpticFinder<?> blockAttachedFinder = (OpticFinder) i$.next();
                entity = entity.updateTyped(blockAttachedFinder, blockAttached -> {
                    return blockAttached.update(DSL.remainderFinder(), this::fixBlockAttached);
                });
            }
            return entity;
        }));
    }

    private OpticFinder<?> entityFinder(final String choiceName) {
        return DSL.namedChoice(choiceName, getInputSchema().getChoiceType(References.ENTITY, choiceName));
    }

    private Dynamic<?> fixPlayer(Dynamic<?> tag) {
        Dynamic<?> tag2 = fixLivingEntity(tag);
        Optional<Number> spawnX = tag2.get("SpawnX").asNumber().result();
        Optional<Number> spawnY = tag2.get("SpawnY").asNumber().result();
        Optional<Number> spawnZ = tag2.get("SpawnZ").asNumber().result();
        if (spawnX.isPresent() && spawnY.isPresent() && spawnZ.isPresent()) {
            Dynamic<?> respawn = tag2.createMap(Map.of(tag2.createString("pos"), ExtraDataFixUtils.createBlockPos(tag2, spawnX.get().intValue(), spawnY.get().intValue(), spawnZ.get().intValue())));
            tag2 = tag2.remove("SpawnX").remove("SpawnY").remove("SpawnZ").remove("SpawnAngle").remove("SpawnDimension").remove("SpawnForced").set("respawn", Dynamic.copyField(tag2, "SpawnForced", Dynamic.copyField(tag2, "SpawnDimension", Dynamic.copyField(tag2, "SpawnAngle", respawn, "angle"), ChunkRegionIoEvent.Fields.DIMENSION), "forced"));
        }
        Optional<? extends Dynamic<?>> enteredNetherPos = tag2.get("enteredNetherPosition").result();
        if (enteredNetherPos.isPresent()) {
            tag2 = tag2.remove("enteredNetherPosition").set("entered_nether_pos", tag2.createList(Stream.of((Object[]) new Dynamic[]{tag2.createDouble(((Dynamic) enteredNetherPos.get()).get("x").asDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE)), tag2.createDouble(((Dynamic) enteredNetherPos.get()).get("y").asDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE)), tag2.createDouble(((Dynamic) enteredNetherPos.get()).get("z").asDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE))})));
        }
        return tag2;
    }

    private Dynamic<?> fixLivingEntity(final Dynamic<?> tag) {
        return ExtraDataFixUtils.fixInlineBlockPos(tag, "SleepingX", "SleepingY", "SleepingZ", LivingEntity.TAG_SLEEPING_POS);
    }

    private Dynamic<?> fixVex(final Dynamic<?> tag) {
        return ExtraDataFixUtils.fixInlineBlockPos(tag.renameField("LifeTicks", "life_ticks"), "BoundX", "BoundY", "BoundZ", "bound_pos");
    }

    private Dynamic<?> fixPhantom(final Dynamic<?> tag) {
        return ExtraDataFixUtils.fixInlineBlockPos(tag.renameField("Size", StructureTemplate.SIZE_TAG), "AX", "AY", "AZ", "anchor_pos");
    }

    private Dynamic<?> fixTurtle(Dynamic<?> tag) {
        return ExtraDataFixUtils.fixInlineBlockPos(tag.remove("TravelPosX").remove("TravelPosY").remove("TravelPosZ"), "HomePosX", "HomePosY", "HomePosZ", "home_pos").renameField("HasEgg", "has_egg");
    }

    private Dynamic<?> fixBlockAttached(final Dynamic<?> tag) {
        return ExtraDataFixUtils.fixInlineBlockPos(tag, "TileX", "TileY", "TileZ", BlockAttachedEntity.TAG_BLOCK_POS);
    }
}
