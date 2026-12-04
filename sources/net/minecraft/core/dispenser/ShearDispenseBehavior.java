package net.minecraft.core.dispenser;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/ShearDispenseBehavior.class */
public class ShearDispenseBehavior implements DispenseBehavior {
    public static final ShearDispenseBehavior INSTANCE = new ShearDispenseBehavior();
    public static final MapCodec<ShearDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private ShearDispenseBehavior() {
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public DispenseBehavior.DispenseResult execute(final BlockSource source, final ItemStack dispensed) {
        ServerLevel level = source.level();
        BlockPos pos = source.pos().relative((Direction) source.state().getValue(DispenserBlock.FACING));
        if (tryShearBeehive(level, dispensed, pos) || tryShearEntity(level, pos, dispensed)) {
            dispensed.hurtAndBreak(1, level, null, itemStack -> {
            });
            return DispenseBehavior.DispenseResult.success(dispensed);
        }
        return DispenseBehavior.DispenseResult.failure();
    }

    private static boolean tryShearBeehive(final ServerLevel level, final ItemStack tool, final BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(BlockTags.BEEHIVES, s -> {
            return s.getBlock() instanceof BeehiveBlock;
        })) {
            int honeyLevel = ((Integer) state.getValueOrElse(BeehiveBlock.HONEY_LEVEL, 0)).intValue();
            if (honeyLevel >= 5) {
                level.playSound((Entity) null, pos, SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS);
                BeehiveBlock.dropHoneycomb(level, tool, state, level.getBlockEntity(pos), null, pos);
                ((BeehiveBlock) state.getBlock()).releaseBeesAndResetHoneyLevel(level, state, pos, null, BeehiveBlockEntity.BeeReleaseStatus.BEE_RELEASED);
                level.gameEvent((Entity) null, GameEvent.SHEAR, pos);
                return true;
            }
            return false;
        }
        return false;
    }

    private static boolean tryShearEntity(final ServerLevel level, final BlockPos pos, final ItemStack tool) {
        List<Entity> entities = level.getEntitiesOfClass(Entity.class, new AABB(pos), EntitySelector.NO_SPECTATORS);
        for (Entity entity : entities) {
            if (entity.shearOffAllLeashConnections(null)) {
                return true;
            }
            if (entity.isAlive() && (entity instanceof Shearable)) {
                Shearable shearable = (Shearable) entity;
                if (shearable.readyForShearing()) {
                    shearable.shear(level, SoundSource.BLOCKS, tool);
                    level.gameEvent((Entity) null, GameEvent.SHEAR, pos);
                    return true;
                }
            }
        }
        return false;
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public MapCodec<ShearDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
