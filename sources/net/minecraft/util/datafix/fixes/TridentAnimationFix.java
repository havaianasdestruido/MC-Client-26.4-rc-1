package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/TridentAnimationFix.class */
public class TridentAnimationFix extends DataComponentRemainderFix {
    public TridentAnimationFix(final Schema outputSchema) {
        super(outputSchema, "TridentAnimationFix", "minecraft:consumable");
    }

    @Override // net.minecraft.util.datafix.fixes.DataComponentRemainderFix
    protected <T> Dynamic<T> fixComponent(final Dynamic<T> input) {
        return input.update("animation", animation -> {
            String optional = (String) animation.asString().result().orElse(LocalTime.ROOT_LOCALE);
            if ("spear".equals(optional)) {
                return animation.createString("trident");
            }
            return animation;
        });
    }
}
