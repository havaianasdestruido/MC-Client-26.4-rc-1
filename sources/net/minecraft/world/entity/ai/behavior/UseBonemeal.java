package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/UseBonemeal.class */
public class UseBonemeal extends Behavior<Villager> {
    private static final int BONEMEALING_DURATION = 80;
    private long nextWorkCycleTime;
    private long lastBonemealingSession;
    private int timeWorkedSoFar;
    private Optional<BlockPos> cropPos;

    public UseBonemeal() {
        super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
        this.cropPos = Optional.empty();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean checkExtraStartConditions(final ServerLevel level, final Villager body) {
        if (body.tickCount % 10 != 0) {
            return false;
        }
        if ((this.lastBonemealingSession != 0 && this.lastBonemealingSession + 160 > body.tickCount) || body.getInventory().countItem(Items.BONE_MEAL) <= 0) {
            return false;
        }
        this.cropPos = pickNextTarget(level, body);
        return this.cropPos.isPresent();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean canStillUse(final ServerLevel level, final Villager body, final long timestamp) {
        return this.timeWorkedSoFar < 80 && this.cropPos.isPresent();
    }

    private Optional<BlockPos> pickNextTarget(final ServerLevel level, final Villager body) {
        BlockPos.MutableBlockPos mutPos = new BlockPos.MutableBlockPos();
        RandomSource random = level.getRandom();
        Optional<BlockPos> result = Optional.empty();
        int count = 0;
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    mutPos.setWithOffset(body.blockPosition(), x, y, z);
                    if (validPos(mutPos, level)) {
                        count++;
                        if (random.nextInt(count) == 0) {
                            result = Optional.of(mutPos.immutable());
                        }
                    }
                }
            }
        }
        return result;
    }

    private boolean validPos(final BlockPos blockPos, final ServerLevel level) {
        BlockState state = level.getBlockState(blockPos);
        Block block = state.getBlock();
        if (block instanceof CropBlock) {
            CropBlock cropBlock = (CropBlock) block;
            if (!cropBlock.isMaxAge(state)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void start(final ServerLevel level, final Villager body, final long timestamp) {
        setCurrentCropAsTarget(body);
        body.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BONE_MEAL));
        this.nextWorkCycleTime = timestamp;
        this.timeWorkedSoFar = 0;
    }

    private void setCurrentCropAsTarget(final Villager body) {
        this.cropPos.ifPresent(pos -> {
            BlockPosTracker cropPosWrapper = new BlockPosTracker(pos);
            body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LOOK_TARGET, (MemoryModuleType) cropPosWrapper);
            body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.WALK_TARGET, (MemoryModuleType) new WalkTarget(cropPosWrapper, 0.5f, 1));
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void stop(final ServerLevel level, final Villager body, final long timestamp) {
        body.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.lastBonemealingSession = body.tickCount;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void tick(final ServerLevel level, final Villager body, final long timestamp) {
        BlockPos targetPos = this.cropPos.get();
        if (timestamp < this.nextWorkCycleTime || !targetPos.closerToCenterThan(body.position(), 1.0d)) {
            return;
        }
        ItemStack bonemealStack = ItemStack.EMPTY;
        SimpleContainer inventory = body.getInventory();
        int containerSize = inventory.getContainerSize();
        int i = 0;
        while (true) {
            if (i >= containerSize) {
                break;
            }
            ItemStack item = inventory.getItem(i);
            if (!item.is((ItemStack) Items.BONE_MEAL)) {
                i++;
            } else {
                bonemealStack = item;
                break;
            }
        }
        if (!bonemealStack.isEmpty() && BoneMealItem.growCrop(bonemealStack, level, targetPos)) {
            level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, targetPos, 15);
            this.cropPos = pickNextTarget(level, body);
            setCurrentCropAsTarget(body);
            this.nextWorkCycleTime = timestamp + 40;
        }
        this.timeWorkedSoFar++;
    }
}
