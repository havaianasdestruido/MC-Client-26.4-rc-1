package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.nio.file.Path;
import java.nio.file.Paths;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.util.DevUtil;
import net.minecraft.util.profiling.jfr.Environment;
import net.minecraft.util.profiling.jfr.JvmProfiler;

/* loaded from: client (1).jar:net/minecraft/server/commands/JfrCommand.class */
public class JfrCommand {
    private static final SimpleCommandExceptionType START_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.jfr.start.failed"));
    private static final DynamicCommandExceptionType DUMP_FAILED = new DynamicCommandExceptionType(message -> {
        return Component.translatableEscape("commands.jfr.dump.failed", message);
    });

    private JfrCommand() {
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("jfr").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS)).then(Commands.literal("start").executes(c -> {
            return startJfr((CommandSourceStack) c.getSource());
        })).then(Commands.literal("stop").executes(c2 -> {
            return stopJfr((CommandSourceStack) c2.getSource());
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int startJfr(final CommandSourceStack source) throws CommandSyntaxException {
        Environment env = Environment.from(source.getServer());
        if (!JvmProfiler.INSTANCE.start(env)) {
            throw START_FAILED.create();
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.jfr.started");
        }, false);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int stopJfr(final CommandSourceStack source) throws CommandSyntaxException {
        try {
            Path savedRecording = Paths.get(".", new String[0]).relativize(JvmProfiler.INSTANCE.stop().normalize());
            Path clipboardPath = (!source.getServer().isPublished() || DevUtil.IS_RUNNING_IN_IDE) ? savedRecording.toAbsolutePath() : savedRecording;
            Component fileText = Component.literal(savedRecording.toString()).withStyle(ChatFormatting.UNDERLINE).withStyle(style -> {
                return style.withClickEvent(new ClickEvent.CopyToClipboard(clipboardPath.toString())).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.copy.click")));
            });
            source.sendSuccess(() -> {
                return Component.translatable("commands.jfr.stopped", fileText);
            }, false);
            return 1;
        } catch (Throwable t) {
            throw DUMP_FAILED.create(t.getMessage());
        }
    }
}
