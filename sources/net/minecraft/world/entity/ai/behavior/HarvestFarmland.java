package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/HarvestFarmland.class */
public class HarvestFarmland extends Behavior<Villager> {
    private static final int HARVEST_DURATION = 200;
    public static final float SPEED_MODIFIER = 0.5f;
    private BlockPos aboveFarmlandPos;
    private long nextOkStartTime;
    private int timeWorkedSoFar;
    private final List<BlockPos> validFarmlandAroundVillager;

    public HarvestFarmland() {
        super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.SECONDARY_JOB_SITE, MemoryStatus.VALUE_PRESENT));
        this.validFarmlandAroundVillager = new ArrayList();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean checkExtraStartConditions(final ServerLevel level, final Villager body) {
        if (!((Boolean) level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() || !body.getVillagerData().profession().is(VillagerProfession.FARMER)) {
            return false;
        }
        BlockPos.MutableBlockPos mutPos = body.blockPosition().mutable();
        this.validFarmlandAroundVillager.clear();
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    mutPos.set(body.getX() + x, body.getY() + y, body.getZ() + z);
                    if (validPos(mutPos, level)) {
                        this.validFarmlandAroundVillager.add(mutPos.immutable());
                    }
                }
            }
        }
        this.aboveFarmlandPos = getValidFarmland(level);
        return this.aboveFarmlandPos != null;
    }

    private BlockPos getValidFarmland(final ServerLevel level) {
        if (this.validFarmlandAroundVillager.isEmpty()) {
            return null;
        }
        return this.validFarmlandAroundVillager.get(level.getRandom().nextInt(this.validFarmlandAroundVillager.size()));
    }

    /* JADX WARN: Code restructure failed: missing block: B:5:0x002e, code lost:
        if (r0.isMaxAge(r0) == false) goto L7;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private boolean validPos(final net.minecraft.core.BlockPos r4, final net.minecraft.server.level.ServerLevel r5) {
        /*
            r3 = this;
            r0 = r5
            r1 = r4
            net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState(r1)
            r6 = r0
            r0 = r6
            net.minecraft.world.level.block.Block r0 = r0.getBlock()
            r7 = r0
            r0 = r5
            r1 = r4
            net.minecraft.core.BlockPos r1 = r1.below()
            net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState(r1)
            net.minecraft.world.level.block.Block r0 = r0.getBlock()
            r8 = r0
            r0 = r7
            boolean r0 = r0 instanceof net.minecraft.world.level.block.CropBlock
            if (r0 == 0) goto L31
            r0 = r7
            net.minecraft.world.level.block.CropBlock r0 = (net.minecraft.world.level.block.CropBlock) r0
            r9 = r0
            r0 = r9
            r1 = r6
            boolean r0 = r0.isMaxAge(r1)
            if (r0 != 0) goto L40
        L31:
            r0 = r6
            boolean r0 = r0.isAir()
            if (r0 == 0) goto L44
            r0 = r8
            boolean r0 = r0 instanceof net.minecraft.world.level.block.FarmlandBlock
            if (r0 == 0) goto L44
        L40:
            r0 = 1
            goto L45
        L44:
            r0 = 0
        L45:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.ai.behavior.HarvestFarmland.validPos(net.minecraft.core.BlockPos, net.minecraft.server.level.ServerLevel):boolean");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void start(final ServerLevel level, final Villager body, final long timestamp) {
        if (timestamp > this.nextOkStartTime && this.aboveFarmlandPos != null) {
            body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LOOK_TARGET, (MemoryModuleType) new BlockPosTracker(this.aboveFarmlandPos));
            body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.WALK_TARGET, (MemoryModuleType) new WalkTarget(new BlockPosTracker(this.aboveFarmlandPos), 0.5f, 1));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void stop(final ServerLevel level, final Villager body, final long timestamp) {
        body.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        body.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.timeWorkedSoFar = 0;
        this.nextOkStartTime = timestamp + 40;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void tick(final ServerLevel level, final Villager body, final long timestamp) {
        if (this.aboveFarmlandPos != null && !this.aboveFarmlandPos.closerToCenterThan(body.position(), 1.0d)) {
            return;
        }
        if (this.aboveFarmlandPos != null && timestamp > this.nextOkStartTime) {
            BlockState blockState = level.getBlockState(this.aboveFarmlandPos);
            Block block = blockState.getBlock();
            Block blockBelow = level.getBlockState(this.aboveFarmlandPos.below()).getBlock();
            if (block instanceof CropBlock) {
                CropBlock cropBlock = (CropBlock) block;
                if (cropBlock.isMaxAge(blockState)) {
                    level.destroyBlock(this.aboveFarmlandPos, true, body);
                }
            }
            if (blockState.isAir() && (blockBelow instanceof FarmlandBlock) && body.hasFarmSeeds()) {
                SimpleContainer inventory = body.getInventory();
                int i = 0;
                while (true) {
                    if (i >= inventory.getContainerSize()) {
                        break;
                    }
                    ItemStack itemStack = inventory.getItem(i);
                    boolean ok = false;
                    if (!itemStack.isEmpty() && itemStack.is((TagKey) ItemTags.VILLAGER_PLANTABLE_SEEDS)) {
                        Item item = itemStack.getItem();
                        if (item instanceof BlockItem) {
                            BlockItem blockItem = (BlockItem) item;
                            BlockState place = blockItem.getBlock().defaultBlockState();
                            level.setBlockAndUpdate(this.aboveFarmlandPos, place);
                            level.gameEvent(GameEvent.BLOCK_PLACE, this.aboveFarmlandPos, GameEvent.Context.of(body, place));
                            ok = true;
                        }
                    }
                    if (!ok) {
                        i++;
                    } else {
                        level.playSound((Entity) null, this.aboveFarmlandPos.getX(), this.aboveFarmlandPos.getY(), this.aboveFarmlandPos.getZ(), SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0f, 1.0f);
                        itemStack.shrink(1);
                        if (itemStack.isEmpty()) {
                            inventory.setItem(i, ItemStack.EMPTY);
                        }
                    }
                }
            }
            if (block instanceof CropBlock) {
                CropBlock cropBlock2 = (CropBlock) block;
                if (!cropBlock2.isMaxAge(blockState)) {
                    this.validFarmlandAroundVillager.remove(this.aboveFarmlandPos);
                    this.aboveFarmlandPos = getValidFarmland(level);
                    if (this.aboveFarmlandPos != null) {
                        this.nextOkStartTime = timestamp + 20;
                        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.WALK_TARGET, (MemoryModuleType) new WalkTarget(new BlockPosTracker(this.aboveFarmlandPos), 0.5f, 1));
                        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LOOK_TARGET, (MemoryModuleType) new BlockPosTracker(this.aboveFarmlandPos));
                    }
                }
            }
        }
        this.timeWorkedSoFar++;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean canStillUse(final ServerLevel level, final Villager body, final long timestamp) {
        return this.timeWorkedSoFar < 200;
    }
}
