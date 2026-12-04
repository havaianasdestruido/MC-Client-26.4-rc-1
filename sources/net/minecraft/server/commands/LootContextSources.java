package net.minecraft.server.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/* loaded from: client (1).jar:net/minecraft/server/commands/LootContextSources.class */
public class LootContextSources {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/LootContextSources$NodeVisitor.class */
    public interface NodeVisitor {
        void visit(ContextDecorator contextDecorator, ContextKeySet contextKeySet, Consumer<ArgumentBuilder<CommandSourceStack, ?>> output);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/LootContextSources$ContextDecorator.class */
    public interface ContextDecorator {
        LootParams customize(CommandContext<CommandSourceStack> context, LootParams.Builder params) throws CommandSyntaxException;

        default LootParams createParams(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
            CommandSourceStack source = (CommandSourceStack) context.getSource();
            ServerLevel level = source.getLevel();
            LootParams.Builder commonContext = new LootParams.Builder(level).withOptionalParameter(LootContextParams.THIS_ENTITY, source.getEntity()).withParameter(LootContextParams.ORIGIN, source.getPosition());
            return customize(context, commonContext);
        }

        default LootContext createContext(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
            LootParams params = createParams(context);
            return new LootContext.Builder(params).create(Optional.empty());
        }
    }

    private static ArgumentBuilder<CommandSourceStack, ?> decorate(final ArgumentBuilder<CommandSourceStack, ?> node, final NodeVisitor nodeVisitor, final ContextKeySet contextKeySet, final ContextDecorator decorator) {
        Objects.requireNonNull(node);
        nodeVisitor.visit(decorator, contextKeySet, this::then);
        return node;
    }

    public static <T extends ArgumentBuilder<CommandSourceStack, T>> T addContextSources(final T node, final NodeVisitor factory) {
        return (T) node.then(decorate(Commands.literal("default"), factory, LootContextParamSets.COMMAND_COMPUTE_DEFAULT, commandContext, params -> {
            return params.create(LootContextParamSets.COMMAND_COMPUTE_DEFAULT);
        })).then(Commands.literal("block").then(decorate(Commands.argument("computePos", BlockPosArgument.blockPos()), factory, LootContextParamSets.COMMAND_COMPUTE_POSITION, context, params2 -> {
            BlockPos pos = BlockPosArgument.getLoadedBlockPos(context, "computePos");
            CommandSourceStack source = (CommandSourceStack) context.getSource();
            ServerLevel level = source.getLevel();
            BlockState blockState = level.getBlockState(pos);
            BlockEntity blockEntity = level.getBlockEntity(pos);
            return params2.withParameter(LootContextParams.BLOCK_STATE, blockState).withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity).create(LootContextParamSets.COMMAND_COMPUTE_POSITION);
        }))).then(Commands.literal(SpawnData.ENTITY_TAG).then(decorate(Commands.argument("computeTarget", EntityArgument.entity()), factory, LootContextParamSets.COMMAND_COMPUTE_ENTITY, context2, params3 -> {
            Entity target = EntityArgument.getEntity(context2, "computeTarget");
            return params3.withParameter(LootContextParams.TARGET_ENTITY, target).create(LootContextParamSets.COMMAND_COMPUTE_ENTITY);
        })));
    }
}
