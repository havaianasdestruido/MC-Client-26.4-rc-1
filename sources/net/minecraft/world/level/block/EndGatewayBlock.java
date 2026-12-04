package net.minecraft.world.level.block;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/EndGatewayBlock.class */
public class EndGatewayBlock extends BaseEntityBlock implements Portal {
    /* JADX INFO: Access modifiers changed from: protected */
    public EndGatewayBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        return new TheEndGatewayBlockEntity(worldPosition, blockState);
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState blockState, final BlockEntityType<T> type) {
        return createTickerHelper(type, BlockEntityTypes.END_GATEWAY, level.isClientSide() ? TheEndGatewayBlockEntity::beamAnimationTick : TheEndGatewayBlockEntity::portalTick);
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof TheEndGatewayBlockEntity)) {
            return;
        }
        TheEndGatewayBlockEntity theEndGatewayBlockEntity = (TheEndGatewayBlockEntity) blockEntity;
        int particleCount = theEndGatewayBlockEntity.getParticleAmount();
        for (int i = 0; i < particleCount; i++) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + random.nextDouble();
            double xa = (random.nextDouble() - 0.5d) * 0.5d;
            double ya = (random.nextDouble() - 0.5d) * 0.5d;
            double za = (random.nextDouble() - 0.5d) * 0.5d;
            int flip = (random.nextInt(2) * 2) - 1;
            if (random.nextBoolean()) {
                z = pos.getZ() + 0.5d + (0.25d * flip);
                za = random.nextFloat() * 2.0f * flip;
            } else {
                x = pos.getX() + 0.5d + (0.25d * flip);
                xa = random.nextFloat() * 2.0f * flip;
            }
            level.addParticle(ParticleTypes.PORTAL, x, y, z, xa, ya, za);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return ItemStack.EMPTY;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canBeReplaced(final BlockState state, final Fluid fluid) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
        if (entity.canUsePortal(false)) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (!level.isClientSide() && (blockEntity instanceof TheEndGatewayBlockEntity)) {
                TheEndGatewayBlockEntity endGatewayBlockEntity = (TheEndGatewayBlockEntity) blockEntity;
                if (!endGatewayBlockEntity.isCoolingDown()) {
                    entity.setAsInsidePortal(this, pos);
                    TheEndGatewayBlockEntity.triggerCooldown(level, pos, state, endGatewayBlockEntity);
                }
            }
        }
    }

    @Override // net.minecraft.world.level.block.Portal
    public TeleportTransition getPortalDestination(final ServerLevel currentLevel, final Entity entity, final BlockPos portalEntryPos) {
        BlockEntity blockEntity = currentLevel.getBlockEntity(portalEntryPos);
        if (!(blockEntity instanceof TheEndGatewayBlockEntity)) {
            return null;
        }
        TheEndGatewayBlockEntity endGatewayBlockEntity = (TheEndGatewayBlockEntity) blockEntity;
        Vec3 teleportPosition = endGatewayBlockEntity.getPortalPosition(currentLevel, portalEntryPos);
        if (teleportPosition == null) {
            return null;
        }
        if (entity instanceof ThrownEnderpearl) {
            return new TeleportTransition(currentLevel, teleportPosition, Vec3.ZERO, 0.0f, 0.0f, Set.of(), TeleportTransition.PLACE_PORTAL_TICKET);
        }
        return new TeleportTransition(currentLevel, teleportPosition, Vec3.ZERO, 0.0f, 0.0f, Relative.union(Relative.DELTA, Relative.ROTATION), TeleportTransition.PLACE_PORTAL_TICKET);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.INVISIBLE;
    }
}
