package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/EntityAnchorArgument.class */
public class EntityAnchorArgument implements SerializableArgument.ContextFree<Anchor> {
    public static final EntityAnchorArgument INSTANCE = new EntityAnchorArgument();
    public static final SerializableArgument.Type<EntityAnchorArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    private static final Collection<String> EXAMPLES = List.of(PartNames.EYES, PartNames.FEET);
    private static final DynamicCommandExceptionType ERROR_INVALID = new DynamicCommandExceptionType(name -> {
        return Component.translatableEscape("argument.anchor.invalid", name);
    });

    private EntityAnchorArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<EntityAnchorArgument> type() {
        return TYPE;
    }

    public static Anchor getAnchor(final CommandContext<?> context, final String name) {
        return (Anchor) context.getArgument(name, Anchor.class);
    }

    public static ArgumentType<Anchor> anchor() {
        return INSTANCE.toBrigadier();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public Anchor parse(final StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        String name = reader.readUnquotedString();
        Anchor anchor = Anchor.getByName(name);
        if (anchor == null) {
            reader.setCursor(start);
            throw ERROR_INVALID.createWithContext(reader, name);
        }
        return anchor;
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        return SuggestionContext.suggest(Anchor.BY_NAME.keySet(), builder);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/EntityAnchorArgument$Anchor.class */
    public enum Anchor {
        FEET(PartNames.FEET, p, e -> {
            return p;
        }),
        EYES(PartNames.EYES, p2, e2 -> {
            return new Vec3(p2.x, p2.y + e2.getEyeHeight(), p2.z);
        });
        
        private static final Map<String, Anchor> BY_NAME = (Map) Util.make(new HashMap(), map -> {
            Anchor[] arr$ = values();
            for (Anchor anchor : arr$) {
                map.put(anchor.name, anchor);
            }
        });
        private final String name;
        private final BiFunction<Vec3, Entity, Vec3> transform;

        Anchor(final String name, final BiFunction transform) {
            this.name = name;
            this.transform = transform;
        }

        public static Anchor getByName(final String name) {
            return BY_NAME.get(name);
        }

        public Vec3 apply(final Entity entity) {
            return this.transform.apply(entity.position(), entity);
        }

        public Vec3 apply(final CommandSourceStack source) {
            Entity entity = source.getEntity();
            if (entity == null) {
                return source.getPosition();
            }
            return this.transform.apply(source.getPosition(), entity);
        }
    }
}
