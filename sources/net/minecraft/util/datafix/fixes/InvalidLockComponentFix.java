package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemInstance;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/InvalidLockComponentFix.class */
public class InvalidLockComponentFix extends DataComponentRemainderFix {
    private static final Optional<String> INVALID_LOCK_CUSTOM_NAME = Optional.of("\"\"");

    public InvalidLockComponentFix(final Schema outputSchema) {
        super(outputSchema, "InvalidLockComponentPredicateFix", "minecraft:lock");
    }

    @Override // net.minecraft.util.datafix.fixes.DataComponentRemainderFix
    protected <T> Dynamic<T> fixComponent(final Dynamic<T> input) {
        return fixLock(input);
    }

    public static <T> Dynamic<T> fixLock(final Dynamic<T> input) {
        if (isBrokenLock(input)) {
            return null;
        }
        return input;
    }

    private static <T> boolean isBrokenLock(final Dynamic<T> input) {
        return isMapWithOneField(input, ItemInstance.FIELD_COMPONENTS, components -> {
            return isMapWithOneField(components, "minecraft:custom_name", customName -> {
                return customName.asString().result().equals(INVALID_LOCK_CUSTOM_NAME);
            });
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <T> boolean isMapWithOneField(final Dynamic<T> input, final String fieldName, final Predicate<Dynamic<T>> predicate) {
        Optional<Map<Dynamic<T>, Dynamic<T>>> map = input.getMapValues().result();
        if (map.isEmpty() || map.get().size() != 1) {
            return false;
        }
        return input.get(fieldName).result().filter(predicate).isPresent();
    }
}
