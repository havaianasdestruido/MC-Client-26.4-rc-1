package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.IntProvider;

/* loaded from: client (1).jar:net/minecraft/server/commands/WeatherCommand.class */
public class WeatherCommand {
    private static final int DEFAULT_TIME = -1;

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("weather").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("clear").executes(c -> {
            return setClear((CommandSourceStack) c.getSource(), -1);
        }).then(Commands.argument("duration", TimeArgument.time(1)).executes(c2 -> {
            return setClear((CommandSourceStack) c2.getSource(), IntegerArgument.getInteger(c2, "duration"));
        }))).then(Commands.literal("rain").executes(c3 -> {
            return setRain((CommandSourceStack) c3.getSource(), -1);
        }).then(Commands.argument("duration", TimeArgument.time(1)).executes(c4 -> {
            return setRain((CommandSourceStack) c4.getSource(), IntegerArgument.getInteger(c4, "duration"));
        }))).then(Commands.literal("thunder").executes(c5 -> {
            return setThunder((CommandSourceStack) c5.getSource(), -1);
        }).then(Commands.argument("duration", TimeArgument.time(1)).executes(c6 -> {
            return setThunder((CommandSourceStack) c6.getSource(), IntegerArgument.getInteger(c6, "duration"));
        }))));
    }

    private static int getDuration(final CommandSourceStack source, final int input, final IntProvider defaultDistribution) {
        if (input == -1) {
            return defaultDistribution.sample(source.getLevel().getRandom());
        }
        return input;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setClear(final CommandSourceStack source, final int duration) {
        source.getServer().setWeatherParameters(getDuration(source, duration, ServerLevel.RAIN_DELAY), 0, false, false);
        source.sendSuccess(() -> {
            return Component.translatable("commands.weather.set.clear");
        }, true);
        return duration;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setRain(final CommandSourceStack source, final int duration) {
        source.getServer().setWeatherParameters(0, getDuration(source, duration, ServerLevel.RAIN_DURATION), true, false);
        source.sendSuccess(() -> {
            return Component.translatable("commands.weather.set.rain");
        }, true);
        return duration;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setThunder(final CommandSourceStack source, final int duration) {
        source.getServer().setWeatherParameters(0, getDuration(source, duration, ServerLevel.THUNDER_DURATION), true, true);
        source.sendSuccess(() -> {
            return Component.translatable("commands.weather.set.thunder");
        }, true);
        return duration;
    }
}
