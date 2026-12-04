package net.minecraft.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/util/IdentifierPattern.class */
public class IdentifierPattern {
    public static final Codec<IdentifierPattern> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(ExtraCodecs.PATTERN.optionalFieldOf("namespace").forGetter(o -> {
            return o.namespacePattern;
        }), ExtraCodecs.PATTERN.optionalFieldOf("path").forGetter(o2 -> {
            return o2.pathPattern;
        })).apply(i, IdentifierPattern::new);
    });
    private final Optional<Pattern> namespacePattern;
    private final Predicate<String> namespacePredicate;
    private final Optional<Pattern> pathPattern;
    private final Predicate<String> pathPredicate;
    private final Predicate<Identifier> locationPredicate = location -> {
        return this.namespacePredicate.test(location.getNamespace()) && this.pathPredicate.test(location.getPath());
    };

    private IdentifierPattern(final Optional<Pattern> namespacePattern, final Optional<Pattern> pathPattern) {
        this.namespacePattern = namespacePattern;
        this.namespacePredicate = (Predicate) namespacePattern.map((v0) -> {
            return v0.asPredicate();
        }).orElse(r -> {
            return true;
        });
        this.pathPattern = pathPattern;
        this.pathPredicate = (Predicate) pathPattern.map((v0) -> {
            return v0.asPredicate();
        }).orElse(r2 -> {
            return true;
        });
    }

    public Predicate<String> namespacePredicate() {
        return this.namespacePredicate;
    }

    public Predicate<String> pathPredicate() {
        return this.pathPredicate;
    }

    public Predicate<Identifier> locationPredicate() {
        return this.locationPredicate;
    }
}
