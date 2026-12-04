package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.OctahedralGroup;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/BedBlock.class */
public class BedBlock extends AbstractBedBlock {
    private final DyeColor color;
    private static final Map<Direction, VoxelShape> SHAPES = (Map) Util.make(() -> {
        VoxelShape northWestLeg = Block.box(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 3.0d, 3.0d, 3.0d);
        VoxelShape northEastLeg = Shapes.rotate(northWestLeg, OctahedralGroup.BLOCK_ROT_Y_90);
        return Shapes.rotateHorizontal(Shapes.or(Block.column(16.0d, 3.0d, 9.0d), northWestLeg, northEastLeg));
    });

    public BedBlock(final DyeColor color, final BlockBehaviour.Properties properties) {
        super(properties);
        this.color = color;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPES.get(getConnectedDirection(state).getOpposite());
    }

    @Override // net.minecraft.world.level.block.AbstractBedBlock
    protected EnvironmentAttribute<BedRule> getBedEnvironmentAttribute() {
        return EnvironmentAttributes.BED_RULE;
    }

    @Override // net.minecraft.world.level.block.AbstractBedBlock
    protected InteractionResult destroyOnUse(final BlockState state, final Level level, final BlockPos pos, final Player player) {
        level.removeBlock(pos, false);
        BlockPos blockPos = pos.relative(((Direction) state.getValue(FACING)).getOpposite());
        if (level.getBlockState(blockPos).is((BlockState) this)) {
            level.removeBlock(blockPos, false);
        }
        Vec3 boomPos = Vec3.atCenterOf(pos);
        level.explode((Entity) null, level.damageSources().badRespawnPointExplosion(boomPos), (ExplosionDamageCalculator) null, boomPos, 5.0f, true, Level.ExplosionInteraction.BLOCK);
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override // net.minecraft.world.level.block.AbstractBedBlock
    protected void destroyOnLeave(final Level level, final BlockPos pos) {
    }

    public DyeColor getColor() {
        return this.color;
    }
}
