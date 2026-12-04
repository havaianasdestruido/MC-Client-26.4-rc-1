package net.minecraft.data.tags;

import java.util.Arrays;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Group;

/* loaded from: client (1).jar:net/minecraft/data/tags/BlockItemTagAppender.class */
public abstract class BlockItemTagAppender<Element> implements TagAppender<Element> {
    private final TagAppender<Element> original;

    protected abstract ResourceKey<Element> convertElement(BlockItemId element);

    public BlockItemTagAppender(final TagAppender<Element> original) {
        this.original = original;
    }

    @Override // net.minecraft.data.tags.TagAppender
    public BlockItemTagAppender<Element> add(final ResourceKey<Element> element) {
        this.original.add(element);
        return this;
    }

    public BlockItemTagAppender<Element> add(final BlockItemId... ids) {
        this.original.addAll(Arrays.stream(ids).map(this::convertElement));
        return this;
    }

    public BlockItemTagAppender<Element> addAll(final Group<ResourceKey<Element>> collection) {
        collection.forEach(this::add);
        return this;
    }

    public BlockItemTagAppender<Element> addAllBlockItems(final Group<BlockItemId> collection) {
        collection.forEach(xva$0 -> {
            this.add(xva$0);
        });
        return this;
    }

    @Override // net.minecraft.data.tags.TagAppender
    @SafeVarargs
    public final BlockItemTagAppender<Element> add(final ResourceKey<Element>... elements) {
        this.original.add(elements);
        return this;
    }

    @Override // net.minecraft.data.tags.TagAppender
    public BlockItemTagAppender<Element> addOptional(final ResourceKey<Element> element) {
        this.original.addOptional(element);
        return this;
    }

    @Override // net.minecraft.data.tags.TagAppender
    public BlockItemTagAppender<Element> addTag(final TagKey<Element> tag) {
        this.original.addTag(tag);
        return this;
    }

    @Override // net.minecraft.data.tags.TagAppender
    public BlockItemTagAppender<Element> addOptionalTag(final TagKey<Element> tag) {
        this.original.addOptionalTag(tag);
        return this;
    }
}
