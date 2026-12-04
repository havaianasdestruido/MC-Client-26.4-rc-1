package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.datafix.ExtraDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/DataComponentRemainderFix.class */
public abstract class DataComponentRemainderFix extends DataFix {
    private final String name;
    private final String componentId;
    private final String newComponentId;

    protected abstract <T> Dynamic<T> fixComponent(Dynamic<T> input);

    public DataComponentRemainderFix(final Schema outputSchema, final String name, final String componentId) {
        this(outputSchema, name, componentId, componentId);
    }

    public DataComponentRemainderFix(final Schema outputSchema, final String name, final String componentId, final String newComponentId) {
        super(outputSchema, false);
        if (componentId.equals("minecraft:tooltip_display")) {
            throw new IllegalArgumentException("Cannot fix minecraft:tooltip_display");
        }
        this.name = name;
        this.componentId = componentId;
        this.newComponentId = newComponentId;
    }

    public final TypeRewriteRule makeRule() {
        ExtraDataFixUtils.ComponentIdManipulator componentRenamer = ExtraDataFixUtils.ComponentIdManipulator.rename(this.componentId, this.newComponentId);
        Type<?> dataComponentsType = getInputSchema().getType(References.DATA_COMPONENTS);
        return fixTypeEverywhereTyped(this.name, dataComponentsType, components -> {
            return components.update(DSL.remainderFinder(), remainder -> {
                Dynamic remainder = ExtraDataFixUtils.fixComponentsIds(remainder, componentRenamer, false);
                Optional<? extends Dynamic<?>> component = remainder.get(this.componentId).result();
                if (component.isEmpty()) {
                    return remainder;
                }
                Dynamic<?> newComponent = fixComponent((Dynamic) component.get());
                return remainder.remove(this.componentId).setFieldIfPresent(this.newComponentId, Optional.ofNullable(newComponent));
            });
        });
    }
}
