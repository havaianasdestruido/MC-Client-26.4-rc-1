package net.minecraft.commands.arguments.blocks;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/blocks/BlockStateArgument.class */
public class BlockStateArgument implements SerializableArgument<BlockInput> {
    public static final BlockStateArgument INSTANCE = new BlockStateArgument();
    public static final SerializableArgument.Type<BlockStateArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    private static final Collection<String> EXAMPLES = List.of("stone", "minecraft:stone", "wheat[age=0]", "stone{bar:baz}");

    private BlockStateArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<? extends SerializableArgument<BlockInput>> type() {
        return TYPE;
    }

    public static ArgumentType<BlockInput> block() {
        return INSTANCE.toBrigadier();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument
    public BlockInput parse(final StringReader reader, final ParseContext context) throws CommandSyntaxException {
        HolderGetter<Block> blocks = context.holderGetters().lookupOrThrow(Registries.BLOCK);
        BlockStateParser.BlockResult result = BlockStateParser.parseForBlock(blocks, reader, true);
        return new BlockInput(result.blockState(), result.properties().keySet(), result.nbt());
    }

    public static BlockInput getBlock(final CommandContext<?> context, final String name) {
        return (BlockInput) context.getArgument(name, BlockInput.class);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) throws CommandSyntaxException {
        return BlockStateParser.fillSuggestions(context, builder, false, true);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
