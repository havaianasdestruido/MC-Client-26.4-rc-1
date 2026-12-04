package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityCustomNameToComponentFix.class */
public class EntityCustomNameToComponentFix extends DataFix {
    public EntityCustomNameToComponentFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    public TypeRewriteRule makeRule() {
        Type<?> entityType = getInputSchema().getType(References.ENTITY);
        Type<?> newEntityType = getOutputSchema().getType(References.ENTITY);
        OpticFinder<String> idF = DSL.fieldFinder("id", NamespacedSchema.namespacedString());
        OpticFinder<String> customNameF = entityType.findField(Entity.TAG_CUSTOM_NAME);
        Type<?> newCustomNameType = newEntityType.findFieldType(Entity.TAG_CUSTOM_NAME);
        return fixTypeEverywhereTyped("EntityCustomNameToComponentFix", entityType, newEntityType, entity -> {
            return fixEntity(entity, newEntityType, idF, customNameF, newCustomNameType);
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <T> Typed<?> fixEntity(final Typed<?> entity, final Type<?> newEntityType, final OpticFinder<String> idF, final OpticFinder<String> customNameF, final Type<T> newCustomNameType) {
        Optional<String> customName = entity.getOptional(customNameF);
        if (customName.isEmpty()) {
            return ExtraDataFixUtils.cast(newEntityType, entity);
        }
        if (customName.get().isEmpty()) {
            return ExtraDataFixUtils.writeAndReadTypedOrThrow(entity, newEntityType, dynamic -> {
                return dynamic.remove(Entity.TAG_CUSTOM_NAME);
            });
        }
        String id = (String) entity.getOptional(idF).orElse(LocalTime.ROOT_LOCALE);
        Dynamic<?> component = fixCustomName(entity.getOps(), customName.get(), id);
        return entity.set(customNameF, ExtraDataFixUtils.readTypedOrThrow(newCustomNameType, component));
    }

    private static <T> Dynamic<T> fixCustomName(final DynamicOps<T> ops, final String customName, final String id) {
        if ("minecraft:commandblock_minecart".equals(id)) {
            return new Dynamic<>(ops, ops.createString(customName));
        }
        return LegacyComponentDataFixUtils.createPlainTextComponent(ops, customName);
    }
}
