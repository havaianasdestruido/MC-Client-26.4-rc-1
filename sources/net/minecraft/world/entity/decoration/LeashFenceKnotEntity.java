package net.minecraft.world.entity.decoration;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/decoration/LeashFenceKnotEntity.class */
public class LeashFenceKnotEntity extends BlockAttachedEntity {
    public static final double OFFSET_Y = 0.375d;

    public LeashFenceKnotEntity(final EntityType<? extends LeashFenceKnotEntity> type, final Level level) {
        super(type, level);
    }

    public LeashFenceKnotEntity(final Level level, final BlockPos pos) {
        super(EntityTypes.LEASH_KNOT, level, pos);
        setPos(pos.getX(), pos.getY(), pos.getZ());
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity
    protected void recalculateBoundingBox() {
        setPosRaw(this.pos.getX() + 0.5d, this.pos.getY() + 0.375d, this.pos.getZ() + 0.5d);
        double halfWidth = getType().getWidth() / 2.0d;
        double height = getType().getHeight();
        setBoundingBox(new AABB(getX() - halfWidth, getY(), getZ() - halfWidth, getX() + halfWidth, getY() + height, getZ() + halfWidth));
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldRenderAtSqrDistance(final double distance) {
        return distance < 1024.0d;
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity
    public void dropItem(final ServerLevel level, final Entity causedBy) {
        playSound(SoundEvents.LEAD_UNTIED);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
    }

    @Override // net.minecraft.world.entity.Entity
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 location) {
        if (level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player.getItemInHand(hand).is((ItemStack) Items.SHEARS)) {
            InteractionResult result = super.interact(player, hand, location);
            if (result instanceof InteractionResult.Success) {
                InteractionResult.Success success = (InteractionResult.Success) result;
                if (success.wasItemInteraction()) {
                    return result;
                }
            }
        }
        boolean attachedMob = false;
        List<Leashable> playerLeashable = Leashable.leashableLeashedTo(player);
        for (Leashable leashable : playerLeashable) {
            if (leashable.canHaveALeashAttachedTo(this)) {
                leashable.setLeashedTo(this, true);
                attachedMob = true;
            }
        }
        boolean anyDropped = false;
        if (!attachedMob && !player.isSecondaryUseActive()) {
            List<Leashable> knotLeashable = Leashable.leashableLeashedTo(this);
            for (Leashable mob : knotLeashable) {
                if (mob.canHaveALeashAttachedTo(player)) {
                    mob.setLeashedTo(player, true);
                    anyDropped = true;
                }
            }
        }
        if (attachedMob || anyDropped) {
            gameEvent(GameEvent.BLOCK_ATTACH, player);
            playSound(SoundEvents.LEAD_TIED);
            return InteractionResult.SUCCESS;
        }
        return super.interact(player, hand, location);
    }

    @Override // net.minecraft.world.entity.Entity
    public void notifyLeasheeRemoved(final Leashable entity) {
        if (Leashable.leashableLeashedTo(this).isEmpty()) {
            discard();
        }
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity
    public boolean survives() {
        return level().getBlockState(this.pos).is((TagKey) BlockTags.FENCES);
    }

    public static LeashFenceKnotEntity getOrCreateKnot(final Level level, final BlockPos pos) {
        return getKnot(level, pos).orElseGet(() -> {
            return createKnot(level, pos);
        });
    }

    public static Optional<LeashFenceKnotEntity> getKnot(final Level level, final BlockPos pos) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        List<LeashFenceKnotEntity> knots = level.getEntitiesOfClass(LeashFenceKnotEntity.class, new AABB(x - 1.0d, y - 1.0d, z - 1.0d, x + 1.0d, y + 1.0d, z + 1.0d));
        for (LeashFenceKnotEntity knot : knots) {
            if (knot.getPos().equals(pos)) {
                return Optional.of(knot);
            }
        }
        return Optional.empty();
    }

    public static LeashFenceKnotEntity createKnot(final Level level, final BlockPos pos) {
        LeashFenceKnotEntity knot = new LeashFenceKnotEntity(level, pos);
        level.addFreshEntity(knot);
        return knot;
    }

    public void playPlacementSound() {
        playSound(SoundEvents.LEAD_TIED);
    }

    @Override // net.minecraft.world.entity.Entity
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity serverEntity) {
        return new ClientboundAddEntityPacket(this, 0, getPos());
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getRopeHoldPosition(final float partialTickTime) {
        return getPosition(partialTickTime).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.2d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    @Override // net.minecraft.world.entity.Entity
    public ItemStack getPickResult() {
        return new ItemStack(Items.LEAD);
    }
}
