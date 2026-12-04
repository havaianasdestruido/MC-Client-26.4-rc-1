package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.Hook;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.serialization.DynamicOps;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemInstance;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V3818_5.class */
public class V3818_5 extends NamespacedSchema {
    protected static final Hook.HookFunction UNPACK_PLAIN_ID = new Hook.HookFunction() { // from class: net.minecraft.util.datafix.schemas.V3818_5.1
        public <T> T apply(final DynamicOps<T> ops, final T value) {
            Optional<String> maybePlainId = ops.getStringValue(value).result();
            if (maybePlainId.isPresent()) {
                return (T) ops.createMap(Map.of(ops.createString("id"), value, ops.createString(ItemInstance.FIELD_COUNT), ops.createInt(1)));
            }
            return value;
        }
    };

    public V3818_5(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public void registerTypes(final Schema schema, final Map<String, Supplier<TypeTemplate>> entityTypes, final Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        super.registerTypes(schema, entityTypes, blockEntityTypes);
        schema.registerType(true, References.ITEM_STACK, () -> {
            return DSL.hook(DSL.optionalFields("id", References.ITEM_NAME.in(schema), ItemInstance.FIELD_COMPONENTS, References.DATA_COMPONENTS.in(schema)), UNPACK_PLAIN_ID, Hook.HookFunction.IDENTITY);
        });
    }
}
