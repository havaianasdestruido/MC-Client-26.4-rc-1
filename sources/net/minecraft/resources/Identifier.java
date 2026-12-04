package net.minecraft.resources;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import java.nio.file.Path;
import java.util.Locale;
import java.util.function.UnaryOperator;
import net.minecraft.IdentifierException;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/resources/Identifier.class */
public final class Identifier implements Comparable<Identifier> {
    public static final Codec<Identifier> CODEC;
    public static final StreamCodec<ByteBuf, Identifier> STREAM_CODEC;
    public static final SimpleCommandExceptionType ERROR_INVALID;
    public static final char NAMESPACE_SEPARATOR = ':';
    public static final String DEFAULT_NAMESPACE = "minecraft";
    public static final String REALMS_NAMESPACE = "realms";
    public static final String ALLOWED_NAMESPACE_CHARACTERS = "[a-z0-9_.-]";
    private final String namespace;
    private final String path;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !Identifier.class.desiredAssertionStatus();
        CODEC = Codec.STRING.comapFlatMap(Identifier::read, (v0) -> {
            return v0.toString();
        }).stable();
        STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(Identifier::parse, (v0) -> {
            return v0.toString();
        });
        ERROR_INVALID = new SimpleCommandExceptionType(Component.translatable("argument.id.invalid"));
    }

    private Identifier(final String namespace, final String path) {
        if (!$assertionsDisabled && !isValidNamespace(namespace)) {
            throw new AssertionError();
        }
        if (!$assertionsDisabled && !isValidPath(path)) {
            throw new AssertionError();
        }
        this.namespace = namespace;
        this.path = path;
    }

    private static Identifier createUntrusted(final String namespace, final String path) {
        return new Identifier(assertValidNamespace(namespace, path), assertValidPath(namespace, path));
    }

    public static Identifier fromNamespaceAndPath(final String namespace, final String path) {
        return createUntrusted(namespace, path);
    }

    public static Identifier parse(final String identifier) {
        return bySeparator(identifier, ':');
    }

    public static Identifier withDefaultNamespace(final String path) {
        return new Identifier("minecraft", assertValidPath("minecraft", path));
    }

    public static Identifier tryParse(final String identifier) {
        return tryBySeparator(identifier, ':');
    }

    public static Identifier tryBuild(final String namespace, final String path) {
        if (isValidNamespace(namespace) && isValidPath(path)) {
            return new Identifier(namespace, path);
        }
        return null;
    }

    public static Identifier bySeparator(final String identifier, final char separator) {
        int separatorIndex = identifier.indexOf(separator);
        if (separatorIndex >= 0) {
            String path = identifier.substring(separatorIndex + 1);
            if (separatorIndex != 0) {
                String namespace = identifier.substring(0, separatorIndex);
                return createUntrusted(namespace, path);
            }
            return withDefaultNamespace(path);
        }
        return withDefaultNamespace(identifier);
    }

    public static Identifier tryBySeparator(final String identifier, final char separator) {
        int separatorIndex = identifier.indexOf(separator);
        if (separatorIndex >= 0) {
            String path = identifier.substring(separatorIndex + 1);
            if (!isValidPath(path)) {
                return null;
            }
            if (separatorIndex != 0) {
                String namespace = identifier.substring(0, separatorIndex);
                if (isValidNamespace(namespace)) {
                    return new Identifier(namespace, path);
                }
                return null;
            }
            return new Identifier("minecraft", path);
        } else if (isValidPath(identifier)) {
            return new Identifier("minecraft", identifier);
        } else {
            return null;
        }
    }

    public static DataResult<Identifier> read(final String input) {
        try {
            return DataResult.success(parse(input));
        } catch (IdentifierException e) {
            return DataResult.error(() -> {
                return "Not a valid resource location: " + input + " " + e.getMessage();
            });
        }
    }

    public String getPath() {
        return this.path;
    }

    public String getNamespace() {
        return this.namespace;
    }

    public Identifier withPath(final String newPath) {
        return new Identifier(this.namespace, assertValidPath(this.namespace, newPath));
    }

    public Identifier withPath(final UnaryOperator<String> modifier) {
        return withPath((String) modifier.apply(this.path));
    }

    public Identifier withPrefix(final String prefix) {
        return withPath(prefix + this.path);
    }

    public Identifier withSuffix(final String suffix) {
        return withPath(this.path + suffix);
    }

    public String toString() {
        return this.namespace + ":" + this.path;
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof Identifier) {
            Identifier that = (Identifier) o;
            return this.namespace.equals(that.namespace) && this.path.equals(that.path);
        }
        return false;
    }

    public int hashCode() {
        return (31 * this.namespace.hashCode()) + this.path.hashCode();
    }

    @Override // java.lang.Comparable
    public int compareTo(final Identifier o) {
        int result = this.path.compareTo(o.path);
        if (result == 0) {
            result = this.namespace.compareTo(o.namespace);
        }
        return result;
    }

    public Path resolveAgainst(final Path root) {
        Path resultingPath = root.resolve(getNamespace(), new String[]{getPath()});
        Path normalizedPath = resultingPath.normalize();
        Path normalizedRoot = root.normalize();
        if (!normalizedPath.startsWith(normalizedRoot)) {
            throw new IllegalStateException(String.format(Locale.ROOT, "Identifier \"%s\" tried to access path \"%s\" from root \"%s\"", this, normalizedPath, normalizedRoot));
        }
        return resultingPath;
    }

    public String toDebugFileName() {
        return toString().replace('/', '_').replace(':', '_');
    }

    public String toLanguageKey() {
        return this.namespace + "." + this.path;
    }

    public String toShortLanguageKey() {
        return this.namespace.equals("minecraft") ? this.path : toLanguageKey();
    }

    public String toShortString() {
        return this.namespace.equals("minecraft") ? this.path : toString();
    }

    public String toLanguageKey(final String prefix) {
        return prefix + "." + toLanguageKey();
    }

    public String toLanguageKey(final String prefix, final String suffix) {
        return prefix + "." + toLanguageKey() + "." + suffix;
    }

    private static String readGreedy(final StringReader reader) {
        int start = reader.getCursor();
        while (reader.canRead() && isAllowedInIdentifier(reader.peek())) {
            reader.skip();
        }
        return reader.getString().substring(start, reader.getCursor());
    }

    public static Identifier read(final StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        String raw = readGreedy(reader);
        try {
            return parse(raw);
        } catch (IdentifierException e) {
            reader.setCursor(start);
            throw ERROR_INVALID.createWithContext(reader);
        }
    }

    public static Identifier readNonEmpty(final StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        String raw = readGreedy(reader);
        if (raw.isEmpty()) {
            throw ERROR_INVALID.createWithContext(reader);
        }
        try {
            return parse(raw);
        } catch (IdentifierException e) {
            reader.setCursor(start);
            throw ERROR_INVALID.createWithContext(reader);
        }
    }

    public static boolean isAllowedInIdentifier(final char c) {
        return (c >= '0' && c <= '9') || (c >= 'a' && c <= 'z') || c == '_' || c == ':' || c == '/' || c == '.' || c == '-';
    }

    public static boolean isValidPath(final String path) {
        for (int i = 0; i < path.length(); i++) {
            if (!validPathChar(path.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidNamespace(final String namespace) {
        if (namespace.equals("..")) {
            return false;
        }
        for (int i = 0; i < namespace.length(); i++) {
            if (!validNamespaceChar(namespace.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static String assertValidNamespace(final String namespace, final String path) {
        if (!isValidNamespace(namespace)) {
            throw new IdentifierException("Non [a-z0-9_.-] character in namespace of identifier: " + namespace + ":" + path);
        }
        return namespace;
    }

    public static boolean validPathChar(final char c) {
        return c == '_' || c == '-' || (c >= 'a' && c <= 'z') || ((c >= '0' && c <= '9') || c == '/' || c == '.');
    }

    private static boolean validNamespaceChar(final char c) {
        return c == '_' || c == '-' || (c >= 'a' && c <= 'z') || ((c >= '0' && c <= '9') || c == '.');
    }

    private static String assertValidPath(final String namespace, final String path) {
        if (!isValidPath(path)) {
            throw new IdentifierException("Non [a-z0-9/._-] character in path of location: " + namespace + ":" + path);
        }
        return path;
    }
}
