package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/ConditionalProvider.class */
public interface ConditionalProvider<Value extends Validatable> extends Validatable {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/ConditionalProvider$Factory.class */
    public interface Factory<Value extends Validatable, Self extends ConditionalProvider<Value>> {
        Self create(Holder<LootItemCondition> condition, Holder<Value> onTrue, Holder<Value> onFalse);
    }

    Holder<LootItemCondition> condition();

    Holder<Value> onTrue();

    Holder<Value> onFalse();

    static <Value extends Validatable, Self extends ConditionalProvider<Value>> MapCodec<Self> mapCodec(final Codec<Holder<Value>> valueCodec, final Holder<Value> defaultIfFalse, final Factory<Value, Self> factory) {
        return RecordCodecBuilder.mapCodec(i -> {
            Products.P3 group = i.group(LootItemCondition.CODEC.fieldOf("condition").forGetter((v0) -> {
                return v0.condition();
            }), valueCodec.fieldOf("on_true").forGetter((v0) -> {
                return v0.onTrue();
            }), valueCodec.optionalFieldOf("on_false", defaultIfFalse).forGetter((v0) -> {
                return v0.onFalse();
            }));
            Objects.requireNonNull(factory);
            return group.apply(i, this::create);
        });
    }

    default Holder<Value> selectValue(final LootContext context) {
        if (!condition().value().test(context)) {
            return onFalse();
        }
        return onTrue();
    }

    @Override // net.minecraft.world.level.storage.loot.Validatable
    default void validate(final ValidationContext context) {
        Validatable.validateHolder(context, "condition", condition());
        Boolean constantValue = condition().value().validateConstantConditions(context);
        boolean canBeTrue = constantValue != Boolean.FALSE;
        if (canBeTrue) {
            Validatable.validateHolder(context, "on_true", onTrue());
        }
        boolean canBeFalse = constantValue != Boolean.TRUE;
        if (canBeFalse) {
            Validatable.validateHolder(context, "on_false", onFalse());
        }
    }
}
