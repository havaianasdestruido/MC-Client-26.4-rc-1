package net.minecraft.server.commands;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/server/commands/EffectCommands.class */
public class EffectCommands {
    private static final Dynamic2CommandExceptionType ERROR_GIVE_FAILED = new Dynamic2CommandExceptionType(effectCount, name -> {
        return Component.translatableEscape("commands.effect.give.failed.single", effectCount, name);
    });
    private static final Dynamic2CommandExceptionType ERROR_GIVE_FAILED_MULTIPLE = new Dynamic2CommandExceptionType(effectCount, entityCount -> {
        return Component.translatableEscape("commands.effect.give.failed.multiple", effectCount, entityCount);
    });
    private static final SimpleCommandExceptionType ERROR_CLEAR_EVERYTHING_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.effect.clear.everything.failed"));
    private static final DynamicCommandExceptionType ERROR_CLEAR_SPECIFIC_FAILED = new DynamicCommandExceptionType(name -> {
        return Component.translatableEscape("commands.effect.clear.specific.failed.single", name);
    });
    private static final DynamicCommandExceptionType ERROR_CLEAR_SPECIFIC_FAILED_MULTIPLE = new DynamicCommandExceptionType(entityCount -> {
        return Component.translatableEscape("commands.effect.clear.specific.failed.multiple", entityCount);
    });
    private static final SimpleCommandExceptionType ERROR_NO_EFFECTS = new SimpleCommandExceptionType(Component.translatable("commands.effect.no_effects"));
    private static final CommandResponseTracker.Messages<Entity> RESPONSE_GIVE = CommandResponseTracker.messages(entity, effectCount -> {
        return Component.translatable("commands.effect.give.success.single", Integer.valueOf(effectCount), entity.getDisplayName());
    }, entityCount, effectCount2 -> {
        return Component.translatable("commands.effect.give.success.multiple", Integer.valueOf(effectCount2), Integer.valueOf(entityCount));
    });
    private static final CommandResponseTracker.Messages<Entity> RESPONSE_CLEAR_ALL = CommandResponseTracker.messages(ERROR_CLEAR_EVERYTHING_FAILED, entity, i -> {
        return Component.translatable("commands.effect.clear.everything.success.single", entity.getDisplayName());
    }, entityCount, i2 -> {
        return Component.translatable("commands.effect.clear.everything.success.multiple", Integer.valueOf(entityCount));
    });
    private static final CommandResponseTracker.Messages<Entity> RESPONSE_CLEAR_SINGLE = CommandResponseTracker.messages(entity, effectCount -> {
        return Component.translatable("commands.effect.clear.specific.success.single", Integer.valueOf(effectCount), entity.getDisplayName());
    }, entityCount, effectCount2 -> {
        return Component.translatable("commands.effect.clear.specific.success.multiple", Integer.valueOf(effectCount2), Integer.valueOf(entityCount));
    });
    private static final CommandResponseTracker.DispatchWithArg<CommandSyntaxException, Entity, Integer> ERROR_DISPATCH_GIVE = new CommandResponseTracker.DispatchWithArg<>(entity, i, effectCount -> {
        return ERROR_GIVE_FAILED.create(effectCount, entity.getDisplayName());
    }, entityCount, i2, effectCount2 -> {
        return ERROR_GIVE_FAILED_MULTIPLE.create(effectCount2, Integer.valueOf(entityCount));
    });
    private static final CommandResponseTracker.Dispatch<CommandSyntaxException, Entity> ERROR_DISPATCH_CLEAR = new CommandResponseTracker.Dispatch<>(entity, i -> {
        return ERROR_CLEAR_SPECIFIC_FAILED.create(entity.getDisplayName());
    }, entityCount, i2 -> {
        return ERROR_CLEAR_SPECIFIC_FAILED_MULTIPLE.create(Integer.valueOf(entityCount));
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("effect").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("clear").executes(c -> {
            return clearEffects((CommandSourceStack) c.getSource(), ImmutableList.of(((CommandSourceStack) c.getSource()).getEntityOrException()));
        }).then(Commands.argument("targets", EntityArgument.entities()).executes(c2 -> {
            return clearEffects((CommandSourceStack) c2.getSource(), EntityArgument.getEntities(c2, "targets"));
        }).then(Commands.argument("effect", ResourceOrTagArgument.resourceOrTag(Registries.MOB_EFFECT)).executes(c3 -> {
            return clearEffect((CommandSourceStack) c3.getSource(), EntityArgument.getEntities(c3, "targets"), getMobEffect(c3, "effect"));
        })))).then(Commands.literal("give").then(Commands.argument("targets", EntityArgument.entities()).then(Commands.argument("effect", ResourceOrTagArgument.resourceOrTag(Registries.MOB_EFFECT)).executes(c4 -> {
            return giveEffect((CommandSourceStack) c4.getSource(), EntityArgument.getEntities(c4, "targets"), getMobEffect(c4, "effect"), null, 0, true);
        }).then(Commands.argument("seconds", IntegerArgument.integer(1, SharedConstants.MAX_CHAINED_NEIGHBOR_UPDATES)).executes(c5 -> {
            return giveEffect((CommandSourceStack) c5.getSource(), EntityArgument.getEntities(c5, "targets"), getMobEffect(c5, "effect"), Integer.valueOf(IntegerArgument.getInteger(c5, "seconds")), 0, true);
        }).then(Commands.argument("amplifier", IntegerArgument.integer(0, 255)).executes(c6 -> {
            return giveEffect((CommandSourceStack) c6.getSource(), EntityArgument.getEntities(c6, "targets"), getMobEffect(c6, "effect"), Integer.valueOf(IntegerArgument.getInteger(c6, "seconds")), IntegerArgument.getInteger(c6, "amplifier"), true);
        }).then(Commands.argument("hideParticles", BooleanArgument.bool()).executes(c7 -> {
            return giveEffect((CommandSourceStack) c7.getSource(), EntityArgument.getEntities(c7, "targets"), getMobEffect(c7, "effect"), Integer.valueOf(IntegerArgument.getInteger(c7, "seconds")), IntegerArgument.getInteger(c7, "amplifier"), !BooleanArgument.getBool(c7, "hideParticles"));
        })))).then(Commands.literal("infinite").executes(c8 -> {
            return giveEffect((CommandSourceStack) c8.getSource(), EntityArgument.getEntities(c8, "targets"), getMobEffect(c8, "effect"), -1, 0, true);
        }).then(Commands.argument("amplifier", IntegerArgument.integer(0, 255)).executes(c9 -> {
            return giveEffect((CommandSourceStack) c9.getSource(), EntityArgument.getEntities(c9, "targets"), getMobEffect(c9, "effect"), -1, IntegerArgument.getInteger(c9, "amplifier"), true);
        }).then(Commands.argument("hideParticles", BooleanArgument.bool()).executes(c10 -> {
            return giveEffect((CommandSourceStack) c10.getSource(), EntityArgument.getEntities(c10, "targets"), getMobEffect(c10, "effect"), -1, IntegerArgument.getInteger(c10, "amplifier"), !BooleanArgument.getBool(c10, "hideParticles"));
        }))))))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int giveEffect(final CommandSourceStack source, final Collection<? extends Entity> entities, final ResourceOrTagArgument.Result<MobEffect> elementOrTag, final Integer seconds, final int amplifier, final boolean particles) throws CommandSyntaxException {
        Iterable<Holder<MobEffect>> effects = iterableResult(elementOrTag);
        int effectCount = Iterables.size(effects);
        if (effectCount == 0) {
            throw ERROR_NO_EFFECTS.create();
        }
        CommandResponseTracker<Entity> tracker = CommandResponseTracker.create();
        for (Entity entity : entities) {
            int addedEffects = 0;
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                addedEffects = addEffects(effects, livingEntity, source.getEntity(), seconds, amplifier, particles);
            }
            tracker.track((CommandResponseTracker<Entity>) entity, addedEffects);
        }
        if (tracker.totalValue() == 0) {
            throw ((CommandSyntaxException) tracker.dispatch(CommandResponseTracker.ElementType.ANY, ERROR_DISPATCH_GIVE, Integer.valueOf(effectCount)));
        }
        return tracker.sendFeedback(source, true, RESPONSE_GIVE);
    }

    private static int addEffects(final Iterable<Holder<MobEffect>> effects, final LivingEntity target, final Entity source, final Integer seconds, final int amplifier, final boolean particles) {
        int applied = 0;
        for (Holder<MobEffect> effect : effects) {
            int duration = computeDurationInTicks(seconds, effect.value());
            MobEffectInstance instance = new MobEffectInstance(effect, duration, amplifier, false, particles);
            if (target.addEffect(instance, source)) {
                applied++;
            }
        }
        return applied;
    }

    private static int computeDurationInTicks(final Integer seconds, final MobEffect effect) {
        if (seconds != null) {
            if (effect.isInstantaneous()) {
                return seconds.intValue();
            }
            if (seconds.intValue() == -1) {
                return -1;
            }
            return seconds.intValue() * 20;
        } else if (effect.isInstantaneous()) {
            return 1;
        } else {
            return 600;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int clearEffects(final CommandSourceStack source, final Collection<? extends Entity> entities) throws CommandSyntaxException {
        CommandResponseTracker<Entity> tracker = CommandResponseTracker.create();
        for (Entity entity : entities) {
            boolean allRemoved = false;
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                allRemoved = livingEntity.removeAllEffects();
            }
            tracker.track((CommandResponseTracker<Entity>) entity, allRemoved);
        }
        return tracker.sendFeedback(source, true, RESPONSE_CLEAR_ALL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int clearEffect(final CommandSourceStack source, final Collection<? extends Entity> entities, final ResourceOrTagArgument.Result<MobEffect> elementOrTag) throws CommandSyntaxException {
        Iterable<Holder<MobEffect>> effects = iterableResult(elementOrTag);
        int effectCount = Iterables.size(effects);
        if (effectCount == 0) {
            throw ERROR_NO_EFFECTS.create();
        }
        CommandResponseTracker<Entity> tracker = CommandResponseTracker.create();
        for (Entity entity : entities) {
            int removedEffects = 0;
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                removedEffects = removeEffects(effects, livingEntity);
            }
            tracker.track((CommandResponseTracker<Entity>) entity, removedEffects);
        }
        if (tracker.totalValue() == 0) {
            throw ((CommandSyntaxException) tracker.dispatch(CommandResponseTracker.ElementType.ANY, ERROR_DISPATCH_CLEAR));
        }
        return tracker.sendFeedback(source, true, RESPONSE_CLEAR_SINGLE);
    }

    private static int removeEffects(final Iterable<Holder<MobEffect>> effects, final LivingEntity target) {
        int removed = 0;
        for (Holder<MobEffect> effect : effects) {
            if (target.removeEffect(effect)) {
                removed++;
            }
        }
        return removed;
    }

    private static ResourceOrTagArgument.Result<MobEffect> getMobEffect(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return ResourceOrTagArgument.getResourceOrTag(context, name, Registries.MOB_EFFECT);
    }

    private static Iterable<Holder<MobEffect>> iterableResult(final ResourceOrTagArgument.Result<MobEffect> elementOrTag) {
        return (Iterable) elementOrTag.unwrap().map((v0) -> {
            return List.of(v0);
        }, set -> {
            return set;
        });
    }
}
