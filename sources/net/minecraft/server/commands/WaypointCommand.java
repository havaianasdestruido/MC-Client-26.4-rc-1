package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import java.util.HexFormat;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.HexColorArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.TeamColorArgument;
import net.minecraft.commands.arguments.WaypointArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.scores.TeamColor;
import net.minecraft.world.waypoints.Waypoint;
import net.minecraft.world.waypoints.WaypointStyleAsset;
import net.minecraft.world.waypoints.WaypointStyleAssets;
import net.minecraft.world.waypoints.WaypointTransmitter;

/* loaded from: client (1).jar:net/minecraft/server/commands/WaypointCommand.class */
public class WaypointCommand {
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("waypoint").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("list").executes(c -> {
            return listWaypoints((CommandSourceStack) c.getSource());
        })).then(Commands.literal("modify").then(Commands.argument("waypoint", EntityArgument.entity()).then(Commands.literal("color").then(Commands.argument("color", TeamColorArgument.teamColor()).executes(c2 -> {
            return setWaypointColor((CommandSourceStack) c2.getSource(), WaypointArgument.getWaypoint(c2, "waypoint"), TeamColorArgument.getTeamColor(c2, "color"));
        })).then(Commands.literal("hex").then(Commands.argument("color", HexColorArgument.hexColor()).executes(c3 -> {
            return setWaypointColor((CommandSourceStack) c3.getSource(), WaypointArgument.getWaypoint(c3, "waypoint"), HexColorArgument.getHexColor(c3, "color"));
        }))).then(Commands.literal("reset").executes(c4 -> {
            return resetWaypointColor((CommandSourceStack) c4.getSource(), WaypointArgument.getWaypoint(c4, "waypoint"));
        }))).then(Commands.literal("style").then(Commands.literal("reset").executes(c5 -> {
            return setWaypointStyle((CommandSourceStack) c5.getSource(), WaypointArgument.getWaypoint(c5, "waypoint"), WaypointStyleAssets.DEFAULT);
        })).then(Commands.literal("set").then(Commands.argument("style", IdentifierArgument.id()).executes(c6 -> {
            return setWaypointStyle((CommandSourceStack) c6.getSource(), WaypointArgument.getWaypoint(c6, "waypoint"), ResourceKey.create(WaypointStyleAssets.ROOT_ID, IdentifierArgument.getId(c6, "style")));
        })))))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setWaypointStyle(final CommandSourceStack source, final WaypointTransmitter waypoint, final ResourceKey<WaypointStyleAsset> style) {
        mutateIcon(source, waypoint, icon -> {
            icon.style = style;
        });
        source.sendSuccess(() -> {
            return Component.translatable("commands.waypoint.modify.style");
        }, false);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setWaypointColor(final CommandSourceStack source, final WaypointTransmitter waypoint, final TeamColor color) {
        mutateIcon(source, waypoint, icon -> {
            icon.color = Optional.of(Integer.valueOf(color.rgb()));
        });
        source.sendSuccess(() -> {
            return Component.translatable("commands.waypoint.modify.color", Component.literal(color.getSerializedName()).withColor(color.textColor()));
        }, false);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setWaypointColor(final CommandSourceStack source, final WaypointTransmitter waypoint, final Integer color) {
        mutateIcon(source, waypoint, icon -> {
            icon.color = Optional.of(color);
        });
        source.sendSuccess(() -> {
            return Component.translatable("commands.waypoint.modify.color", Component.literal(HexFormat.of().withUpperCase().toHexDigits(ARGB.color(0, color.intValue()), 6)).withColor(color.intValue()));
        }, false);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int resetWaypointColor(final CommandSourceStack source, final WaypointTransmitter waypoint) {
        mutateIcon(source, waypoint, icon -> {
            icon.color = Optional.empty();
        });
        source.sendSuccess(() -> {
            return Component.translatable("commands.waypoint.modify.color.reset");
        }, false);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int listWaypoints(final CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        Set<WaypointTransmitter> waypoints = level.getWaypointManager().transmitters();
        String dimension = level.dimension().identifier().toString();
        if (waypoints.isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.waypoint.list.empty", dimension);
            }, false);
            return 0;
        }
        Component waypointNames = ComponentUtils.formatList(waypoints.stream().map(transmitter -> {
            if (transmitter instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) transmitter;
                BlockPos pos = livingEntity.blockPosition();
                return livingEntity.getFeedbackDisplayName().copy().withStyle(s -> {
                    return s.withClickEvent(new ClickEvent.SuggestCommand("/execute in " + dimension + " run tp @s " + pos.getX() + " " + pos.getY() + " " + pos.getZ())).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.coordinates.tooltip"))).withColor(transmitter.waypointIcon().color.orElse(-1).intValue());
                });
            }
            return Component.literal(transmitter.toString());
        }).toList(), Function.identity());
        source.sendSuccess(() -> {
            return Component.translatable("commands.waypoint.list.success", Integer.valueOf(waypoints.size()), dimension, waypointNames);
        }, false);
        return waypoints.size();
    }

    private static void mutateIcon(final CommandSourceStack source, final WaypointTransmitter waypoint, final Consumer<Waypoint.Icon> iconConsumer) {
        ServerLevel level = source.getLevel();
        level.getWaypointManager().untrackWaypoint(waypoint);
        iconConsumer.accept(waypoint.waypointIcon());
        level.getWaypointManager().trackWaypoint(waypoint);
    }
}
