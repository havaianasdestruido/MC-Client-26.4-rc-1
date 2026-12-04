package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.InventoryCarrier;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V135.class */
public class V135 extends Schema {
    public V135(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public void registerTypes(final Schema schema, final Map<String, Supplier<TypeTemplate>> entityTypes, final Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        super.registerTypes(schema, entityTypes, blockEntityTypes);
        schema.registerType(false, References.PLAYER, () -> {
            return DSL.optionalFields("RootVehicle", DSL.optionalFields("Entity", References.ENTITY_TREE.in(schema)), ServerPlayer.ENDER_PEARLS_TAG, DSL.list(References.ENTITY_TREE.in(schema)), InventoryCarrier.TAG_INVENTORY, DSL.list(References.ITEM_STACK.in(schema)), "EnderItems", DSL.list(References.ITEM_STACK.in(schema)));
        });
        schema.registerType(true, References.ENTITY_TREE, () -> {
            return DSL.optionalFields(Entity.TAG_PASSENGERS, DSL.list(References.ENTITY_TREE.in(schema)), References.ENTITY.in(schema));
        });
    }
}
