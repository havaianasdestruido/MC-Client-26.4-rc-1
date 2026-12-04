package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.function.Predicate;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;

/* loaded from: client (1).jar:net/minecraft/server/commands/SetBlockCommand.class */
public class SetBlockCommand {
    private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.setblock.failed"));

    /* loaded from: client (1).jar:net/minecraft/server/commands/SetBlockCommand$Mode.class */
    public enum Mode {
        REPLACE,
        DESTROY
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        Predicate<BlockInWorld> filter = b -> {
            return b.getLevel().isEmptyBlock(b.getPos());
        };
        dispatcher.register(Commands.literal("setblock").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument("pos", BlockPosArgument.blockPos()).then(Commands.argument("block", BlockStateArgument.block()).executes(c -> {
            return setBlock((CommandSourceStack) c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "pos"), BlockStateArgument.getBlock(c, "block"), Mode.REPLACE, null, false);
        }).then(Commands.literal("destroy").executes(c2 -> {
            return setBlock((CommandSourceStack) c2.getSource(), BlockPosArgument.getLoadedBlockPos(c2, "pos"), BlockStateArgument.getBlock(c2, "block"), Mode.DESTROY, null, false);
        })).then(Commands.literal("keep").executes(c3 -> {
            return setBlock((CommandSourceStack) c3.getSource(), BlockPosArgument.getLoadedBlockPos(c3, "pos"), BlockStateArgument.getBlock(c3, "block"), Mode.REPLACE, filter, false);
        })).then(Commands.literal("replace").executes(c4 -> {
            return setBlock((CommandSourceStack) c4.getSource(), BlockPosArgument.getLoadedBlockPos(c4, "pos"), BlockStateArgument.getBlock(c4, "block"), Mode.REPLACE, null, false);
        })).then(Commands.literal("strict").executes(c5 -> {
            return setBlock((CommandSourceStack) c5.getSource(), BlockPosArgument.getLoadedBlockPos(c5, "pos"), BlockStateArgument.getBlock(c5, "block"), Mode.REPLACE, null, true);
        })))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setBlock(final CommandSourceStack source, final BlockPos pos, final BlockInput block, final Mode mode, final Predicate<BlockInWorld> predicate, final boolean strict) throws CommandSyntaxException {
        boolean placeNeeded;
        ServerLevel level = source.getLevel();
        if (predicate != null && !predicate.test(new BlockInWorld(level, pos, true))) {
            throw ERROR_FAILED.create();
        }
        if (mode == Mode.DESTROY) {
            level.destroyBlock(pos, true);
            placeNeeded = (block.getState().isAir() && level.getBlockState(pos).isAir()) ? false : true;
        } else {
            placeNeeded = true;
        }
        BlockState oldState = level.getBlockState(pos);
        if (placeNeeded) {
            if (!block.place(level, pos, 2 | (strict ? Block.UPDATE_SKIP_ALL_SIDEEFFECTS : 256))) {
                throw ERROR_FAILED.create();
            }
        }
        if (!strict) {
            level.updateNeighboursOnBlockSet(pos, oldState);
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.setblock.success", Integer.valueOf(pos.getX()), Integer.valueOf(pos.getY()), Integer.valueOf(pos.getZ()));
        }, true);
        return 1;
    }
}
