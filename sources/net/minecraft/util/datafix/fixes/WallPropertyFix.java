package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.SnbtOperations;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/WallPropertyFix.class */
public class WallPropertyFix extends DataFix {
    private static final Set<String> WALL_BLOCKS = ImmutableSet.of("minecraft:andesite_wall", "minecraft:brick_wall", "minecraft:cobblestone_wall", "minecraft:diorite_wall", "minecraft:end_stone_brick_wall", "minecraft:granite_wall", new String[]{"minecraft:mossy_cobblestone_wall", "minecraft:mossy_stone_brick_wall", "minecraft:nether_brick_wall", "minecraft:prismarine_wall", "minecraft:red_nether_brick_wall", "minecraft:red_sandstone_wall", "minecraft:sandstone_wall", "minecraft:stone_brick_wall"});

    public WallPropertyFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("WallPropertyFix", getInputSchema().getType(References.BLOCK_STATE), input -> {
            return input.update(DSL.remainderFinder(), WallPropertyFix::upgradeBlockStateTag);
        });
    }

    private static String mapProperty(final String value) {
        return SnbtOperations.BUILTIN_TRUE.equals(value) ? "low" : "none";
    }

    private static <T> Dynamic<T> fixWallProperty(final Dynamic<T> state, final String property) {
        return state.update(property, value -> {
            Optional map = value.asString().result().map(WallPropertyFix::mapProperty);
            Objects.requireNonNull(value);
            return (Dynamic) DataFixUtils.orElse(map.map(this::createString), value);
        });
    }

    private static <T> Dynamic<T> upgradeBlockStateTag(final Dynamic<T> state) {
        Optional result = state.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString().result();
        Set<String> set = WALL_BLOCKS;
        Objects.requireNonNull(set);
        boolean isWall = result.filter((v1) -> {
            return r1.contains(v1);
        }).isPresent();
        if (!isWall) {
            return state;
        }
        return state.update(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG, properties -> {
            Dynamic<?> newState = fixWallProperty(properties, "east");
            return fixWallProperty(fixWallProperty(fixWallProperty(newState, "west"), "north"), "south");
        });
    }
}
