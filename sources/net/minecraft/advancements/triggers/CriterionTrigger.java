package net.minecraft.advancements.triggers;

import com.mojang.serialization.Codec;
import net.minecraft.advancements.CriterionTriggerInstance;

/* loaded from: client (1).jar:net/minecraft/advancements/triggers/CriterionTrigger.class */
public interface CriterionTrigger<T extends CriterionTriggerInstance> {
    Codec<T> codec();

    default Criterion<T> createCriterion(final T instance) {
        return new Criterion<>(this, instance);
    }
}
