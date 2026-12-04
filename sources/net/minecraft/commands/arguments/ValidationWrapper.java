package net.minecraft.commands.arguments;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/ValidationWrapper.class */
public class ValidationWrapper<T extends Validatable> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final SimpleCommandExceptionType ERROR_VALIDATION_FAILED = new SimpleCommandExceptionType(Component.translatable("argument.resource.validation_failed"));
    private final Holder<T> result;
    private final ContextKeySet contextKeySet;
    private boolean isValidated;

    private ValidationWrapper(final Holder<T> result, final ContextKeySet contextKeySet) {
        this.result = result;
        this.contextKeySet = contextKeySet;
    }

    public Optional<String> getRegisteredNameIfPresent() {
        return this.result.getRegisteredNameIfPresent();
    }

    public Holder<T> validateAndGet(final ContextKeySet expectedKeySet) throws CommandSyntaxException {
        if (expectedKeySet != this.contextKeySet) {
            throw new IllegalStateException("Invalid validation key set");
        }
        if (!this.isValidated) {
            validateStandAlone();
        }
        return this.result;
    }

    private void validate(final ProblemReporter problems) {
        ValidationContext context = new ValidationContext(problems, this.contextKeySet);
        Optional<ResourceKey<T>> maybeKey = this.result.unwrapKey();
        if (maybeKey.isPresent()) {
            ResourceKey<T> key = maybeKey.get();
            context = context.enterElement(new ProblemReporter.RootElementPathElement(key), key);
        }
        this.result.value().validate(context);
    }

    private void validateStandAlone() throws CommandSyntaxException {
        ProblemReporter.Collector problems = new ProblemReporter.Collector(true);
        validate(problems);
        if (problems.hasErrors()) {
            LOGGER.warn("Failed to validate {}: {}", this.result.getRegisteredName(), problems.getTreeReport());
            throw ERROR_VALIDATION_FAILED.create();
        } else {
            this.isValidated = true;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/ValidationWrapper$Provider.class */
    public interface Provider {
        public static final Provider IMMEDIATE = new Provider() { // from class: net.minecraft.commands.arguments.ValidationWrapper.Provider.1
            @Override // net.minecraft.commands.arguments.ValidationWrapper.Provider
            public <V extends Validatable> ValidationWrapper<V> getOrCreate(final Holder<V> element, final ContextKeySet contextKeySet) throws CommandSyntaxException {
                ValidationWrapper<V> result = new ValidationWrapper<>(element, contextKeySet);
                result.validateStandAlone();
                return result;
            }
        };
        public static final Provider LAZY = ValidationWrapper::new;

        <V extends Validatable> ValidationWrapper<V> getOrCreate(Holder<V> element, ContextKeySet contextKeySet) throws CommandSyntaxException;

        /* loaded from: client (1).jar:net/minecraft/commands/arguments/ValidationWrapper$Provider$Collecting.class */
        public static class Collecting implements Provider {
            private final Map<Holder<? extends Validatable>, HolderValidators<?>> values = new HashMap();

            @Override // net.minecraft.commands.arguments.ValidationWrapper.Provider
            public <V extends Validatable> ValidationWrapper<V> getOrCreate(final Holder<V> element, final ContextKeySet contextKeySet) throws CommandSyntaxException {
                return (ValidationWrapper<V>) this.values.computeIfAbsent(element, HolderValidators::new).getOrCreateWrapper(contextKeySet);
            }

            /* loaded from: client (1).jar:net/minecraft/commands/arguments/ValidationWrapper$Provider$Collecting$HolderValidators.class */
            private static class HolderValidators<V extends Validatable> {
                private final Holder<V> holder;
                private final Map<ContextKeySet, ValidationWrapper<V>> wrappers = new HashMap();

                private HolderValidators(final Holder<V> holder) {
                    this.holder = holder;
                }

                public ValidationWrapper<V> getOrCreateWrapper(final ContextKeySet contextKeySet) {
                    return this.wrappers.computeIfAbsent(contextKeySet, this::createWrapper);
                }

                private ValidationWrapper<V> createWrapper(final ContextKeySet contextKeySet) {
                    return new ValidationWrapper<>(this.holder, contextKeySet);
                }

                public void validateAll(final ProblemReporter problems) {
                    for (ValidationWrapper<V> value : this.wrappers.values()) {
                        value.validate(problems);
                    }
                }

                public void markAllAsValidated() {
                    for (ValidationWrapper<V> value : this.wrappers.values()) {
                        ((ValidationWrapper) value).isValidated = true;
                    }
                }
            }

            public void validateAll(final ProblemReporter.Collector problemReporter) {
                for (HolderValidators<?> value : this.values.values()) {
                    value.validateAll(problemReporter);
                }
                if (!problemReporter.hasErrors()) {
                    for (HolderValidators<?> value2 : this.values.values()) {
                        value2.markAllAsValidated();
                    }
                }
            }
        }
    }
}
