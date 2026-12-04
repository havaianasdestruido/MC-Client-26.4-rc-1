package net.minecraft.client.multiplayer;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.searchtree.FullTextSearchTree;
import net.minecraft.client.searchtree.IdSearchTree;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.Util;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/SessionSearchTrees.class */
public class SessionSearchTrees {
    private static final Key RECIPE_COLLECTIONS = new Key();
    private static final Key CREATIVE_NAMES = new Key();
    private static final Key CREATIVE_TAGS = new Key();
    private CompletableFuture<SearchTree<ItemStack>> creativeByNameSearch = CompletableFuture.completedFuture(SearchTree.empty());
    private CompletableFuture<SearchTree<ItemStack>> creativeByTagSearch = CompletableFuture.completedFuture(SearchTree.empty());
    private CompletableFuture<SearchTree<RecipeCollection>> recipeSearch = CompletableFuture.completedFuture(SearchTree.empty());
    private final Map<Key, Runnable> reloaders = new IdentityHashMap();

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/SessionSearchTrees$Key.class */
    public static class Key {
        private Key() {
        }
    }

    private void register(final Key location, final Runnable updater) {
        updater.run();
        this.reloaders.put(location, updater);
    }

    public void rebuildAfterLanguageChange() {
        for (Runnable value : this.reloaders.values()) {
            value.run();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Stream<String> getTooltipLines(final Stream<ItemStack> items, final Item.TooltipContext context, final TooltipFlag flag) {
        return items.flatMap(item -> {
            return item.getTooltipLines(context, null, flag).stream();
        }).map(l -> {
            return ChatFormatting.stripFormatting(l.getString()).trim();
        }).filter(s -> {
            return !s.isEmpty();
        });
    }

    public void updateRecipes(final ClientRecipeBook recipeBook, final Level level) {
        register(RECIPE_COLLECTIONS, () -> {
            List<RecipeCollection> recipes = recipeBook.getCollections();
            HolderLookup.Provider registryAccess = level.registryAccess();
            Item.TooltipContext tooltipContext = Item.TooltipContext.of(registryAccess);
            ContextMap recipeContext = SlotDisplayContext.fromLevel(level);
            TooltipFlag tooltipFlag = TooltipFlag.Default.NORMAL;
            CompletableFuture<?> previous = this.recipeSearch;
            this.recipeSearch = CompletableFuture.supplyAsync(() -> {
                return new FullTextSearchTree(collection -> {
                    return getTooltipLines(collection.getRecipes().stream().flatMap(e -> {
                        return e.resultItems(recipeContext).stream();
                    }), tooltipContext, tooltipFlag);
                }, collection2 -> {
                    return collection2.getRecipes().stream().flatMap(e -> {
                        return e.resultItems(recipeContext).stream();
                    }).flatMap(stack -> {
                        return stack.typeHolder().unwrapKey().stream();
                    }).map((v0) -> {
                        return v0.identifier();
                    });
                }, recipes);
            }, Util.backgroundExecutor());
            previous.cancel(true);
        });
    }

    public SearchTree<RecipeCollection> recipes() {
        return this.recipeSearch.join();
    }

    public void updateCreativeTags(final List<ItemStack> items) {
        register(CREATIVE_TAGS, () -> {
            CompletableFuture<?> previous = this.creativeByTagSearch;
            this.creativeByTagSearch = CompletableFuture.supplyAsync(() -> {
                return new IdSearchTree(itemStack -> {
                    return itemStack.tags().map((v0) -> {
                        return v0.location();
                    });
                }, items);
            }, Util.backgroundExecutor());
            previous.cancel(true);
        });
    }

    public SearchTree<ItemStack> creativeTagSearch() {
        return this.creativeByTagSearch.join();
    }

    public void updateCreativeTooltips(final HolderLookup.Provider registries, final List<ItemStack> itemStacks) {
        register(CREATIVE_NAMES, () -> {
            Item.TooltipContext tooltipContext = Item.TooltipContext.of(registries);
            TooltipFlag tooltipFlag = TooltipFlag.Default.NORMAL.asCreative();
            CompletableFuture<?> previous = this.creativeByNameSearch;
            this.creativeByNameSearch = CompletableFuture.supplyAsync(() -> {
                return new FullTextSearchTree(itemStack -> {
                    return getTooltipLines(Stream.of(itemStack), tooltipContext, tooltipFlag);
                }, itemStack2 -> {
                    return itemStack2.typeHolder().unwrapKey().map((v0) -> {
                        return v0.identifier();
                    }).stream();
                }, itemStacks);
            }, Util.backgroundExecutor());
            previous.cancel(true);
        });
    }

    public SearchTree<ItemStack> creativeNameSearch() {
        return this.creativeByNameSearch.join();
    }
}
