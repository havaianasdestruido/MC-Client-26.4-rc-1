package net.minecraft.world.level.storage.loot;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.ValidationContext;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/LootContextUser.class */
public interface LootContextUser extends Validatable {
    Set<ContextKey<?>> getRequiredParams();

    @Override // net.minecraft.world.level.storage.loot.Validatable
    default void validate(final ValidationContext context) {
        validateContextUsage(context);
    }

    default void validateContextUsage(final ValidationContext context) {
        Set<ContextKey<?>> allReferenced = getRequiredParams();
        Sets.SetView difference = Sets.difference(allReferenced, context.contextKeySet().allowed());
        if (!difference.isEmpty()) {
            context.reportProblem(new ValidationContext.ParametersNotProvidedProblem(difference));
        }
    }
}
