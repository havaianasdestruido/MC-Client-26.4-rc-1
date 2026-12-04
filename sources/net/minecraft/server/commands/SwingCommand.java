package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.List;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.SwingAnimationArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.SwingAnimation;

/* loaded from: client (1).jar:net/minecraft/server/commands/SwingCommand.class */
public class SwingCommand {
    private static final SimpleCommandExceptionType ERROR_NO_LIVING_ENTITY = new SimpleCommandExceptionType(Component.translatable("commands.swing.failed.notliving"));
    private static final CommandResponseTracker.Messages<LivingEntity> RESPONSE_SWING = CommandResponseTracker.messages(ERROR_NO_LIVING_ENTITY, entity, i -> {
        return Component.translatable("commands.swing.success.single", entity.getDisplayName());
    }, entityCount, i2 -> {
        return Component.translatable("commands.swing.success.multiple", Integer.valueOf(entityCount));
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("swing").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).executes(c -> {
            return swing((CommandSourceStack) c.getSource(), List.of(((CommandSourceStack) c.getSource()).getEntityOrException()), InteractionHand.MAIN_HAND);
        }).then(Commands.argument("targets", EntityArgument.entities()).executes(c2 -> {
            return swing((CommandSourceStack) c2.getSource(), EntityArgument.getEntities(c2, "targets"), InteractionHand.MAIN_HAND);
        }).then(handSwing("mainhand", InteractionHand.MAIN_HAND)).then(handSwing("offhand", InteractionHand.OFF_HAND))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> handSwing(final String name, final InteractionHand hand) {
        return Commands.literal(name).executes(c -> {
            return swing((CommandSourceStack) c.getSource(), EntityArgument.getEntities(c, "targets"), hand);
        }).then(Commands.argument("animation", SwingAnimationArgument.swingAnimationType()).executes(c2 -> {
            return swing((CommandSourceStack) c2.getSource(), EntityArgument.getEntities(c2, "targets"), hand, SwingAnimationArgument.getSwingAnimationType(c2, "animation"), SwingAnimation.DEFAULT.duration());
        }).then(Commands.argument("duration", TimeArgument.time(1)).executes(c3 -> {
            return swing((CommandSourceStack) c3.getSource(), EntityArgument.getEntities(c3, "targets"), hand, SwingAnimationArgument.getSwingAnimationType(c3, "animation"), IntegerArgument.getInteger(c3, "duration"));
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int swing(final CommandSourceStack source, final Collection<? extends Entity> targets, final InteractionHand hand) throws CommandSyntaxException {
        return swing(source, targets, hand, SwingAnimation.DEFAULT.type(), SwingAnimation.DEFAULT.duration());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int swing(final CommandSourceStack source, final Collection<? extends Entity> targets, final InteractionHand hand, final SwingAnimationType animationType, final int duration) throws CommandSyntaxException {
        CommandResponseTracker<LivingEntity> tracker = CommandResponseTracker.create();
        SwingAnimation animation = new SwingAnimation(animationType, duration);
        for (Entity entity : targets) {
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                livingEntity.swing(hand, animation, true);
                tracker.track(livingEntity);
            }
        }
        return tracker.sendFeedback(source, true, RESPONSE_SWING);
    }
}
