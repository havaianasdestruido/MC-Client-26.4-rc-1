package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Locale;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec2;

/* loaded from: client (1).jar:net/minecraft/server/commands/WorldBorderCommand.class */
public class WorldBorderCommand {
    private static final SimpleCommandExceptionType ERROR_SAME_CENTER = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.center.failed"));
    private static final SimpleCommandExceptionType ERROR_SAME_SIZE = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.set.failed.nochange"));
    private static final SimpleCommandExceptionType ERROR_TOO_SMALL = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.set.failed.small"));
    private static final SimpleCommandExceptionType ERROR_TOO_BIG = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.set.failed.big", Double.valueOf(5.9999968E7d)));
    private static final SimpleCommandExceptionType ERROR_TOO_FAR_OUT = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.set.failed.far", Double.valueOf(2.9999984E7d)));
    private static final SimpleCommandExceptionType ERROR_SAME_WARNING_TIME = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.warning.time.failed"));
    private static final SimpleCommandExceptionType ERROR_SAME_WARNING_DISTANCE = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.warning.distance.failed"));
    private static final SimpleCommandExceptionType ERROR_SAME_DAMAGE_BUFFER = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.damage.buffer.failed"));
    private static final SimpleCommandExceptionType ERROR_SAME_DAMAGE_AMOUNT = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.damage.amount.failed"));

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("worldborder").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("add").then(Commands.argument("distance", DoubleArgument.doubleArg(-5.9999968E7d, 5.9999968E7d)).executes(c -> {
            return setSize((CommandSourceStack) c.getSource(), ((CommandSourceStack) c.getSource()).getLevel().getWorldBorder().getSize() + DoubleArgument.getDouble(c, "distance"), 0L);
        }).then(Commands.argument("time", TimeArgument.time(0)).executes(c2 -> {
            return setSize((CommandSourceStack) c2.getSource(), ((CommandSourceStack) c2.getSource()).getLevel().getWorldBorder().getSize() + DoubleArgument.getDouble(c2, "distance"), ((CommandSourceStack) c2.getSource()).getLevel().getWorldBorder().getLerpTime() + IntegerArgument.getInteger(c2, "time"));
        })))).then(Commands.literal("set").then(Commands.argument("distance", DoubleArgument.doubleArg(-5.9999968E7d, 5.9999968E7d)).executes(c3 -> {
            return setSize((CommandSourceStack) c3.getSource(), DoubleArgument.getDouble(c3, "distance"), 0L);
        }).then(Commands.argument("time", TimeArgument.time(0)).executes(c4 -> {
            return setSize((CommandSourceStack) c4.getSource(), DoubleArgument.getDouble(c4, "distance"), IntegerArgument.getInteger(c4, "time"));
        })))).then(Commands.literal("center").then(Commands.argument("pos", Vec2Argument.vec2()).executes(c5 -> {
            return setCenter((CommandSourceStack) c5.getSource(), Vec2Argument.getVec2(c5, "pos"));
        }))).then(Commands.literal("damage").then(Commands.literal("amount").then(Commands.argument("damagePerBlock", FloatArgument.floatArg(0.0f)).executes(c6 -> {
            return setDamageAmount((CommandSourceStack) c6.getSource(), FloatArgument.getFloat(c6, "damagePerBlock"));
        }))).then(Commands.literal("buffer").then(Commands.argument("distance", FloatArgument.floatArg(0.0f)).executes(c7 -> {
            return setDamageBuffer((CommandSourceStack) c7.getSource(), FloatArgument.getFloat(c7, "distance"));
        })))).then(Commands.literal("get").executes(c8 -> {
            return getSize((CommandSourceStack) c8.getSource());
        })).then(Commands.literal("warning").then(Commands.literal("distance").then(Commands.argument("distance", IntegerArgument.integer(0)).executes(c9 -> {
            return setWarningDistance((CommandSourceStack) c9.getSource(), IntegerArgument.getInteger(c9, "distance"));
        }))).then(Commands.literal("time").then(Commands.argument("time", TimeArgument.time(0)).executes(c10 -> {
            return setWarningTime((CommandSourceStack) c10.getSource(), IntegerArgument.getInteger(c10, "time"));
        })))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setDamageBuffer(final CommandSourceStack source, final float distance) throws CommandSyntaxException {
        WorldBorder border = source.getLevel().getWorldBorder();
        if (border.getSafeZone() == distance) {
            throw ERROR_SAME_DAMAGE_BUFFER.create();
        }
        border.setSafeZone(distance);
        source.sendSuccess(() -> {
            return Component.translatable("commands.worldborder.damage.buffer.success", String.format(Locale.ROOT, "%.2f", Float.valueOf(distance)));
        }, true);
        return (int) distance;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setDamageAmount(final CommandSourceStack source, final float damagePerBlock) throws CommandSyntaxException {
        WorldBorder border = source.getLevel().getWorldBorder();
        if (border.getDamagePerBlock() == damagePerBlock) {
            throw ERROR_SAME_DAMAGE_AMOUNT.create();
        }
        border.setDamagePerBlock(damagePerBlock);
        source.sendSuccess(() -> {
            return Component.translatable("commands.worldborder.damage.amount.success", String.format(Locale.ROOT, "%.2f", Float.valueOf(damagePerBlock)));
        }, true);
        return (int) damagePerBlock;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setWarningTime(final CommandSourceStack source, final int ticks) throws CommandSyntaxException {
        WorldBorder border = source.getLevel().getWorldBorder();
        if (border.getWarningTime() == ticks) {
            throw ERROR_SAME_WARNING_TIME.create();
        }
        border.setWarningTime(ticks);
        source.sendSuccess(() -> {
            return Component.translatable("commands.worldborder.warning.time.success", formatTicksToSeconds(ticks));
        }, true);
        return ticks;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setWarningDistance(final CommandSourceStack source, final int distance) throws CommandSyntaxException {
        WorldBorder border = source.getLevel().getWorldBorder();
        if (border.getWarningBlocks() == distance) {
            throw ERROR_SAME_WARNING_DISTANCE.create();
        }
        border.setWarningBlocks(distance);
        source.sendSuccess(() -> {
            return Component.translatable("commands.worldborder.warning.distance.success", Integer.valueOf(distance));
        }, true);
        return distance;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getSize(final CommandSourceStack source) {
        double size = source.getLevel().getWorldBorder().getSize();
        source.sendSuccess(() -> {
            return Component.translatable("commands.worldborder.get", String.format(Locale.ROOT, "%.0f", Double.valueOf(size)));
        }, false);
        return Mth.floor(size + 0.5d);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setCenter(final CommandSourceStack source, final Vec2 center) throws CommandSyntaxException {
        WorldBorder border = source.getLevel().getWorldBorder();
        if (border.getCenterX() == center.x && border.getCenterZ() == center.y) {
            throw ERROR_SAME_CENTER.create();
        }
        if (Math.abs(center.x) > 2.9999984E7d || Math.abs(center.y) > 2.9999984E7d) {
            throw ERROR_TOO_FAR_OUT.create();
        }
        border.setCenter(center.x, center.y);
        source.sendSuccess(() -> {
            return Component.translatable("commands.worldborder.center.success", String.format(Locale.ROOT, "%.2f", Float.valueOf(center.x)), String.format(Locale.ROOT, "%.2f", Float.valueOf(center.y)));
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setSize(final CommandSourceStack source, final double distance, final long ticks) throws CommandSyntaxException {
        ServerLevel level = source.getLevel();
        WorldBorder border = level.getWorldBorder();
        double current = border.getSize();
        if (current == distance) {
            throw ERROR_SAME_SIZE.create();
        }
        if (distance < 1.0d) {
            throw ERROR_TOO_SMALL.create();
        }
        if (distance > 5.9999968E7d) {
            throw ERROR_TOO_BIG.create();
        }
        String formattedDistance = String.format(Locale.ROOT, "%.1f", Double.valueOf(distance));
        if (ticks > 0) {
            border.lerpSizeBetween(current, distance, ticks, level.getGameTime());
            if (distance > current) {
                source.sendSuccess(() -> {
                    return Component.translatable("commands.worldborder.set.grow", formattedDistance, formatTicksToSeconds(ticks));
                }, true);
            } else {
                source.sendSuccess(() -> {
                    return Component.translatable("commands.worldborder.set.shrink", formattedDistance, formatTicksToSeconds(ticks));
                }, true);
            }
        } else {
            border.setSize(distance);
            source.sendSuccess(() -> {
                return Component.translatable("commands.worldborder.set.immediate", formattedDistance);
            }, true);
        }
        return (int) (distance - current);
    }

    private static String formatTicksToSeconds(final long ticks) {
        return String.format(Locale.ROOT, "%.2f", Double.valueOf(ticks / 20.0d));
    }
}
