package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import net.minecraft.util.datafix.ExtraDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/RemoveDataComponentFix.class */
public class RemoveDataComponentFix extends DataFix {
    private final String name;
    private final String componentId;

    public RemoveDataComponentFix(final Schema outputSchema, final String name, final String componentId) {
        super(outputSchema, false);
        this.name = name;
        this.componentId = componentId;
    }

    public final TypeRewriteRule makeRule() {
        Type<?> dataComponentsType = getInputSchema().getType(References.DATA_COMPONENTS);
        ExtraDataFixUtils.ComponentIdManipulator idRemover = ExtraDataFixUtils.ComponentIdManipulator.remove(this.componentId);
        return fixTypeEverywhereTyped(this.name, dataComponentsType, components -> {
            return components.update(DSL.remainderFinder(), remainder -> {
                return ExtraDataFixUtils.fixComponentsIds(remainder, idRemover, true);
            });
        });
    }
}
