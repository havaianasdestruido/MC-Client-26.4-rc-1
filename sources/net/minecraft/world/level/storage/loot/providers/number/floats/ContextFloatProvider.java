package net.minecraft.world.level.storage.loot.providers.number.floats;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/floats/ContextFloatProvider.class */
public interface ContextFloatProvider extends Validatable {
    float getFloatUnsafe(LootContext context) throws ArithmeticException;

    MapCodec<? extends ContextFloatProvider> codec();

    default float getFloat(final LootContext context) {
        try {
            float result = getFloatUnsafe(context);
            if (Float.isFinite(result)) {
                return result;
            }
            return 0.0f;
        } catch (ArithmeticException e) {
            return 0.0f;
        }
    }

    default float getFloatOrThrow(final LootContext context) throws ArithmeticException {
        float value = getFloatUnsafe(context);
        if (!Float.isFinite(value)) {
            throw new ArithmeticException("Invalid value: " + value);
        }
        return value;
    }

    static float intToFloatSafe(final int value) {
        return value;
    }
}
