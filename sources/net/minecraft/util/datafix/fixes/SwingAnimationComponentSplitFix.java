package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.stream.Stream;
import net.minecraft.util.datafix.ExtraDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/SwingAnimationComponentSplitFix.class */
public class SwingAnimationComponentSplitFix extends DataFix {
    public SwingAnimationComponentSplitFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        ExtraDataFixUtils.ComponentIdManipulator componentSpliter = componentName -> {
            return componentName.equals("minecraft:swing_animation") ? Stream.of((Object[]) new String[]{"minecraft:attack_animation", "minecraft:interact_animation"}) : Stream.of(componentName);
        };
        return fixTypeEverywhereTyped("SwingAnimationComponentSplitFix", getInputSchema().getType(References.DATA_COMPONENTS), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return ExtraDataFixUtils.fixComponentsIds(tag, componentSpliter, true);
            });
        });
    }
}
