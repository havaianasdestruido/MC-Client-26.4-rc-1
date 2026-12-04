package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.scores.ScoreHolder;

/* loaded from: client (1).jar:net/minecraft/server/commands/RecipeCommand.class */
public class RecipeCommand {
    private static final SimpleCommandExceptionType ERROR_GIVE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.recipe.give.failed"));
    private static final SimpleCommandExceptionType ERROR_TAKE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.recipe.take.failed"));
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_LEARNABLE_RECIPE = SuggestionProviders.serverOnly(minecraftServer, context, builder -> {
        return ((SuggestionContext) context.getSource()).suggestRegistryElements(context, Registries.RECIPE, SuggestionContext.ElementSuggestionType.ELEMENTS, builder, r -> {
            return !r.isSpecial();
        });
    });
    private static final CommandResponseTracker.Messages<ServerPlayer> RESPONSE_GIVE = CommandResponseTracker.messages(ERROR_GIVE_FAILED, player, totalValue -> {
        return Component.translatable("commands.recipe.give.success.single", Integer.valueOf(totalValue), player.getDisplayName());
    }, playerCount, totalValue2 -> {
        return Component.translatable("commands.recipe.give.success.multiple", Integer.valueOf(totalValue2), Integer.valueOf(playerCount));
    });
    private static final CommandResponseTracker.Messages<ServerPlayer> RESPONSE_TAKE;

    static {
        SimpleCommandExceptionType simpleCommandExceptionType = ERROR_TAKE_FAILED;
        Objects.requireNonNull(simpleCommandExceptionType);
        RESPONSE_TAKE = CommandResponseTracker.messages(this::create, player, totalValue -> {
            return Component.translatable("commands.recipe.take.success.single", Integer.valueOf(totalValue), player.getDisplayName());
        }, playerCount, totalValue2 -> {
            return Component.translatable("commands.recipe.take.success.multiple", Integer.valueOf(totalValue2), Integer.valueOf(playerCount));
        });
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("recipe").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("give").then(Commands.argument("targets", EntityArgument.players()).then(Commands.argument("recipe", ResourceArgument.resource(Registries.RECIPE)).suggests(SUGGEST_LEARNABLE_RECIPE).executes(c -> {
            return giveRecipes((CommandSourceStack) c.getSource(), EntityArgument.getPlayers(c, "targets"), Collections.singleton(ResourceArgument.getLearnableRecipe(c, "recipe")));
        })).then(Commands.literal(ScoreHolder.WILDCARD_NAME).executes(c2 -> {
            return giveRecipes((CommandSourceStack) c2.getSource(), EntityArgument.getPlayers(c2, "targets"), ((CommandSourceStack) c2.getSource()).getServer().getRecipeManager().getLearnableRecipes());
        })))).then(Commands.literal("take").then(Commands.argument("targets", EntityArgument.players()).then(Commands.argument("recipe", ResourceArgument.resource(Registries.RECIPE)).suggests(SUGGEST_LEARNABLE_RECIPE).executes(c3 -> {
            return takeRecipes((CommandSourceStack) c3.getSource(), EntityArgument.getPlayers(c3, "targets"), Collections.singleton(ResourceArgument.getLearnableRecipe(c3, "recipe")));
        })).then(Commands.literal(ScoreHolder.WILDCARD_NAME).executes(c4 -> {
            return takeRecipes((CommandSourceStack) c4.getSource(), EntityArgument.getPlayers(c4, "targets"), ((CommandSourceStack) c4.getSource()).getServer().getRecipeManager().getLearnableRecipes());
        })))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int giveRecipes(final CommandSourceStack source, final Collection<ServerPlayer> players, final Collection<RecipeHolder<?>> recipes) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> response = CommandResponseTracker.create();
        for (ServerPlayer player : players) {
            response.track((CommandResponseTracker<ServerPlayer>) player, player.awardRecipes(recipes));
        }
        return response.sendFeedback(source, true, RESPONSE_GIVE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int takeRecipes(final CommandSourceStack source, final Collection<ServerPlayer> players, final Collection<RecipeHolder<?>> recipes) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> response = CommandResponseTracker.create();
        for (ServerPlayer player : players) {
            response.track((CommandResponseTracker<ServerPlayer>) player, player.resetRecipes(recipes));
        }
        return response.sendFeedback(source, true, RESPONSE_TAKE);
    }
}
