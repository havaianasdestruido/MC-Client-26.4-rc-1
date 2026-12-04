package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/CommandBlockMinecartCustomNameFix.class */
public class CommandBlockMinecartCustomNameFix extends DataFix {
    public CommandBlockMinecartCustomNameFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> entityType = getInputSchema().getType(References.ENTITY);
        OpticFinder<String> idFinder = DSL.fieldFinder("id", NamespacedSchema.namespacedString());
        OpticFinder<?> customNameFinder = entityType.findField(Entity.TAG_CUSTOM_NAME);
        OpticFinder<Pair<String, String>> componentFinder = DSL.typeFinder(getInputSchema().getType(References.TEXT_COMPONENT));
        return fixTypeEverywhereTyped("Command block minecart custom name fix", entityType, input -> {
            String id = (String) input.getOptional(idFinder).orElse(LocalTime.ROOT_LOCALE);
            if (!"minecraft:commandblock_minecart".equals(id)) {
                return input;
            }
            return input.updateTyped(customNameFinder, customName -> {
                return customName.update(componentFinder, pair -> {
                    return pair.mapSecond(LegacyComponentDataFixUtils::createTextComponentJson);
                });
            });
        });
    }
}
