package net.minecraft.data.tags;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;

/* loaded from: client (1).jar:net/minecraft/data/tags/TagAppender.class */
public interface TagAppender<T> {
    TagAppender<T> add(ResourceKey<T> element);

    TagAppender<T> addOptional(ResourceKey<T> element);

    TagAppender<T> addTag(TagKey<T> tag);

    TagAppender<T> addOptionalTag(TagKey<T> tag);

    default TagAppender<T> add(final ResourceKey<T>... elements) {
        return addAll(Arrays.stream(elements));
    }

    default TagAppender<T> addAll(final Collection<ResourceKey<T>> elements) {
        elements.forEach(this::add);
        return this;
    }

    default TagAppender<T> addAll(final Stream<ResourceKey<T>> elements) {
        elements.forEach(this::add);
        return this;
    }

    static <T> TagAppender<T> forBuilder(final TagBuilder builder) {
        return new TagAppender<T>() { // from class: net.minecraft.data.tags.TagAppender.1
            @Override // net.minecraft.data.tags.TagAppender
            public TagAppender<T> add(final ResourceKey<T> element) {
                TagBuilder.this.addElement(element.identifier());
                return this;
            }

            @Override // net.minecraft.data.tags.TagAppender
            public TagAppender<T> addOptional(final ResourceKey<T> element) {
                TagBuilder.this.addOptionalElement(element.identifier());
                return this;
            }

            @Override // net.minecraft.data.tags.TagAppender
            public TagAppender<T> addTag(final TagKey<T> tag) {
                TagBuilder.this.addTag(tag.location());
                return this;
            }

            @Override // net.minecraft.data.tags.TagAppender
            public TagAppender<T> addOptionalTag(final TagKey<T> tag) {
                TagBuilder.this.addOptionalTag(tag.location());
                return this;
            }
        };
    }
}
