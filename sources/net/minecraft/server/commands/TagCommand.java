package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/server/commands/TagCommand.class */
public class TagCommand {
    private static final SimpleCommandExceptionType ERROR_ADD_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.tag.add.failed"));
    private static final SimpleCommandExceptionType ERROR_REMOVE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.tag.remove.failed"));
    private static final CommandResponseTracker.Messages<Entity> RESPONSE_NO_TAGS = CommandResponseTracker.messages(entity, i -> {
        return Component.translatable("commands.tag.list.single.empty", entity.getDisplayName());
    }, entityCount, i2 -> {
        return Component.translatable("commands.tag.list.multiple.empty", Integer.valueOf(entityCount));
    });
    private static final CommandResponseTracker.MessagesWithArg<Entity, String> RESPONSE_REMOVE = CommandResponseTracker.messages(ERROR_REMOVE_FAILED, entity, i, name -> {
        return Component.translatable("commands.tag.remove.success.single", name, entity.getDisplayName());
    }, entityCount, i2, name2 -> {
        return Component.translatable("commands.tag.remove.success.multiple", name2, Integer.valueOf(entityCount));
    });
    private static final CommandResponseTracker.MessagesWithArg<Entity, String> RESPONSE_ADD = CommandResponseTracker.messages(ERROR_ADD_FAILED, entity, i, name -> {
        return Component.translatable("commands.tag.add.success.single", name, entity.getDisplayName());
    }, entityCount, i2, name2 -> {
        return Component.translatable("commands.tag.add.success.multiple", name2, Integer.valueOf(entityCount));
    });
    private static final CommandResponseTracker.MessagesWithArg<Entity, Set<String>> RESPONSE_LIST = CommandResponseTracker.messages(entity, i, tags -> {
        return Component.translatable("commands.tag.list.single.success", entity.getDisplayName(), Integer.valueOf(tags.size()), ComponentUtils.formatList(tags));
    }, entityCount, i2, tags2 -> {
        return Component.translatable("commands.tag.list.multiple.success", Integer.valueOf(entityCount), Integer.valueOf(tags2.size()), ComponentUtils.formatList(tags2));
    });

    private static SuggestionProvider<CommandSourceStack> suggestEntityTags() {
        return SuggestionProviders.serverOnly(server, context, builder -> {
            return SuggestionContext.suggest(getTags(EntityArgument.getSuggestedEntities(server, context, "targets")), builder);
        });
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("tag").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument("targets", EntityArgument.entities()).then(Commands.literal("add").then(Commands.argument(JigsawBlockEntity.NAME, StringArgument.word()).executes(c -> {
            return addTag((CommandSourceStack) c.getSource(), EntityArgument.getEntities(c, "targets"), StringArgument.getString(c, JigsawBlockEntity.NAME));
        }))).then(Commands.literal("remove").then(Commands.argument(JigsawBlockEntity.NAME, StringArgument.word()).suggests(suggestEntityTags()).executes(c2 -> {
            return removeTag((CommandSourceStack) c2.getSource(), EntityArgument.getEntities(c2, "targets"), StringArgument.getString(c2, JigsawBlockEntity.NAME));
        }))).then(Commands.literal("list").executes(c3 -> {
            return listTags((CommandSourceStack) c3.getSource(), EntityArgument.getEntities(c3, "targets"));
        }))));
    }

    private static Stream<String> getTags(final Stream<? extends Entity> entities) {
        return entities.flatMap(e -> {
            return e.entityTags().stream();
        }).distinct();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int addTag(final CommandSourceStack source, final Collection<? extends Entity> targets, final String name) throws CommandSyntaxException {
        CommandResponseTracker<Entity> response = CommandResponseTracker.create();
        for (Entity entity : targets) {
            response.track((CommandResponseTracker<Entity>) entity, entity.addTag(name));
        }
        return response.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super Entity, CommandResponseTracker.MessagesWithArg<Entity, String>>) RESPONSE_ADD, (CommandResponseTracker.MessagesWithArg<Entity, String>) name);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int removeTag(final CommandSourceStack source, final Collection<? extends Entity> targets, final String name) throws CommandSyntaxException {
        CommandResponseTracker<Entity> response = CommandResponseTracker.create();
        for (Entity entity : targets) {
            response.track((CommandResponseTracker<Entity>) entity, entity.removeTag(name));
        }
        return response.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super Entity, CommandResponseTracker.MessagesWithArg<Entity, String>>) RESPONSE_REMOVE, (CommandResponseTracker.MessagesWithArg<Entity, String>) name);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int listTags(final CommandSourceStack source, final Collection<? extends Entity> targets) throws CommandSyntaxException {
        CommandResponseTracker<Entity> response = CommandResponseTracker.create();
        HashSet hashSet = new HashSet();
        for (Entity entity : targets) {
            Set<String> entityTags = entity.entityTags();
            hashSet.addAll(entityTags);
            response.track((CommandResponseTracker<Entity>) entity, entityTags.size());
        }
        if (hashSet.isEmpty()) {
            response.sendFeedback(source, false, RESPONSE_NO_TAGS);
        } else {
            response.sendFeedback(source, false, (CommandResponseTracker.MessagesWithArg<? super Entity, CommandResponseTracker.MessagesWithArg<Entity, Set<String>>>) RESPONSE_LIST, (CommandResponseTracker.MessagesWithArg<Entity, Set<String>>) hashSet);
        }
        return hashSet.size();
    }
}
