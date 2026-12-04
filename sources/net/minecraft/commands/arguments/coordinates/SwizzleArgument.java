package net.minecraft.commands.arguments.coordinates;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/coordinates/SwizzleArgument.class */
public class SwizzleArgument implements SerializableArgument.ContextFree<EnumSet<Direction.Axis>> {
    public static final SwizzleArgument INSTANCE = new SwizzleArgument();
    public static final SerializableArgument.Type<SwizzleArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    private static final Collection<String> EXAMPLES = List.of("xyz", "x");
    private static final SimpleCommandExceptionType ERROR_INVALID = new SimpleCommandExceptionType(Component.translatable("arguments.swizzle.invalid"));

    private SwizzleArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<SwizzleArgument> type() {
        return TYPE;
    }

    public static ArgumentType<EnumSet<Direction.Axis>> swizzle() {
        return INSTANCE.toBrigadier();
    }

    public static EnumSet<Direction.Axis> getSwizzle(final CommandContext<?> context, final String name) {
        return (EnumSet) context.getArgument(name, EnumSet.class);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public EnumSet<Direction.Axis> parse(final StringReader reader) throws CommandSyntaxException {
        Direction.Axis axis;
        EnumSet<Direction.Axis> result = EnumSet.noneOf(Direction.Axis.class);
        while (reader.canRead() && reader.peek() != ' ') {
            char c = reader.read();
            switch (c) {
                case 'x':
                    axis = Direction.Axis.X;
                    break;
                case InputConstants.KEYCODE_Y /* 121 */:
                    axis = Direction.Axis.Y;
                    break;
                case InputConstants.KEYCODE_Z /* 122 */:
                    axis = Direction.Axis.Z;
                    break;
                default:
                    throw ERROR_INVALID.createWithContext(reader);
            }
            Direction.Axis axis2 = axis;
            if (result.contains(axis2)) {
                throw ERROR_INVALID.createWithContext(reader);
            }
            result.add(axis2);
        }
        return result;
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
