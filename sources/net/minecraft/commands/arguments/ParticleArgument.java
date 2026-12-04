package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.DataResult;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/ParticleArgument.class */
public class ParticleArgument implements SerializableArgument<ParticleOptions> {
    public static final ParticleArgument INSTANCE = new ParticleArgument();
    public static final SerializableArgument.Type<ParticleArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    private static final Collection<String> EXAMPLES = List.of("angry_villager", "minecraft:angry_villager", "block{block_state:dirt}");
    public static final DynamicCommandExceptionType ERROR_UNKNOWN_PARTICLE = new DynamicCommandExceptionType(value -> {
        return Component.translatableEscape("particle.notFound", value);
    });
    public static final DynamicCommandExceptionType ERROR_INVALID_OPTIONS = new DynamicCommandExceptionType(message -> {
        return Component.translatableEscape("particle.invalidOptions", message);
    });
    private static final TagParser<?> VALUE_PARSER = TagParser.create(NbtOps.INSTANCE);

    private ParticleArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<? extends SerializableArgument<ParticleOptions>> type() {
        return TYPE;
    }

    public static ArgumentType<ParticleOptions> particle() {
        return INSTANCE.toBrigadier();
    }

    public static ParticleOptions getParticle(final CommandContext<?> context, final String name) {
        return (ParticleOptions) context.getArgument(name, ParticleOptions.class);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument
    public ParticleOptions parse(final StringReader reader, final ParseContext context) throws CommandSyntaxException {
        HolderGetter.Provider registries = context.holderGetters();
        ParticleType<?> type = readParticleType(reader, registries.lookupOrThrow(Registries.PARTICLE_TYPE));
        return readParticle(VALUE_PARSER, reader, type, registries);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    private static ParticleType<?> readParticleType(final StringReader reader, final HolderGetter<ParticleType<?>> particles) throws CommandSyntaxException {
        Identifier id = Identifier.read(reader);
        ResourceKey<ParticleType<?>> key = ResourceKey.create(Registries.PARTICLE_TYPE, id);
        return particles.get(key).orElseThrow(() -> {
            return ERROR_UNKNOWN_PARTICLE.createWithContext(reader, id);
        }).value();
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static <T extends ParticleOptions, O> T readParticle(final TagParser<O> parser, final StringReader reader, final ParticleType<T> type, final HolderGetter.Provider registries) throws CommandSyntaxException {
        O extraData;
        RegistryOps<O> ops = registries.createSerializationContext(parser.getOps());
        if (reader.canRead() && reader.peek() == '{') {
            extraData = parser.parseAsArgument(reader);
        } else {
            extraData = ops.emptyMap();
        }
        DataResult parse = type.codec().codec().parse(ops, extraData);
        DynamicCommandExceptionType dynamicCommandExceptionType = ERROR_INVALID_OPTIONS;
        Objects.requireNonNull(dynamicCommandExceptionType);
        return (T) parse.getOrThrow((v1) -> {
            return r1.create(v1);
        });
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        return ((SuggestionContext) context.getSource()).suggestRegistryElements(context, Registries.PARTICLE_TYPE, SuggestionContext.ElementSuggestionType.ELEMENTS, builder);
    }
}
