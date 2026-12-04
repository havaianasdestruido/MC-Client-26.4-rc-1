package net.minecraft.world.level.block.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Clearable;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/CampfireBlockEntity.class */
public class CampfireBlockEntity extends BlockEntity implements Clearable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int BURN_COOL_SPEED = 2;
    private static final int NUM_SLOTS = 4;
    private final NonNullList<ItemStack> items;
    private final int[] cookingProgress;
    private final int[] cookingTime;

    public CampfireBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.CAMPFIRE, worldPosition, blockState);
        this.items = NonNullList.withSize(4, ItemStack.EMPTY);
        this.cookingProgress = new int[4];
        this.cookingTime = new int[4];
    }

    public static void cookTick(final ServerLevel level, final BlockPos pos, final BlockState state, final CampfireBlockEntity entity, final RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> recipeCache) {
        boolean changed = false;
        for (int slot = 0; slot < entity.items.size(); slot++) {
            ItemStack itemStack = entity.items.get(slot);
            if (!itemStack.isEmpty()) {
                changed = true;
                int[] iArr = entity.cookingProgress;
                int i = slot;
                iArr[i] = iArr[i] + 1;
                if (entity.cookingProgress[slot] >= entity.cookingTime[slot]) {
                    SingleRecipeInput input = new SingleRecipeInput(itemStack);
                    ItemStack result = (ItemStack) recipeCache.getRecipeFor(input, level).map(r -> {
                        return ((CampfireCookingRecipe) r.value()).assemble(input);
                    }).orElse(itemStack);
                    if (result.isItemEnabled(level.enabledFeatures())) {
                        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), result);
                        entity.items.set(slot, ItemStack.EMPTY);
                        level.sendBlockUpdated(pos, state, state, 3);
                        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
                    }
                }
            }
        }
        if (changed) {
            setChanged(level, pos, state);
        }
    }

    public static void cooldownTick(final Level level, final BlockPos pos, final BlockState state, final CampfireBlockEntity entity) {
        boolean changed = false;
        for (int slot = 0; slot < entity.items.size(); slot++) {
            if (entity.cookingProgress[slot] > 0) {
                changed = true;
                entity.cookingProgress[slot] = Math.clamp(entity.cookingProgress[slot] - 2, 0, Math.max(0, entity.cookingTime[slot]));
            }
        }
        if (changed) {
            setChanged(level, pos, state);
        }
    }

    public static void particleTick(final Level level, final BlockPos pos, final BlockState state, final CampfireBlockEntity entity) {
        RandomSource random = level.getRandom();
        if (random.nextFloat() < 0.11f) {
            for (int i = 0; i < random.nextInt(2) + 2; i++) {
                CampfireBlock.makeParticles(level, pos, ((Boolean) state.getValue(CampfireBlock.SIGNAL_FIRE)).booleanValue(), false);
            }
        }
        int rotation = ((Direction) state.getValue(CampfireBlock.FACING)).get2DDataValue();
        for (int slot = 0; slot < entity.items.size(); slot++) {
            if (!entity.items.get(slot).isEmpty() && random.nextFloat() < 0.2f) {
                Direction direction = Direction.from2DDataValue(Math.floorMod(slot + rotation, 4));
                double x = ((pos.getX() + 0.5d) - (direction.getStepX() * 0.3125f)) + (direction.getClockWise().getStepX() * 0.3125f);
                double y = pos.getY() + 0.5d;
                double z = ((pos.getZ() + 0.5d) - (direction.getStepZ() * 0.3125f)) + (direction.getClockWise().getStepZ() * 0.3125f);
                for (int i2 = 0; i2 < 4; i2++) {
                    level.addParticle(ParticleTypes.SMOKE, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 5.0E-4d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
            }
        }
    }

    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.items.clear();
        ContainerHelper.loadAllItems(input, this.items);
        input.getIntArray("CookingTimes").ifPresentOrElse(cookingTimes -> {
            System.arraycopy(cookingTimes, 0, this.cookingProgress, 0, Math.min(this.cookingTime.length, cookingTimes.length));
        }, () -> {
            Arrays.fill(this.cookingProgress, 0);
        });
        input.getIntArray("CookingTotalTimes").ifPresentOrElse(cookingTimes2 -> {
            System.arraycopy(cookingTimes2, 0, this.cookingTime, 0, Math.min(this.cookingTime.length, cookingTimes2.length));
        }, () -> {
            Arrays.fill(this.cookingTime, 0);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items, true);
        output.putIntArray("CookingTimes", this.cookingProgress);
        output.putIntArray("CookingTotalTimes", this.cookingTime);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER);
        try {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, registries);
            ContainerHelper.saveAllItems(output, this.items, true);
            CompoundTag buildResult = output.buildResult();
            reporter.close();
            return buildResult;
        } catch (Throwable th) {
            try {
                reporter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public boolean placeFood(final ServerLevel serverLevel, final LivingEntity sourceEntity, final ItemStack placeItem) {
        for (int slot = 0; slot < this.items.size(); slot++) {
            ItemStack item = this.items.get(slot);
            if (item.isEmpty()) {
                Optional<RecipeHolder<CampfireCookingRecipe>> recipe = serverLevel.recipeAccess().getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SingleRecipeInput(placeItem), serverLevel);
                if (recipe.isEmpty()) {
                    return false;
                }
                this.cookingTime[slot] = recipe.get().value().cookingTime();
                this.cookingProgress[slot] = 0;
                this.items.set(slot, placeItem.consumeAndReturn(1, sourceEntity));
                serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, getBlockPos(), GameEvent.Context.of(sourceEntity, getBlockState()));
                markUpdated();
                return true;
            }
        }
        return false;
    }

    private void markUpdated() {
        setChanged();
        getLevel().sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
    }

    @Override // net.minecraft.world.Clearable
    public void clearContent() {
        this.items.clear();
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        if (this.level != null) {
            Containers.dropContents(this.level, pos, getItems());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void applyImplicitComponents(final DataComponentGetter components) {
        super.applyImplicitComponents(components);
        ((ItemContainerContents) components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)).copyInto(getItems());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(getItems()));
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void removeComponentsFromTag(final ValueOutput output) {
        output.discard(ContainerHelper.TAG_ITEMS);
    }
}
