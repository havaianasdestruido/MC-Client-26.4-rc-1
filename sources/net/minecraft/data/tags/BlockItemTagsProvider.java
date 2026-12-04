package net.minecraft.data.tags;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.references.BlockItemId;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/* loaded from: client (1).jar:net/minecraft/data/tags/BlockItemTagsProvider.class */
public abstract class BlockItemTagsProvider {
    private final Function<BlockItemTagId, CombinedAppender> tagSupplier;

    protected abstract void run();

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockItemTagsProvider(final Function<BlockItemTagId, CombinedAppender> tagSupplier) {
        this.tagSupplier = tagSupplier;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public CombinedAppender tag(final BlockItemTagId tag) {
        return this.tagSupplier.apply(tag);
    }

    public static CombinedAppender wrapForBlocks(final TagAppender<Block> appender) {
        return new CombinedAppender() { // from class: net.minecraft.data.tags.BlockItemTagsProvider.1
            @Override // net.minecraft.data.tags.BlockItemTagsProvider.CombinedAppender
            public CombinedAppender addAll(final Stream<BlockItemId> ids) {
                TagAppender.this.addAll((Stream) ids.map((v0) -> {
                    return v0.block();
                }));
                return this;
            }

            @Override // net.minecraft.data.tags.BlockItemTagsProvider.CombinedAppender
            public CombinedAppender addTag(final BlockItemTagId id) {
                TagAppender.this.addTag(id.block());
                return this;
            }
        };
    }

    public static CombinedAppender wrapForItems(final TagAppender<Item> appender) {
        return new CombinedAppender() { // from class: net.minecraft.data.tags.BlockItemTagsProvider.2
            @Override // net.minecraft.data.tags.BlockItemTagsProvider.CombinedAppender
            public CombinedAppender addAll(final Stream<BlockItemId> ids) {
                TagAppender.this.addAll((Stream) ids.map((v0) -> {
                    return v0.item();
                }));
                return this;
            }

            @Override // net.minecraft.data.tags.BlockItemTagsProvider.CombinedAppender
            public CombinedAppender addTag(final BlockItemTagId id) {
                TagAppender.this.addTag(id.item());
                return this;
            }
        };
    }

    /* loaded from: client (1).jar:net/minecraft/data/tags/BlockItemTagsProvider$CombinedAppender.class */
    public interface CombinedAppender {
        CombinedAppender addAll(Stream<BlockItemId> ids);

        CombinedAppender addTag(BlockItemTagId id);

        default CombinedAppender addTag(final BlockItemTagId... ids) {
            for (BlockItemTagId id : ids) {
                addTag(id);
            }
            return this;
        }

        default CombinedAppender add(final BlockItemId... ids) {
            addAll(Arrays.stream(ids));
            return this;
        }

        default CombinedAppender addAll(final Collection<BlockItemId> ids) {
            addAll(ids.stream());
            return this;
        }
    }
}
