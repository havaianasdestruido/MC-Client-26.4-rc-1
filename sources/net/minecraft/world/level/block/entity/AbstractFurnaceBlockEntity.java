package net.minecraft.world.level.block.entity;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity.class */
public abstract class AbstractFurnaceBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, StackedContentsCompatible, RecipeCraftingHolder {
    protected static final int SLOT_INPUT = 0;
    protected static final int SLOT_FUEL = 1;
    protected static final int SLOT_RESULT = 2;
    public static final int DATA_LIT_TIME = 0;
    public static final int DATA_LIT_DURATION = 1;
    public static final int DATA_COOKING_PROGRESS = 2;
    public static final int DATA_COOKING_TOTAL_TIME = 3;
    public static final int NUM_DATA_VALUES = 4;
    public static final int BURN_TIME_STANDARD = 200;
    public static final int BURN_COOL_SPEED = 2;
    private static final int DEFAULT_COOKING_TIMER = 0;
    private static final int DEFAULT_COOKING_TOTAL_TIME = 0;
    private static final int DEFAULT_LIT_TIME_REMAINING = 0;
    private static final int DEFAULT_LIT_TOTAL_TIME = 0;
    private static final float DEFAULT_SPEED_MULTIPLIER = 1.0f;
    protected NonNullList<ItemStack> items;
    private int litTimeRemaining;
    private int litTotalTime;
    private int cookingTimer;
    private int cookingTotalTime;
    private float speedMultiplier;
    protected final ContainerData dataAccess;
    private final Reference2IntOpenHashMap<ResourceKey<Recipe<?>>> recipesUsed;
    private final RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> quickCheck;
    private static final int[] SLOTS_FOR_UP = {0};
    private static final int[] SLOTS_FOR_DOWN = {2, 1};
    private static final int[] SLOTS_FOR_SIDES = {1};
    private static final Codec<Map<ResourceKey<Recipe<?>>, Integer>> RECIPES_USED_CODEC = Codec.unboundedMap(Recipe.KEY_CODEC, Codec.INT);

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractFurnaceBlockEntity(final BlockEntityType<?> type, final BlockPos worldPosition, final BlockState blockState, final RecipeType<? extends AbstractCookingRecipe> recipeType) {
        super(type, worldPosition, blockState);
        this.items = NonNullList.withSize(3, ItemStack.EMPTY);
        this.speedMultiplier = 1.0f;
        this.dataAccess = new ContainerData(this) { // from class: net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.1
            final /* synthetic */ AbstractFurnaceBlockEntity this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public int get(final int dataId) {
                switch (dataId) {
                    case 0:
                        return this.this$0.litTimeRemaining;
                    case 1:
                        return this.this$0.litTotalTime;
                    case 2:
                        return this.this$0.cookingTimer;
                    case 3:
                        return this.this$0.cookingTotalTime;
                    default:
                        return 0;
                }
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public void set(final int dataId, final int value) {
                switch (dataId) {
                    case 0:
                        this.this$0.litTimeRemaining = value;
                        return;
                    case 1:
                        this.this$0.litTotalTime = value;
                        return;
                    case 2:
                        this.this$0.cookingTimer = value;
                        return;
                    case 3:
                        this.this$0.cookingTotalTime = value;
                        return;
                    default:
                        return;
                }
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public int getCount() {
                return 4;
            }
        };
        this.recipesUsed = new Reference2IntOpenHashMap<>();
        this.quickCheck = RecipeManager.createCheck(recipeType);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        this.cookingTimer = input.getIntOr("cooking_time_spent", 0);
        this.cookingTotalTime = input.getIntOr("cooking_total_time", 0);
        this.litTimeRemaining = input.getIntOr("lit_time_remaining", 0);
        this.litTotalTime = input.getIntOr("lit_total_time", 0);
        this.speedMultiplier = input.getFloatOr("speed_multiplier", 1.0f);
        this.recipesUsed.clear();
        this.recipesUsed.putAll((Map) input.read("RecipesUsed", RECIPES_USED_CODEC).orElse(Map.of()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("cooking_time_spent", this.cookingTimer);
        output.putInt("cooking_total_time", this.cookingTotalTime);
        output.putInt("lit_time_remaining", this.litTimeRemaining);
        output.putInt("lit_total_time", this.litTotalTime);
        output.putFloat("speed_multiplier", this.speedMultiplier);
        ContainerHelper.saveAllItems(output, this.items);
        output.store("RecipesUsed", RECIPES_USED_CODEC, this.recipesUsed);
    }

    public static void serverTick(final ServerLevel level, final BlockPos pos, BlockState state, final AbstractFurnaceBlockEntity entity) {
        boolean wasLit;
        boolean isLit;
        boolean changed = false;
        if (entity.litTimeRemaining > 0) {
            wasLit = true;
            entity.litTimeRemaining--;
            isLit = entity.litTimeRemaining > 0;
        } else {
            wasLit = false;
            isLit = false;
        }
        ItemStack fuel = entity.items.get(1);
        ItemStack ingredient = entity.items.get(0);
        boolean hasIngredient = !ingredient.isEmpty();
        boolean hasFuel = !fuel.isEmpty();
        if (isLit || (hasFuel && hasIngredient)) {
            if (hasIngredient) {
                SingleRecipeInput input = new SingleRecipeInput(ingredient);
                RecipeHolder<? extends AbstractCookingRecipe> recipe = entity.quickCheck.getRecipeFor(input, level).orElse(null);
                if (recipe != null) {
                    int maxStackSize = entity.getMaxStackSize();
                    ItemStack burnResult = recipe.value().assemble(input);
                    if (!burnResult.isEmpty() && canBurn(entity.items, maxStackSize, burnResult)) {
                        if (!isLit) {
                            int newLitTime = entity.getBurnDuration(level, fuel);
                            float newSpeedMultiplier = entity.getSpeedMultiplier(level, fuel);
                            entity.litTimeRemaining = newLitTime;
                            entity.litTotalTime = newLitTime;
                            entity.speedMultiplier = newSpeedMultiplier;
                            if (entity.cookingTotalTime > 0 && entity.cookingTimer < entity.cookingTotalTime) {
                                float completionRatio = entity.cookingTimer / entity.cookingTotalTime;
                                entity.cookingTotalTime = getTotalCookTime(recipe, entity);
                                entity.cookingTimer = (int) Math.ceil(completionRatio * entity.cookingTotalTime);
                            }
                            if (newLitTime > 0) {
                                consumeFuel(level, pos, entity.items, fuel);
                                isLit = true;
                                changed = true;
                            }
                        }
                        if (isLit) {
                            entity.cookingTimer++;
                            if (entity.cookingTimer >= entity.cookingTotalTime) {
                                entity.cookingTimer = 0;
                                entity.cookingTotalTime = getTotalCookTime(recipe, entity);
                                burn(entity.items, ingredient, burnResult);
                                entity.setRecipeUsed(recipe);
                                changed = true;
                            }
                        } else {
                            entity.cookingTimer = 0;
                        }
                    } else {
                        entity.cookingTimer = 0;
                    }
                }
            } else {
                entity.cookingTimer = 0;
            }
        } else if (entity.cookingTimer > 0) {
            entity.cookingTimer = Math.clamp(entity.cookingTimer - 2, 0, Math.max(0, entity.cookingTotalTime));
        }
        if (wasLit != isLit) {
            changed = true;
            state = state.setValue(AbstractFurnaceBlock.LIT, Boolean.valueOf(isLit));
            level.setBlockAndUpdate(pos, state);
        }
        if (changed) {
            setChanged(level, pos, state);
        }
    }

    private static void consumeFuel(final ServerLevel level, final BlockPos pos, final NonNullList<ItemStack> items, final ItemStack fuel) {
        Item fuelItem = fuel.getItem();
        ItemStackTemplate remainder = fuelItem.getCraftingRemainder();
        ItemStack newFuel = fuel;
        fuel.shrink(1);
        if (remainder != null) {
            if (fuel.isEmpty()) {
                newFuel = remainder.create();
            } else {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), remainder.create());
            }
        }
        items.set(1, newFuel);
    }

    private static boolean canBurn(final NonNullList<ItemStack> items, final int maxStackSize, final ItemStack burnResult) {
        ItemStack resultItemStack = items.get(2);
        if (resultItemStack.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(resultItemStack, burnResult)) {
            return false;
        }
        int resultCount = resultItemStack.getCount() + burnResult.count();
        int maxResultCount = Math.min(maxStackSize, burnResult.getMaxStackSize());
        return resultCount <= maxResultCount;
    }

    private static void burn(final NonNullList<ItemStack> items, final ItemStack inputItemStack, final ItemStack result) {
        ItemStack resultItemStack = items.get(2);
        if (resultItemStack.isEmpty()) {
            items.set(2, result.copy());
        } else {
            resultItemStack.grow(result.getCount());
        }
        if (inputItemStack.is((ItemStack) Items.WET_SPONGE) && !items.get(1).isEmpty() && items.get(1).is((ItemStack) Items.BUCKET)) {
            items.set(1, new ItemStack(Items.WATER_BUCKET));
        }
        inputItemStack.shrink(1);
    }

    protected int getBurnDuration(final ServerLevel level, final ItemStack fuelItem) {
        return ResolvableInt.getFromItem(fuelItem, DataComponents.COOKING_FUEL, (v0) -> {
            return v0.burnTime();
        }, getLootContext(level), 0);
    }

    protected float getSpeedMultiplier(final ServerLevel level, final ItemStack fuelItem) {
        return ResolvableFloat.getFromItem(fuelItem, DataComponents.COOKING_FUEL, (v0) -> {
            return v0.speedMultiplier();
        }, getLootContext(level), 1.0f);
    }

    private static int getTotalCookTime(final RecipeHolder<? extends AbstractCookingRecipe> recipe, final AbstractFurnaceBlockEntity entity) {
        int cookingTotalTime = recipe.value().cookingTime();
        return entity.speedMultiplier > 0.0f ? (int) Math.ceil(cookingTotalTime / entity.speedMultiplier) : cookingTotalTime;
    }

    private static int getTotalCookTime(final ServerLevel level, final AbstractFurnaceBlockEntity entity) {
        SingleRecipeInput input = new SingleRecipeInput(entity.getItem(0));
        return ((Integer) entity.quickCheck.getRecipeFor(input, level).map(recipeHolder -> {
            return Integer.valueOf(getTotalCookTime(recipeHolder, entity));
        }).orElse(200)).intValue();
    }

    @Override // net.minecraft.world.WorldlyContainer
    public int[] getSlotsForFace(final Direction direction) {
        if (direction == Direction.DOWN) {
            return SLOTS_FOR_DOWN;
        }
        if (direction == Direction.UP) {
            return SLOTS_FOR_UP;
        }
        return SLOTS_FOR_SIDES;
    }

    @Override // net.minecraft.world.WorldlyContainer
    public boolean canPlaceItemThroughFace(final int slot, final ItemStack itemStack, final Direction direction) {
        return canPlaceItem(slot, itemStack);
    }

    @Override // net.minecraft.world.WorldlyContainer
    public boolean canTakeItemThroughFace(final int slot, final ItemStack itemStack, final Direction direction) {
        if (direction == Direction.DOWN && slot == 1) {
            return itemStack.is((TagKey) ItemTags.FURNACE_FUEL_BOTTOM_TAKEABLE);
        }
        return true;
    }

    @Override // net.minecraft.world.Container
    public int getContainerSize() {
        return this.items.size();
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected void setItems(final NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.Container
    public void setItem(final int slot, final ItemStack itemStack) {
        ItemStack oldStack = this.items.get(slot);
        boolean same = !itemStack.isEmpty() && ItemStack.isSameItemSameComponents(oldStack, itemStack);
        this.items.set(slot, itemStack);
        itemStack.limitSize(getMaxStackSize(itemStack));
        if (slot != 0 || same) {
            return;
        }
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            this.cookingTotalTime = getTotalCookTime(serverLevel, this);
            this.cookingTimer = 0;
            setChanged();
        }
    }

    @Override // net.minecraft.world.Container
    public boolean canPlaceItem(final int slot, final ItemStack itemStack) {
        if (slot == 2) {
            return false;
        }
        if (slot == 1) {
            ItemStack fuelSlot = this.items.get(1);
            return itemStack.has(DataComponents.COOKING_FUEL) || (itemStack.is((ItemStack) Items.BUCKET) && !fuelSlot.is((ItemStack) Items.BUCKET));
        }
        return true;
    }

    @Override // net.minecraft.world.inventory.RecipeCraftingHolder
    public void setRecipeUsed(final RecipeHolder<?> recipeUsed) {
        if (recipeUsed != null) {
            ResourceKey<Recipe<?>> id = recipeUsed.id();
            this.recipesUsed.addTo(id, 1);
        }
    }

    @Override // net.minecraft.world.inventory.RecipeCraftingHolder
    public RecipeHolder<?> getRecipeUsed() {
        return null;
    }

    @Override // net.minecraft.world.inventory.RecipeCraftingHolder
    public void awardUsedRecipes(final Player player, final List<ItemStack> itemStacks) {
    }

    public void awardUsedRecipesAndPopExperience(final ServerPlayer player) {
        List<RecipeHolder<?>> recipesToAward = getRecipesToAwardAndPopExperience(player.level(), player.position());
        player.awardRecipes(recipesToAward);
        for (RecipeHolder<?> recipe : recipesToAward) {
            player.triggerRecipeCrafted(recipe, this.items);
        }
        this.recipesUsed.clear();
    }

    public List<RecipeHolder<?>> getRecipesToAwardAndPopExperience(final ServerLevel level, final Vec3 position) {
        List<RecipeHolder<?>> recipesToAward = new ArrayList<>();
        ObjectIterator it = this.recipesUsed.reference2IntEntrySet().iterator();
        while (it.hasNext()) {
            Reference2IntMap.Entry<ResourceKey<Recipe<?>>> entry = (Reference2IntMap.Entry) it.next();
            level.recipeAccess().byKey((ResourceKey) entry.getKey()).ifPresent(recipe -> {
                recipesToAward.add(recipe);
                Recipe patt0$temp = recipe.value();
                if (patt0$temp instanceof AbstractCookingRecipe) {
                    AbstractCookingRecipe cookingRecipe = (AbstractCookingRecipe) patt0$temp;
                    createExperience(level, position, entry.getIntValue(), cookingRecipe.experience());
                }
            });
        }
        return recipesToAward;
    }

    private static void createExperience(final ServerLevel level, final Vec3 position, final int amount, final float value) {
        int xpReward = Mth.floor(amount * value);
        float xpFraction = Mth.frac(amount * value);
        if (xpFraction != 0.0f && level.getRandom().nextFloat() < xpFraction) {
            xpReward++;
        }
        ExperienceOrb.award(level, position, xpReward);
    }

    @Override // net.minecraft.world.inventory.StackedContentsCompatible
    public void fillStackedContents(final StackedItemContents contents) {
        Iterator<ItemStack> it = this.items.iterator();
        while (it.hasNext()) {
            ItemStack itemStack = it.next();
            contents.accountStack(itemStack);
        }
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        super.preRemoveSideEffects(pos, state);
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            getRecipesToAwardAndPopExperience(serverLevel, Vec3.atCenterOf(pos));
        }
    }
}
