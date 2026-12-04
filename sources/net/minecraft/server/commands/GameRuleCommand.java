package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/server/commands/GameRuleCommand.class */
public class GameRuleCommand {
    private static final Dynamic2CommandExceptionType ERROR_GAME_RULE_NOT_SET = new Dynamic2CommandExceptionType(gameRule, value -> {
        return Component.translatableEscape("commands.gamerule.not_set", gameRule, value);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        final LiteralArgumentBuilder<CommandSourceStack> base = Commands.literal("gamerule").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS));
        new GameRules(context.enabledFeatures()).visitGameRuleTypes(new GameRuleTypeVisitor() { // from class: net.minecraft.server.commands.GameRuleCommand.1
            @Override // net.minecraft.world.level.gamerules.GameRuleTypeVisitor
            public <T> void visit(final GameRule<T> gameRule) {
                LiteralArgumentBuilder<CommandSourceStack> unqualified = Commands.literal(gameRule.id());
                LiteralArgumentBuilder<CommandSourceStack> qualified = Commands.literal(gameRule.getIdentifier().toString());
                base.then(GameRuleCommand.buildRuleArguments(gameRule, unqualified)).then(GameRuleCommand.buildRuleArguments(gameRule, qualified));
            }
        });
        dispatcher.register(base);
    }

    private static <T> LiteralArgumentBuilder<CommandSourceStack> buildRuleArguments(final GameRule<T> gameRule, final LiteralArgumentBuilder<CommandSourceStack> ruleLiteral) {
        return ruleLiteral.executes(c -> {
            return queryRule((CommandSourceStack) c.getSource(), gameRule);
        }).then(Commands.argument("value", gameRule.argument()).executes(c2 -> {
            return setRule(c2, gameRule);
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public static <T> int setRule(final CommandContext<CommandSourceStack> context, final GameRule<T> gameRule) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack) context.getSource();
        Object argument = context.getArgument("value", gameRule.valueClass());
        GameRules gameRules = source.getLevel().getGameRules();
        String seralizedValue = gameRule.serialize(argument);
        if (gameRules.get(gameRule).equals(argument)) {
            throw ERROR_GAME_RULE_NOT_SET.create(gameRule, seralizedValue);
        }
        gameRules.set(gameRule, argument, ((CommandSourceStack) context.getSource()).getServer());
        source.sendSuccess(() -> {
            return Component.translatable("commands.gamerule.set", gameRule.id(), seralizedValue);
        }, true);
        return gameRule.getCommandResult(argument);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public static <T> int queryRule(final CommandSourceStack source, final GameRule<T> gameRule) {
        Object obj = source.getLevel().getGameRules().get(gameRule);
        source.sendSuccess(() -> {
            return Component.translatable("commands.gamerule.query", gameRule.id(), gameRule.serialize(obj));
        }, false);
        return gameRule.getCommandResult(obj);
    }
}
