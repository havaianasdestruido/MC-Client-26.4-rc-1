package net.minecraft.server.commands;

import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.chase.ChaseClient;
import net.minecraft.server.chase.ChaseServer;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/commands/ChaseCommand.class */
public class ChaseCommand {
    private static final String DEFAULT_CONNECT_HOST = "localhost";
    private static final String DEFAULT_BIND_ADDRESS = "0.0.0.0";
    private static final int DEFAULT_PORT = 10000;
    private static final int BROADCAST_INTERVAL_MS = 100;
    private static ChaseServer chaseServer;
    private static ChaseClient chaseClient;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final BiMap<String, ResourceKey<Level>> DIMENSION_NAMES = ImmutableBiMap.of("o", Level.OVERWORLD, "n", Level.NETHER, "e", Level.END);

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("chase").then(Commands.literal("follow").then(Commands.argument("host", StringArgument.string()).executes(c -> {
            return follow((CommandSourceStack) c.getSource(), StringArgument.getString(c, "host"), 10000);
        }).then(Commands.argument("port", IntegerArgument.integer(1, 65535)).executes(c2 -> {
            return follow((CommandSourceStack) c2.getSource(), StringArgument.getString(c2, "host"), IntegerArgument.getInteger(c2, "port"));
        }))).executes(c3 -> {
            return follow((CommandSourceStack) c3.getSource(), DEFAULT_CONNECT_HOST, 10000);
        })).then(Commands.literal("lead").then(Commands.argument("bind_address", StringArgument.string()).executes(c4 -> {
            return lead((CommandSourceStack) c4.getSource(), StringArgument.getString(c4, "bind_address"), 10000);
        }).then(Commands.argument("port", IntegerArgument.integer(1024, 65535)).executes(c5 -> {
            return lead((CommandSourceStack) c5.getSource(), StringArgument.getString(c5, "bind_address"), IntegerArgument.getInteger(c5, "port"));
        }))).executes(c6 -> {
            return lead((CommandSourceStack) c6.getSource(), DEFAULT_BIND_ADDRESS, 10000);
        })).then(Commands.literal("stop").executes(c7 -> {
            return stop((CommandSourceStack) c7.getSource());
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int stop(final CommandSourceStack source) {
        if (chaseClient != null) {
            chaseClient.stop();
            source.sendSuccess(() -> {
                return Component.literal("You have now stopped chasing");
            }, false);
            chaseClient = null;
        }
        if (chaseServer != null) {
            chaseServer.stop();
            source.sendSuccess(() -> {
                return Component.literal("You are no longer being chased");
            }, false);
            chaseServer = null;
            return 0;
        }
        return 0;
    }

    private static boolean alreadyRunning(final CommandSourceStack source) {
        if (chaseServer != null) {
            source.sendFailure(Component.literal("Chase server is already running. Stop it using /chase stop"));
            return true;
        } else if (chaseClient != null) {
            source.sendFailure(Component.literal("You are already chasing someone. Stop it using /chase stop"));
            return true;
        } else {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int lead(final CommandSourceStack source, final String serverBindAddress, final int port) {
        if (alreadyRunning(source)) {
            return 0;
        }
        chaseServer = new ChaseServer(serverBindAddress, port, source.getServer().getPlayerList(), 100);
        try {
            chaseServer.start();
            source.sendSuccess(() -> {
                return Component.literal("Chase server is now running on port " + port + ". Clients can follow you using /chase follow <ip> <port>");
            }, false);
            return 0;
        } catch (IOException e) {
            LOGGER.error("Failed to start chase server", e);
            source.sendFailure(Component.literal("Failed to start chase server on port " + port));
            chaseServer = null;
            return 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int follow(final CommandSourceStack source, final String host, final int port) {
        if (alreadyRunning(source)) {
            return 0;
        }
        chaseClient = new ChaseClient(host, port, source.getServer());
        chaseClient.start();
        source.sendSuccess(() -> {
            return Component.literal("You are now chasing " + host + ":" + port + ". If that server does '/chase lead' then you will automatically go to the same position. Use '/chase stop' to stop chasing.");
        }, false);
        return 0;
    }
}
