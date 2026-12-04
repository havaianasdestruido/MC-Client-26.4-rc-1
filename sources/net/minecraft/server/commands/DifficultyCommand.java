package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;

/* loaded from: client (1).jar:net/minecraft/server/commands/DifficultyCommand.class */
public class DifficultyCommand {
    private static final DynamicCommandExceptionType ERROR_ALREADY_SAME_DIFFICULTY = new DynamicCommandExceptionType(difficulty -> {
        return Component.translatableEscape("commands.difficulty.failure", difficulty);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        Difficulty[] values;
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("difficulty");
        for (Difficulty difficulty : Difficulty.values()) {
            command.then(Commands.literal(difficulty.getSerializedName()).executes(c -> {
                return setDifficulty((CommandSourceStack) c.getSource(), difficulty);
            }));
        }
        dispatcher.register(command.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).executes(c2 -> {
            Difficulty difficulty2 = ((CommandSourceStack) c2.getSource()).getLevel().getDifficulty();
            ((CommandSourceStack) c2.getSource()).sendSuccess(() -> {
                return Component.translatable("commands.difficulty.query", difficulty2.getDisplayName());
            }, false);
            return difficulty2.getId();
        }));
    }

    public static int setDifficulty(final CommandSourceStack source, final Difficulty difficulty) throws CommandSyntaxException {
        MinecraftServer server = source.getServer();
        if (server.getWorldData().getDifficulty() == difficulty) {
            throw ERROR_ALREADY_SAME_DIFFICULTY.create(difficulty.getDisplayName());
        }
        server.setDifficulty(difficulty, true);
        source.sendSuccess(() -> {
            return Component.translatable("commands.difficulty.success", difficulty.getDisplayName());
        }, true);
        return 0;
    }
}
