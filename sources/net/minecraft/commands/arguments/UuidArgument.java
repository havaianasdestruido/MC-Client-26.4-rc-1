package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/UuidArgument.class */
public class UuidArgument implements SerializableArgument.ContextFree<UUID> {
    public static final UuidArgument INSTANCE = new UuidArgument();
    public static final SerializableArgument.Type<UuidArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    public static final SimpleCommandExceptionType ERROR_INVALID_UUID = new SimpleCommandExceptionType(Component.translatable("argument.uuid.invalid"));
    private static final Collection<String> EXAMPLES = List.of("dd12be42-52a9-4a91-a8a1-11c01849e498");
    private static final Pattern ALLOWED_CHARACTERS = Pattern.compile("^([-A-Fa-f0-9]+)");

    private UuidArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<UuidArgument> type() {
        return TYPE;
    }

    public static UUID getUuid(final CommandContext<?> source, final String name) {
        return (UUID) source.getArgument(name, UUID.class);
    }

    public static ArgumentType<UUID> uuid() {
        return INSTANCE.toBrigadier();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public UUID parse(final StringReader reader) throws CommandSyntaxException {
        String remaining = reader.getRemaining();
        Matcher matcher = ALLOWED_CHARACTERS.matcher(remaining);
        if (matcher.find()) {
            String maybeUUID = matcher.group(1);
            try {
                UUID result = UUID.fromString(maybeUUID);
                reader.setCursor(reader.getCursor() + maybeUUID.length());
                return result;
            } catch (IllegalArgumentException e) {
            }
        }
        throw ERROR_INVALID_UUID.createWithContext(reader);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
