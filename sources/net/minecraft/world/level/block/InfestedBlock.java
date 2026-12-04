package net.minecraft.world.level.block;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/world/level/block/InfestedBlock.class */
public class InfestedBlock extends Block {
    private final Block hostBlock;
    private static final Map<Block, Block> BLOCK_BY_HOST_BLOCK = new IdentityHashMap();
    private static final Map<BlockState, BlockState> HOST_TO_INFESTED_STATES = new IdentityHashMap();
    private static final Map<BlockState, BlockState> INFESTED_TO_HOST_STATES = new IdentityHashMap();

    public InfestedBlock(final Block hostBlock, final BlockBehaviour.Properties properties) {
        super(properties.destroyTime(hostBlock.defaultDestroyTime() / 2.0f).explosionResistance(0.75f));
        this.hostBlock = hostBlock;
        BLOCK_BY_HOST_BLOCK.put(hostBlock, this);
    }

    public Block getHostBlock() {
        return this.hostBlock;
    }

    public static boolean isCompatibleHostBlock(final BlockState blockState) {
        return BLOCK_BY_HOST_BLOCK.containsKey(blockState.getBlock());
    }

    private void spawnInfestation(final ServerLevel level, final BlockPos pos) {
        Silverfish silverfish = EntityTypes.SILVERFISH.create(level, EntitySpawnReason.TRIGGERED);
        if (silverfish != null) {
            silverfish.snapTo(pos.getX() + 0.5d, pos.getY(), pos.getZ() + 0.5d, 0.0f, 0.0f);
            level.addFreshEntity(silverfish);
            silverfish.spawnAnim();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void spawnAfterBreak(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack tool, final boolean dropExperience, final Entity breaker) {
        super.spawnAfterBreak(state, level, pos, tool, dropExperience, breaker);
        if (((Boolean) level.getGameRules().get(GameRules.BLOCK_DROPS)).booleanValue() && !EnchantmentHelper.hasTag(tool, EnchantmentTags.PREVENTS_INFESTED_SPAWNS)) {
            spawnInfestation(level, pos);
        }
    }

    public static BlockState infestedStateByHost(final BlockState hostState) {
        return getNewStateWithProperties(HOST_TO_INFESTED_STATES, hostState, () -> {
            return BLOCK_BY_HOST_BLOCK.get(hostState.getBlock()).defaultBlockState();
        });
    }

    public BlockState hostStateByInfested(final BlockState infestedState) {
        return getNewStateWithProperties(INFESTED_TO_HOST_STATES, infestedState, () -> {
            return getHostBlock().defaultBlockState();
        });
    }

    private static BlockState getNewStateWithProperties(final Map<BlockState, BlockState> map, final BlockState oldState, final Supplier<BlockState> newStateSupplier) {
        return map.computeIfAbsent(oldState, k -> {
            BlockState newState = (BlockState) newStateSupplier.get();
            for (Property<?> property : k.getProperties()) {
                newState = BlockBehaviour.BlockStateBase.copyProperty(k, newState, property);
            }
            return newState;
        });
    }
}
