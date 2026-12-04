package net.minecraft.util.datafix.fixes;

import com.google.common.escape.Escaper;
import com.google.common.escape.Escapers;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.world.item.ItemInstance;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/LockComponentPredicateFix.class */
public class LockComponentPredicateFix extends DataComponentRemainderFix {
    public static final Escaper ESCAPER = Escapers.builder().addEscape('\"', "\\\"").addEscape('\\', "\\\\").build();

    public LockComponentPredicateFix(final Schema outputSchema) {
        super(outputSchema, "LockComponentPredicateFix", "minecraft:lock");
    }

    @Override // net.minecraft.util.datafix.fixes.DataComponentRemainderFix
    protected <T> Dynamic<T> fixComponent(final Dynamic<T> input) {
        return fixLock(input);
    }

    public static <T> Dynamic<T> fixLock(final Dynamic<T> input) {
        Optional<String> name = input.asString().result();
        if (name.isEmpty() || name.get().isEmpty()) {
            return null;
        }
        Dynamic<T> nameComponent = input.createString("\"" + ESCAPER.escape(name.get()) + "\"");
        Dynamic<T> components = input.emptyMap().set("minecraft:custom_name", nameComponent);
        return input.emptyMap().set(ItemInstance.FIELD_COMPONENTS, components);
    }
}
