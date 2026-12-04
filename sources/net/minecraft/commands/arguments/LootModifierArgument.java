package net.minecraft.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/LootModifierArgument.class */
public class LootModifierArgument extends ValidatableResourceOrIdArgument<LootItemFunction> {
    public static final SerializableArgument.Type<LootModifierArgument> TYPE = ValidatableArgument.codecWithValidation(LootModifierArgument::new);

    public LootModifierArgument(final ContextKeySet contextKeySet) {
        super(Registries.ITEM_MODIFIER, LootItemFunctions.DIRECT_CODEC, contextKeySet);
    }

    @Override // net.minecraft.commands.arguments.ValidatableResourceOrIdArgument, net.minecraft.commands.arguments.ResourceOrIdArgument, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<LootModifierArgument> type() {
        return TYPE;
    }

    public static ArgumentType<ValidationWrapper<LootItemFunction>> lootModifier(final ContextKeySet contextKeySet) {
        return new LootModifierArgument(contextKeySet).toBrigadier();
    }

    public static ValidationWrapper<LootItemFunction> getLootModifier(final CommandContext<?> context, final String name) {
        return getResource(context, name);
    }
}
