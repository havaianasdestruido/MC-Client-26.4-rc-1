package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/AbstractUUIDFix.class */
public abstract class AbstractUUIDFix extends DataFix {
    protected final DSL.TypeReference typeReference;

    public AbstractUUIDFix(final Schema outputSchema, final DSL.TypeReference typeReference) {
        super(outputSchema, false);
        this.typeReference = typeReference;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Typed<?> updateNamedChoice(final Typed<?> input, final String name, final Function<Dynamic<?>, Dynamic<?>> function) {
        Type<?> oldType = getInputSchema().getChoiceType(this.typeReference, name);
        Type<?> newType = getOutputSchema().getChoiceType(this.typeReference, name);
        return input.updateTyped(DSL.namedChoice(name, oldType), newType, typedTag -> {
            return typedTag.update(DSL.remainderFinder(), function);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Optional<Dynamic<?>> replaceUUIDString(final Dynamic<?> tag, final String oldKey, final String newKey) {
        return createUUIDFromString(tag, oldKey).map(uuidTag -> {
            return tag.remove(oldKey).set(newKey, uuidTag);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Optional<Dynamic<?>> replaceUUIDMLTag(final Dynamic<?> tag, final String oldKey, final String newKey) {
        return tag.get(oldKey).result().flatMap(AbstractUUIDFix::createUUIDFromML).map(uuidTag -> {
            return tag.remove(oldKey).set(newKey, uuidTag);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Optional<Dynamic<?>> replaceUUIDLeastMost(final Dynamic<?> tag, final String oldKey, final String newKey) {
        String mostKey = oldKey + "Most";
        String leastKey = oldKey + "Least";
        return createUUIDFromLongs(tag, mostKey, leastKey).map(uuidTag -> {
            return tag.remove(mostKey).remove(leastKey).set(newKey, uuidTag);
        });
    }

    protected static Optional<Dynamic<?>> createUUIDFromString(final Dynamic<?> tag, final String oldKey) {
        return tag.get(oldKey).result().flatMap(uuidStringTag -> {
            String uuidString = uuidStringTag.asString((String) null);
            if (uuidString != null) {
                try {
                    UUID uuid = UUID.fromString(uuidString);
                    return createUUIDTag(tag, uuid.getMostSignificantBits(), uuid.getLeastSignificantBits());
                } catch (IllegalArgumentException e) {
                }
            }
            return Optional.empty();
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Optional<Dynamic<?>> createUUIDFromML(final Dynamic<?> tag) {
        return createUUIDFromLongs(tag, "M", "L");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Optional<Dynamic<?>> createUUIDFromLongs(final Dynamic<?> tag, final String mostKey, final String leastKey) {
        long mostSignificantBits = tag.get(mostKey).asLong(0L);
        long leastSignificantBits = tag.get(leastKey).asLong(0L);
        if (mostSignificantBits == 0 || leastSignificantBits == 0) {
            return Optional.empty();
        }
        return createUUIDTag(tag, mostSignificantBits, leastSignificantBits);
    }

    protected static Optional<Dynamic<?>> createUUIDTag(final Dynamic<?> tag, final long mostSignificantBits, final long leastSignificantBits) {
        return Optional.of(tag.createIntList(Arrays.stream(new int[]{(int) (mostSignificantBits >> 32), (int) mostSignificantBits, (int) (leastSignificantBits >> 32), (int) leastSignificantBits})));
    }
}
