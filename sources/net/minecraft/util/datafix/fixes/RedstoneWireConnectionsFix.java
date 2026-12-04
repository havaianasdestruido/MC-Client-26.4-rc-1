package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.NbtUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/RedstoneWireConnectionsFix.class */
public class RedstoneWireConnectionsFix extends DataFix {
    public RedstoneWireConnectionsFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        Schema inputSchema = getInputSchema();
        return fixTypeEverywhereTyped("RedstoneConnectionsFix", inputSchema.getType(References.BLOCK_STATE), input -> {
            return input.update(DSL.remainderFinder(), this::updateRedstoneConnections);
        });
    }

    private <T> Dynamic<T> updateRedstoneConnections(final Dynamic<T> state) {
        boolean isRedstone = state.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString().result().filter((v1) -> {
            return r1.equals(v1);
        }).isPresent();
        if (!isRedstone) {
            return state;
        }
        return state.update(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG, props -> {
            String east = props.get("east").asString("none");
            String west = props.get("west").asString("none");
            String north = props.get("north").asString("none");
            String south = props.get("south").asString("none");
            boolean eastwest = isConnected(east) || isConnected(west);
            boolean northsouth = isConnected(north) || isConnected(south);
            String newEast = (isConnected(east) || northsouth) ? east : "side";
            String newWest = (isConnected(west) || northsouth) ? west : "side";
            String newNorth = (isConnected(north) || eastwest) ? north : "side";
            String newSouth = (isConnected(south) || eastwest) ? south : "side";
            return props.update("east", value -> {
                return value.createString(newEast);
            }).update("west", value2 -> {
                return value2.createString(newWest);
            }).update("north", value3 -> {
                return value3.createString(newNorth);
            }).update("south", value4 -> {
                return value4.createString(newSouth);
            });
        });
    }

    private static boolean isConnected(final String connectionType) {
        return !"none".equals(connectionType);
    }
}
