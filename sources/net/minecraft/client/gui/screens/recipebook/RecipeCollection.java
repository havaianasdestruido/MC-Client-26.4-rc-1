package net.minecraft.client.gui.screens.recipebook;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/RecipeCollection.class */
public class RecipeCollection {
    public static final RecipeCollection EMPTY = new RecipeCollection(List.of());
    private final List<RecipeDisplayEntry> entries;
    private final Set<RecipeDisplayId> craftable = new HashSet();
    private final Set<RecipeDisplayId> selected = new HashSet();

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/RecipeCollection$CraftableStatus.class */
    public enum CraftableStatus {
        ANY,
        CRAFTABLE,
        NOT_CRAFTABLE
    }

    public RecipeCollection(final List<RecipeDisplayEntry> recipes) {
        this.entries = recipes;
    }

    public void selectRecipes(final StackedItemContents stackedContents, final Predicate<RecipeDisplay> selector) {
        for (RecipeDisplayEntry entry : this.entries) {
            boolean isSelected = selector.test(entry.display());
            if (isSelected) {
                this.selected.add(entry.id());
            } else {
                this.selected.remove(entry.id());
            }
            if (isSelected && entry.canCraft(stackedContents)) {
                this.craftable.add(entry.id());
            } else {
                this.craftable.remove(entry.id());
            }
        }
    }

    public boolean isCraftable(final RecipeDisplayId recipe) {
        return this.craftable.contains(recipe);
    }

    public boolean hasCraftable() {
        return !this.craftable.isEmpty();
    }

    public boolean hasAnySelected() {
        return !this.selected.isEmpty();
    }

    public List<RecipeDisplayEntry> getRecipes() {
        return this.entries;
    }

    public List<RecipeDisplayEntry> getSelectedRecipes(final CraftableStatus selector) {
        Predicate<RecipeDisplayId> predicate;
        switch (selector.ordinal()) {
            case 0:
                Set<RecipeDisplayId> set = this.selected;
                Objects.requireNonNull(set);
                predicate = (v1) -> {
                    return r0.contains(v1);
                };
                break;
            case 1:
                Set<RecipeDisplayId> set2 = this.craftable;
                Objects.requireNonNull(set2);
                predicate = (v1) -> {
                    return r0.contains(v1);
                };
                break;
            case 2:
                predicate = recipe -> {
                    return this.selected.contains(recipe) && !this.craftable.contains(recipe);
                };
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        Predicate<RecipeDisplayId> predicate2 = predicate;
        List<RecipeDisplayEntry> result = new ArrayList<>();
        for (RecipeDisplayEntry entries : this.entries) {
            if (predicate2.test(entries.id())) {
                result.add(entries);
            }
        }
        return result;
    }
}
