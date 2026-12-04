package net.minecraft.world.level.storage.loot;

import com.mojang.serialization.DataResult;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/Validatable.class */
public interface Validatable {
    void validate(ValidationContext context);

    static void validate(final ValidationContext context, final String name, final Validatable v) {
        v.validate(context.forField(name));
    }

    static void validate(final ValidationContext context, final String name, final Optional<? extends Validatable> optional) {
        optional.ifPresent(v -> {
            v.validate(context.forField(name));
        });
    }

    static void validateHolder(final ValidationContext context, final Holder<? extends Validatable> holder) {
        ValidationContext elementContext;
        if (holder instanceof Holder.Reference) {
            Holder.Reference<?> reference = (Holder.Reference) holder;
            ResourceKey<?> id = reference.key();
            if (context.hasVisitedElement(id)) {
                context.reportProblem(new ValidationContext.RecursiveElementReferenceProblem(id));
                return;
            }
            elementContext = context.enterElement(new ProblemReporter.ElementReferencePathElement(id), id);
        } else {
            elementContext = context;
        }
        holder.value().validate(elementContext);
    }

    static void validateHolder(final ValidationContext context, final String name, final Holder<? extends Validatable> holder) {
        validateHolder(context.forField(name), holder);
    }

    static void validateHolder(final ValidationContext context, final String name, final Optional<? extends Holder<? extends Validatable>> optional) {
        optional.ifPresent(v -> {
            validateHolder(context, name, v);
        });
    }

    static void validateConditionHolder(final ValidationContext context, final String name, final Holder<? extends LootItemCondition> holder) {
        validateHolder(context.forField(name), holder);
        holder.value().validateConstantConditions(context);
    }

    static boolean validateIfConditionCanPass(final ValidationContext context, final String name, final Holder<? extends LootItemCondition> holder) {
        validateHolder(context.forField(name), holder);
        return holder.value().canPass(context);
    }

    static boolean validateIfConditionCanPass(final ValidationContext context, final String name, final Optional<? extends Holder<? extends LootItemCondition>> optional) {
        if (optional.isEmpty()) {
            return true;
        }
        return validateIfConditionCanPass(context, name, optional.get());
    }

    static void validateConditionHolder(final ValidationContext context, final String name, final Optional<? extends Holder<? extends LootItemCondition>> optional) {
        optional.ifPresent(v -> {
            validateConditionHolder(context, name, v);
        });
    }

    static void validateHolder(final ValidationContext context, final String name, final List<? extends Holder<? extends Validatable>> list) {
        for (int i = 0; i < list.size(); i++) {
            list.get(i).value().validate(context.forIndexedField(name, i));
        }
    }

    static void validateHolderSet(final ValidationContext context, final String name, final HolderSet<? extends Validatable> holderSet, final int minSize) {
        ValidationContext namedContext = context.forField(name);
        validateHolderSet(namedContext, holderSet);
        if (holderSet.size() < minSize) {
            namedContext.reportProblem(new ValidationContext.MinBoundsProblem(minSize));
        }
    }

    static void validateHolderSet(final ValidationContext context, final String name, final HolderSet<? extends Validatable> holderSet) {
        validateHolderSet(context.forField(name), holderSet);
    }

    private static void validateHolderSet(final ValidationContext context, final HolderSet<? extends Validatable> holderSet) {
        ValidationContext collectionContext;
        if (!holderSet.isBound()) {
            return;
        }
        if (holderSet instanceof HolderSet.Named) {
            HolderSet.Named<?> reference = (HolderSet.Named) holderSet;
            TagKey<?> id = reference.key();
            if (context.hasVisitedTag(id)) {
                context.reportProblem(new ValidationContext.RecursiveTagReferenceProblem(id));
                return;
            }
            collectionContext = context.enterTag(new ProblemReporter.CollectionReferencePathElement(id), id);
        } else {
            collectionContext = context;
        }
        for (int i = 0; i < holderSet.size(); i++) {
            validateHolder(collectionContext.forChild(new ProblemReporter.IndexedPathElement(i)), holderSet.get(i));
        }
    }

    static void validate(final ValidationContext context, final String name, final List<? extends Validatable> list) {
        for (int i = 0; i < list.size(); i++) {
            list.get(i).validate(context.forIndexedField(name, i));
        }
    }

    static void validate(final ValidationContext context, final List<? extends Validatable> list) {
        for (int i = 0; i < list.size(); i++) {
            list.get(i).validate(context.forChild(new ProblemReporter.IndexedPathElement(i)));
        }
    }

    static <T extends Validatable> Function<T, DataResult<T>> validatorForContext(final ContextKeySet params) {
        return v -> {
            ProblemReporter.Collector problemCollector = new ProblemReporter.Collector(true);
            ValidationContext validationContext = new ValidationContext(problemCollector, params);
            v.validate(validationContext);
            if (problemCollector.hasErrors()) {
                return DataResult.error(() -> {
                    return "Validation error: " + problemCollector.getReport();
                });
            }
            return DataResult.success(v);
        };
    }

    static <T extends Validatable> Function<List<T>, DataResult<List<T>>> listValidatorForContext(final ContextKeySet params) {
        return v -> {
            ProblemReporter.Collector problemCollector = new ProblemReporter.Collector(true);
            ValidationContext validationContext = new ValidationContext(problemCollector, params);
            validate(validationContext, v);
            if (problemCollector.hasErrors()) {
                return DataResult.error(() -> {
                    return "Validation error: " + problemCollector.getReport();
                });
            }
            return DataResult.success(v);
        };
    }
}
