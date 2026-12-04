package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import net.minecraft.world.level.block.entity.vault.VaultServerData;
import net.minecraft.world.level.block.entity.vault.VaultSharedData;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V3807.class */
public class V3807 extends NamespacedSchema {
    public V3807(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public Map<String, Supplier<TypeTemplate>> registerBlockEntities(final Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerBlockEntities(schema);
        schema.register(map, "minecraft:vault", () -> {
            return DSL.optionalFields(VaultConfig.TAG_NAME, DSL.optionalFields("key_item", References.ITEM_STACK.in(schema)), VaultServerData.TAG_NAME, DSL.optionalFields("items_to_eject", DSL.list(References.ITEM_STACK.in(schema))), VaultSharedData.TAG_NAME, DSL.optionalFields("display_item", References.ITEM_STACK.in(schema)));
        });
        return map;
    }
}
