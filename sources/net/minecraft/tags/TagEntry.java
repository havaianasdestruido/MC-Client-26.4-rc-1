package net.minecraft.tags;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;

/* loaded from: client (1).jar:net/minecraft/tags/TagEntry.class */
public class TagEntry {
    private static final Codec<TagEntry> FULL_CODEC = RecordCodecBuilder.create(i -> {
        return i.group(ExtraCodecs.TAG_OR_ELEMENT_ID.fieldOf("id").forGetter((v0) -> {
            return v0.elementOrTag();
        }), Codec.BOOL.optionalFieldOf("required", true).forGetter(e -> {
            return Boolean.valueOf(e.required);
        })).apply(i, (v1, v2) -> {
            return new TagEntry(v1, v2);
        });
    });
    public static final Codec<TagEntry> CODEC = Codec.either(ExtraCodecs.TAG_OR_ELEMENT_ID, FULL_CODEC).xmap(e -> {
        return (TagEntry) e.map(l -> {
            return new TagEntry(l, true);
        }, r -> {
            return r;
        });
    }, entry -> {
        return entry.required ? Either.left(entry.elementOrTag()) : Either.right(entry);
    });
    private final Identifier id;
    private final boolean tag;
    private final boolean required;

    /* loaded from: client (1).jar:net/minecraft/tags/TagEntry$Lookup.class */
    public interface Lookup<T> {
        T element(Identifier key, boolean required);

        Collection<T> tag(Identifier key);
    }

    private TagEntry(final Identifier id, final boolean tag, final boolean required) {
        this.id = id;
        this.tag = tag;
        this.required = required;
    }

    private TagEntry(final ExtraCodecs.TagOrElementLocation elementOrTag, final boolean required) {
        this.id = elementOrTag.id();
        this.tag = elementOrTag.tag();
        this.required = required;
    }

    private ExtraCodecs.TagOrElementLocation elementOrTag() {
        return new ExtraCodecs.TagOrElementLocation(this.id, this.tag);
    }

    public static TagEntry element(final Identifier id) {
        return new TagEntry(id, false, true);
    }

    public static TagEntry optionalElement(final Identifier id) {
        return new TagEntry(id, false, false);
    }

    public static TagEntry tag(final Identifier id) {
        return new TagEntry(id, true, true);
    }

    public static TagEntry optionalTag(final Identifier id) {
        return new TagEntry(id, true, false);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T> boolean build(final Lookup<T> lookup, final Consumer<T> output) {
        if (this.tag) {
            Collection<T> result = lookup.tag(this.id);
            if (result == null) {
                return !this.required;
            }
            result.forEach(output);
            return true;
        }
        T result2 = lookup.element(this.id, this.required);
        if (result2 == null) {
            return !this.required;
        }
        output.accept(result2);
        return true;
    }

    public void visitRequiredDependencies(final Consumer<Identifier> output) {
        if (this.tag && this.required) {
            output.accept(this.id);
        }
    }

    public void visitOptionalDependencies(final Consumer<Identifier> output) {
        if (this.tag && !this.required) {
            output.accept(this.id);
        }
    }

    public boolean verifyIfPresent(final Predicate<Identifier> elementCheck, final Predicate<Identifier> tagCheck) {
        if (this.required) {
            if (!(this.tag ? tagCheck : elementCheck).test(this.id)) {
                return false;
            }
        }
        return true;
    }

    public String toString() {
        StringBuilder result = new StringBuilder();
        if (this.tag) {
            result.append('#');
        }
        result.append(this.id);
        if (!this.required) {
            result.append('?');
        }
        return result.toString();
    }
}
