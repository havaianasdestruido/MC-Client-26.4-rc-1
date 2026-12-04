package net.minecraft.advancements.predicates;

import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.predicates.DataComponentPredicate;

/* loaded from: client (1).jar:net/minecraft/advancements/predicates/SingleComponentItemPredicate.class */
public interface SingleComponentItemPredicate<T> extends DataComponentPredicate {
    DataComponentType<T> componentType();

    boolean matches(T value);

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.core.component.predicates.DataComponentPredicate
    default boolean matches(final DataComponentGetter components) {
        Object obj = components.get(componentType());
        return obj != null && matches((SingleComponentItemPredicate<T>) obj);
    }
}
