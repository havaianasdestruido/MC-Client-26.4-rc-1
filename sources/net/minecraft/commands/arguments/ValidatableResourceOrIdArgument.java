package net.minecraft.commands.arguments;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.Validatable;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/ValidatableResourceOrIdArgument.class */
public abstract class ValidatableResourceOrIdArgument<T extends Validatable> extends ResourceOrIdArgument<T, ValidationWrapper<T>> implements ValidatableArgument {
    private final ContextKeySet contextKeySet;

    @Override // net.minecraft.commands.arguments.ResourceOrIdArgument, net.minecraft.commands.arguments.SerializableArgument
    public abstract SerializableArgument.Type<? extends ValidatableResourceOrIdArgument<T>> type();

    /* JADX INFO: Access modifiers changed from: protected */
    public ValidatableResourceOrIdArgument(final ResourceKey<? extends Registry<T>> registryKey, final Codec<T> codec, final ContextKeySet contextKeySet) {
        super(registryKey, codec);
        this.contextKeySet = contextKeySet;
    }

    @Override // net.minecraft.commands.arguments.ValidatableArgument
    public ContextKeySet contextKeySet() {
        return this.contextKeySet;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T extends Validatable> ValidationWrapper<T> getResource(final CommandContext<?> context, final String name) {
        return (ValidationWrapper) context.getArgument(name, ValidationWrapper.class);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.commands.arguments.ResourceOrIdArgument
    public ValidationWrapper<T> convert(final ParseContext context, final Holder<T> raw) throws CommandSyntaxException {
        return context.getOrCreateValidationWrapper(raw, this.contextKeySet);
    }
}
