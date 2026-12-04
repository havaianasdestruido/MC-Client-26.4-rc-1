package net.minecraft.world.entity.player;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.ObjectIterable;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntMaps;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Objects;

/* loaded from: client (1).jar:net/minecraft/world/entity/player/StackedContents.class */
public class StackedContents<T> {
    public final Reference2IntOpenHashMap<T> amounts = new Reference2IntOpenHashMap<>();

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/entity/player/StackedContents$IngredientInfo.class */
    public interface IngredientInfo<T> {
        boolean acceptsItem(T item);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/entity/player/StackedContents$Output.class */
    public interface Output<T> {
        void accept(T item);
    }

    private boolean hasAtLeast(final T item, final int count) {
        return this.amounts.getInt(item) >= count;
    }

    private void take(final T item, final int amount) {
        int previous = this.amounts.addTo(item, -amount);
        if (previous < amount) {
            throw new IllegalStateException("Took " + amount + " items, but only had " + previous);
        }
    }

    private void put(final T item, final int count) {
        this.amounts.addTo(item, count);
    }

    public boolean tryPick(final List<? extends IngredientInfo<T>> ingredients, final int amount, final Output<T> output) {
        return new RecipePicker(this, ingredients).tryPick(amount, output);
    }

    public int tryPickAll(final List<? extends IngredientInfo<T>> ingredients, final int maxSize, final Output<T> output) {
        return new RecipePicker(this, ingredients).tryPickAll(maxSize, output);
    }

    public void clear() {
        this.amounts.clear();
    }

    public void account(final T item, final int count) {
        put(item, count);
    }

    private List<T> getUniqueAvailableIngredientItems(final Iterable<? extends IngredientInfo<T>> ingredients) {
        ArrayList arrayList = new ArrayList();
        ObjectIterator it = Reference2IntMaps.fastIterable(this.amounts).iterator();
        while (it.hasNext()) {
            Reference2IntMap.Entry<T> availableItem = (Reference2IntMap.Entry) it.next();
            if (availableItem.getIntValue() > 0 && anyIngredientMatches(ingredients, availableItem.getKey())) {
                arrayList.add(availableItem.getKey());
            }
        }
        return arrayList;
    }

    private static <T> boolean anyIngredientMatches(final Iterable<? extends IngredientInfo<T>> ingredients, final T item) {
        for (IngredientInfo<T> ingredient : ingredients) {
            if (ingredient.acceptsItem(item)) {
                return true;
            }
        }
        return false;
    }

    /* JADX WARN: Multi-variable type inference failed */
    @VisibleForTesting
    public int getResultUpperBound(final List<? extends IngredientInfo<T>> ingredients) {
        int min = Integer.MAX_VALUE;
        ObjectIterable<Reference2IntMap.Entry<T>> availableItems = Reference2IntMaps.fastIterable(this.amounts);
        for (Object obj : ingredients) {
            IngredientInfo ingredientInfo = (IngredientInfo) obj;
            int max = 0;
            ObjectIterator it = availableItems.iterator();
            while (true) {
                if (it.hasNext()) {
                    Reference2IntMap.Entry<T> entry = (Reference2IntMap.Entry) it.next();
                    int itemCount = entry.getIntValue();
                    if (itemCount > max) {
                        if (ingredientInfo.acceptsItem(entry.getKey())) {
                            max = itemCount;
                        }
                        if (max >= min) {
                            break;
                        }
                    }
                } else {
                    min = max;
                    if (min == 0) {
                        break;
                    }
                }
            }
        }
        return min;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/player/StackedContents$RecipePicker.class */
    private class RecipePicker {
        private final List<? extends IngredientInfo<T>> ingredients;
        private final int ingredientCount;
        private final List<T> items;
        private final int itemCount;
        private final BitSet data;
        private final IntList path;
        static final /* synthetic */ boolean $assertionsDisabled;
        final /* synthetic */ StackedContents this$0;

        static {
            $assertionsDisabled = !StackedContents.class.desiredAssertionStatus();
        }

        public RecipePicker(final StackedContents this$0, final List<? extends IngredientInfo<T>> ingredients) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.path = new IntArrayList();
            this.ingredients = ingredients;
            this.ingredientCount = ingredients.size();
            this.items = this$0.getUniqueAvailableIngredientItems(ingredients);
            this.itemCount = this.items.size();
            this.data = new BitSet(visitedIngredientCount() + visitedItemCount() + satisfiedCount() + connectionCount() + residualCount());
            setInitialConnections();
        }

        private void setInitialConnections() {
            for (int ingredient = 0; ingredient < this.ingredientCount; ingredient++) {
                IngredientInfo<T> ingredientInfo = this.ingredients.get(ingredient);
                for (int item = 0; item < this.itemCount; item++) {
                    if (ingredientInfo.acceptsItem(this.items.get(item))) {
                        setConnection(item, ingredient);
                    }
                }
            }
        }

        public boolean tryPick(final int capacity, final Output<T> output) {
            if (capacity <= 0) {
                return true;
            }
            int satisfiedIngredientCount = 0;
            while (true) {
                IntList path = tryAssigningNewItem(capacity);
                if (path == null) {
                    break;
                }
                int assignedItem = path.getInt(0);
                this.this$0.take(this.items.get(assignedItem), capacity);
                int satisfiedIngredient = path.size() - 1;
                setSatisfied(path.getInt(satisfiedIngredient));
                satisfiedIngredientCount++;
                for (int i = 0; i < path.size() - 1; i++) {
                    if (isPathIndexItem(i)) {
                        int item = path.getInt(i);
                        int ingredient = path.getInt(i + 1);
                        assign(item, ingredient);
                    } else {
                        int item2 = path.getInt(i + 1);
                        int ingredient2 = path.getInt(i);
                        unassign(item2, ingredient2);
                    }
                }
            }
            boolean isValidAssignment = satisfiedIngredientCount == this.ingredientCount;
            boolean hasOutput = isValidAssignment && output != null;
            clearAllVisited();
            clearSatisfied();
            for (int ingredient3 = 0; ingredient3 < this.ingredientCount; ingredient3++) {
                int item3 = 0;
                while (true) {
                    if (item3 >= this.itemCount) {
                        break;
                    } else if (!isAssigned(item3, ingredient3)) {
                        item3++;
                    } else {
                        unassign(item3, ingredient3);
                        this.this$0.put(this.items.get(item3), capacity);
                        if (hasOutput) {
                            output.accept(this.items.get(item3));
                        }
                    }
                }
            }
            if ($assertionsDisabled || this.data.get(residualOffset(), residualOffset() + residualCount()).isEmpty()) {
                return isValidAssignment;
            }
            throw new AssertionError();
        }

        private static boolean isPathIndexItem(final int index) {
            return (index & 1) == 0;
        }

        private IntList tryAssigningNewItem(final int capacity) {
            IntList path;
            clearAllVisited();
            for (int item = 0; item < this.itemCount; item++) {
                if (this.this$0.hasAtLeast(this.items.get(item), capacity) && (path = findNewItemAssignmentPath(item)) != null) {
                    return path;
                }
            }
            return null;
        }

        private IntList findNewItemAssignmentPath(final int startingItem) {
            this.path.clear();
            visitItem(startingItem);
            this.path.add(startingItem);
            while (!this.path.isEmpty()) {
                int pathLength = this.path.size();
                if (isPathIndexItem(pathLength - 1)) {
                    int itemToAssign = this.path.getInt(pathLength - 1);
                    int ingredient = 0;
                    while (true) {
                        if (ingredient < this.ingredientCount) {
                            if (hasVisitedIngredient(ingredient) || !hasConnection(itemToAssign, ingredient) || isAssigned(itemToAssign, ingredient)) {
                                ingredient++;
                            } else {
                                visitIngredient(ingredient);
                                this.path.add(ingredient);
                                break;
                            }
                        } else {
                            break;
                        }
                    }
                } else {
                    int lastAssignedIngredient = this.path.getInt(pathLength - 1);
                    if (!isSatisfied(lastAssignedIngredient)) {
                        return this.path;
                    }
                    int item = 0;
                    while (true) {
                        if (item >= this.itemCount) {
                            break;
                        } else if (hasVisitedItem(item) || !isAssigned(item, lastAssignedIngredient)) {
                            item++;
                        } else if (!$assertionsDisabled && !hasConnection(item, lastAssignedIngredient)) {
                            throw new AssertionError();
                        } else {
                            visitItem(item);
                            this.path.add(item);
                        }
                    }
                }
                int newLength = this.path.size();
                if (newLength == pathLength) {
                    this.path.removeInt(newLength - 1);
                }
            }
            return null;
        }

        private int visitedIngredientOffset() {
            return 0;
        }

        private int visitedIngredientCount() {
            return this.ingredientCount;
        }

        private int visitedItemOffset() {
            return visitedIngredientOffset() + visitedIngredientCount();
        }

        private int visitedItemCount() {
            return this.itemCount;
        }

        private int satisfiedOffset() {
            return visitedItemOffset() + visitedItemCount();
        }

        private int satisfiedCount() {
            return this.ingredientCount;
        }

        private int connectionOffset() {
            return satisfiedOffset() + satisfiedCount();
        }

        private int connectionCount() {
            return this.ingredientCount * this.itemCount;
        }

        private int residualOffset() {
            return connectionOffset() + connectionCount();
        }

        private int residualCount() {
            return this.ingredientCount * this.itemCount;
        }

        private boolean isSatisfied(final int ingredient) {
            return this.data.get(getSatisfiedIndex(ingredient));
        }

        private void setSatisfied(final int ingredient) {
            this.data.set(getSatisfiedIndex(ingredient));
        }

        private int getSatisfiedIndex(final int ingredient) {
            if ($assertionsDisabled || (ingredient >= 0 && ingredient < this.ingredientCount)) {
                return satisfiedOffset() + ingredient;
            }
            throw new AssertionError();
        }

        private void clearSatisfied() {
            clearRange(satisfiedOffset(), satisfiedCount());
        }

        private void setConnection(final int item, final int ingredient) {
            this.data.set(getConnectionIndex(item, ingredient));
        }

        private boolean hasConnection(final int item, final int ingredient) {
            return this.data.get(getConnectionIndex(item, ingredient));
        }

        private int getConnectionIndex(final int item, final int ingredient) {
            if ($assertionsDisabled || (item >= 0 && item < this.itemCount)) {
                if ($assertionsDisabled || (ingredient >= 0 && ingredient < this.ingredientCount)) {
                    return connectionOffset() + (item * this.ingredientCount) + ingredient;
                }
                throw new AssertionError();
            }
            throw new AssertionError();
        }

        private boolean isAssigned(final int item, final int ingredient) {
            return this.data.get(getResidualIndex(item, ingredient));
        }

        private void assign(final int item, final int ingredient) {
            int residualIndex = getResidualIndex(item, ingredient);
            if (!$assertionsDisabled && this.data.get(residualIndex)) {
                throw new AssertionError();
            }
            this.data.set(residualIndex);
        }

        private void unassign(final int item, final int ingredient) {
            int residualIndex = getResidualIndex(item, ingredient);
            if (!$assertionsDisabled && !this.data.get(residualIndex)) {
                throw new AssertionError();
            }
            this.data.clear(residualIndex);
        }

        private int getResidualIndex(final int item, final int ingredient) {
            if ($assertionsDisabled || (item >= 0 && item < this.itemCount)) {
                if ($assertionsDisabled || (ingredient >= 0 && ingredient < this.ingredientCount)) {
                    return residualOffset() + (item * this.ingredientCount) + ingredient;
                }
                throw new AssertionError();
            }
            throw new AssertionError();
        }

        private void visitIngredient(final int item) {
            this.data.set(getVisitedIngredientIndex(item));
        }

        private boolean hasVisitedIngredient(final int ingredient) {
            return this.data.get(getVisitedIngredientIndex(ingredient));
        }

        private int getVisitedIngredientIndex(final int ingredient) {
            if ($assertionsDisabled || (ingredient >= 0 && ingredient < this.ingredientCount)) {
                return visitedIngredientOffset() + ingredient;
            }
            throw new AssertionError();
        }

        private void visitItem(final int item) {
            this.data.set(getVisitiedItemIndex(item));
        }

        private boolean hasVisitedItem(final int item) {
            return this.data.get(getVisitiedItemIndex(item));
        }

        private int getVisitiedItemIndex(final int item) {
            if ($assertionsDisabled || (item >= 0 && item < this.itemCount)) {
                return visitedItemOffset() + item;
            }
            throw new AssertionError();
        }

        private void clearAllVisited() {
            clearRange(visitedIngredientOffset(), visitedIngredientCount());
            clearRange(visitedItemOffset(), visitedItemCount());
        }

        private void clearRange(final int offset, final int count) {
            this.data.clear(offset, offset + count);
        }

        public int tryPickAll(final int maxSize, final Output<T> output) {
            int mid;
            int min = 0;
            int max = Math.min(maxSize, this.this$0.getResultUpperBound(this.ingredients)) + 1;
            while (true) {
                mid = (min + max) / 2;
                if (tryPick(mid, null)) {
                    if (max - min <= 1) {
                        break;
                    }
                    min = mid;
                } else {
                    max = mid;
                }
            }
            if (mid > 0) {
                tryPick(mid, output);
            }
            return mid;
        }
    }
}
