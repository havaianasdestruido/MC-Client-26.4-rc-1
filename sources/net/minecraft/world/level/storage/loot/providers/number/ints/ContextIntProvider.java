package net.minecraft.world.level.storage.loot.providers.number.ints;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/ints/ContextIntProvider.class */
public interface ContextIntProvider extends Validatable {
    int getIntUnsafe(LootContext context) throws ArithmeticException;

    MapCodec<? extends ContextIntProvider> codec();

    default int getInt(final LootContext context) {
        try {
            return getIntUnsafe(context);
        } catch (ArithmeticException e) {
            return 0;
        }
    }

    static int floatToIntSafe(final float value) {
        if (!Float.isFinite(value)) {
            throw new ArithmeticException("Value " + value + " can't be safely converted to int");
        }
        return longToIntSafe(value);
    }

    static int longToIntSafe(final long value) {
        int result = (int) value;
        if (result != value) {
            throw new ArithmeticException("Value " + value + " can't be safely converted to int");
        }
        return result;
    }
}
