package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.Const;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicLike;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.PrimitiveCodec;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/NamespacedSchema.class */
public class NamespacedSchema extends Schema {
    private static final String DEFAULT_NAMESPACE = "minecraft";
    public static final PrimitiveCodec<String> NAMESPACED_STRING_CODEC = new PrimitiveCodec<String>() { // from class: net.minecraft.util.datafix.schemas.NamespacedSchema.1
        public /* bridge */ /* synthetic */ Object write(final DynamicOps ops, final Object value) {
            return write((DynamicOps<Object>) ops, (String) value);
        }

        public <T> DataResult<String> read(final DynamicOps<T> ops, final T input) {
            return ops.getStringValue(input).map(NamespacedSchema::ensureNamespaced);
        }

        public <T> T write(final DynamicOps<T> ops, final String value) {
            return (T) ops.createString(value);
        }

        public String toString() {
            return "NamespacedString";
        }
    };
    private static final Type<String> NAMESPACED_STRING = new Const.PrimitiveType(NAMESPACED_STRING_CODEC);

    public NamespacedSchema(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public static String ensureNamespaced(final String input) {
        if (input.equals("DUMMY")) {
            return input;
        }
        int separatorIndex = input.indexOf(":");
        if (separatorIndex == 0) {
            return "minecraft" + input;
        }
        if (separatorIndex > 0) {
            return input;
        }
        return "minecraft:" + input;
    }

    public static boolean namespacedIdMatches(final DynamicLike<?> id, final String expectedId) {
        Objects.requireNonNull(expectedId);
        return namespacedIdMatches(id, (v1) -> {
            return r1.equals(v1);
        });
    }

    public static boolean namespacedIdMatches(final DynamicLike<?> id, final Predicate<String> predicate) {
        return predicate.test(ensureNamespaced(id.asString(LocalTime.ROOT_LOCALE)));
    }

    public static String packNamespacedWithDot(final String location) {
        return replaceNamespaceSeparator(location, ':', '.');
    }

    public static String namespacedStringBySeparator(final String value, final char separator) {
        return replaceNamespaceSeparator(value, separator, ':');
    }

    private static String replaceNamespaceSeparator(final String value, final char oldSeparator, final char newSeparator) {
        String namespace;
        String path;
        int separatorIndex = value.indexOf(oldSeparator);
        if (separatorIndex > 0) {
            namespace = value.substring(0, separatorIndex);
            path = value.substring(separatorIndex + 1);
        } else if (separatorIndex == 0) {
            namespace = "minecraft";
            path = value.substring(1);
        } else {
            namespace = "minecraft";
            path = value;
        }
        return namespace + newSeparator + path;
    }

    public static Type<String> namespacedString() {
        return NAMESPACED_STRING;
    }

    public Type<?> getChoiceType(final DSL.TypeReference type, final String choiceName) {
        return super.getChoiceType(type, ensureNamespaced(choiceName));
    }
}
