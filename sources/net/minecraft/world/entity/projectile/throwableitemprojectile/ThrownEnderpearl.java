package net.minecraft.world.entity.projectile.throwableitemprojectile;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/throwableitemprojectile/ThrownEnderpearl.class */
public class ThrownEnderpearl extends ThrowableItemProjectile {
    private long ticketTimer;

    public ThrownEnderpearl(final EntityType<? extends ThrownEnderpearl> type, final Level level) {
        super(type, level);
        this.ticketTimer = 0L;
    }

    public ThrownEnderpearl(final Level level, final LivingEntity mob, final ItemStack itemStack) {
        super(EntityTypes.ENDER_PEARL, mob, level, itemStack);
        this.ticketTimer = 0L;
    }

    @Override // net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile
    protected Item getDefaultItem() {
        return Items.ENDER_PEARL;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void setOwner(final EntityReference<Entity> owner) {
        deregisterFromCurrentOwner();
        super.setOwner(owner);
        registerToCurrentOwner();
    }

    private void deregisterFromCurrentOwner() {
        Entity owner = getOwner();
        if (owner instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) owner;
            serverPlayer.deregisterEnderPearl(this);
        }
    }

    private void registerToCurrentOwner() {
        Entity owner = getOwner();
        if (owner instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) owner;
            serverPlayer.registerEnderPearl(this);
        }
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.TraceableEntity
    public Entity getOwner() {
        if (this.owner != null) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                return this.owner.getEntity(serverLevel, Entity.class);
            }
        }
        return super.getOwner();
    }

    private static Entity findOwnerIncludingDeadPlayer(final ServerLevel serverLevel, final UUID uuid) {
        Entity owner = serverLevel.getEntityInAnyDimension(uuid);
        if (owner != null) {
            return owner;
        }
        return serverLevel.getServer().getPlayerList().getPlayer(uuid);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitEntity(final EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        hitResult.getEntity().hurt(damageSources().thrown(this, getOwner()), 0.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHit(final HitResult hitResult) {
        Endermite endermite;
        super.onHit(hitResult);
        for (int i = 0; i < 32; i++) {
            level().addParticle(ParticleTypes.PORTAL, getX(), getY() + (this.random.nextDouble() * 2.0d), getZ(), this.random.nextGaussian(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.random.nextGaussian());
        }
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (isRemoved()) {
                return;
            }
            Entity owner = getOwner();
            if (owner == null || !isAllowedToTeleportOwner(owner, level2)) {
                discard();
                return;
            }
            Vec3 teleportPos = oldPosition();
            if (owner instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) owner;
                if (player.connection.isAcceptingMessages()) {
                    if (this.random.nextFloat() < 0.05f && level2.isSpawningMonsters() && level2.getLevelData().getDifficulty() != Difficulty.PEACEFUL && (endermite = EntityTypes.ENDERMITE.create(level2, EntitySpawnReason.TRIGGERED)) != null) {
                        endermite.snapTo(owner.getX(), owner.getY(), owner.getZ(), owner.getYRot(), owner.getXRot());
                        level2.addFreshEntity(endermite);
                    }
                    if (isOnPortalCooldown()) {
                        owner.setPortalCooldown();
                    }
                    ServerPlayer newOwner = player.teleport(new TeleportTransition(level2, teleportPos, Vec3.ZERO, 0.0f, 0.0f, Relative.ROTATION, TeleportTransition.DO_NOTHING));
                    if (newOwner != null) {
                        newOwner.resetFallDistance();
                        newOwner.resetCurrentImpulseContext();
                        newOwner.hurtServer(player.level(), damageSources().enderPearl(), 5.0f);
                    }
                    playSound(level2, teleportPos);
                }
            } else {
                Entity newOwner2 = owner.teleport(new TeleportTransition(level2, teleportPos, Vec3.ZERO, owner.getYRot(), owner.getXRot(), TeleportTransition.DO_NOTHING));
                if (newOwner2 != null) {
                    newOwner2.resetFallDistance();
                }
                if (newOwner2 instanceof LivingEntity) {
                    LivingEntity livingEntity = (LivingEntity) newOwner2;
                    livingEntity.resetCurrentImpulseContext();
                }
                playSound(level2, teleportPos);
            }
            discard();
        }
    }

    private static boolean isAllowedToTeleportOwner(final Entity owner, final Level newLevel) {
        if (owner.level().dimension() == newLevel.dimension()) {
            if (owner instanceof LivingEntity) {
                LivingEntity livingOwner = (LivingEntity) owner;
                return livingOwner.isAlive() && !livingOwner.isSleeping();
            }
            return owner.isAlive();
        }
        return owner.canUsePortal(true);
    }

    /* JADX WARN: Removed duplicated region for block: B:23:0x008f A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:24:0x0090  */
    @Override // net.minecraft.world.entity.projectile.ThrowableProjectile, net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void tick() {
        /*
            r6 = this;
            r0 = r6
            net.minecraft.world.level.Level r0 = r0.level()
            r8 = r0
            r0 = r8
            boolean r0 = r0 instanceof net.minecraft.server.level.ServerLevel
            if (r0 == 0) goto L14
            r0 = r8
            net.minecraft.server.level.ServerLevel r0 = (net.minecraft.server.level.ServerLevel) r0
            r7 = r0
            goto L19
        L14:
            r0 = r6
            super.tick()
            return
        L19:
            r0 = r6
            net.minecraft.world.phys.Vec3 r0 = r0.position()
            double r0 = r0.x()
            int r0 = net.minecraft.core.SectionPos.blockToSectionCoord(r0)
            r8 = r0
            r0 = r6
            net.minecraft.world.phys.Vec3 r0 = r0.position()
            double r0 = r0.z()
            int r0 = net.minecraft.core.SectionPos.blockToSectionCoord(r0)
            r9 = r0
            r0 = r6
            net.minecraft.world.entity.EntityReference<net.minecraft.world.entity.Entity> r0 = r0.owner
            if (r0 == 0) goto L44
            r0 = r7
            r1 = r6
            net.minecraft.world.entity.EntityReference<net.minecraft.world.entity.Entity> r1 = r1.owner
            java.util.UUID r1 = r1.getUUID()
            net.minecraft.world.entity.Entity r0 = findOwnerIncludingDeadPlayer(r0, r1)
            goto L45
        L44:
            r0 = 0
        L45:
            r10 = r0
            r0 = r10
            boolean r0 = r0 instanceof net.minecraft.server.level.ServerPlayer
            if (r0 == 0) goto L84
            r0 = r10
            net.minecraft.server.level.ServerPlayer r0 = (net.minecraft.server.level.ServerPlayer) r0
            r11 = r0
            r0 = r10
            boolean r0 = r0.isAlive()
            if (r0 != 0) goto L84
            r0 = r11
            boolean r0 = r0.wonGame
            if (r0 != 0) goto L84
            r0 = r11
            net.minecraft.server.level.ServerLevel r0 = r0.level()
            net.minecraft.world.level.gamerules.GameRules r0 = r0.getGameRules()
            net.minecraft.world.level.gamerules.GameRule<java.lang.Boolean> r1 = net.minecraft.world.level.gamerules.GameRules.ENDER_PEARLS_VANISH_ON_DEATH
            java.lang.Object r0 = r0.get(r1)
            java.lang.Boolean r0 = (java.lang.Boolean) r0
            boolean r0 = r0.booleanValue()
            if (r0 == 0) goto L84
            r0 = r6
            r0.discard()
            goto L88
        L84:
            r0 = r6
            super.tick()
        L88:
            r0 = r6
            boolean r0 = r0.isAlive()
            if (r0 != 0) goto L90
            return
        L90:
            r0 = r6
            net.minecraft.world.phys.Vec3 r0 = r0.position()
            net.minecraft.core.BlockPos r0 = net.minecraft.core.BlockPos.containing(r0)
            r11 = r0
            r0 = r6
            r1 = r0
            long r1 = r1.ticketTimer
            r2 = 1
            long r1 = r1 - r2
            r2 = r1; r1 = r0; r0 = r2; 
            r1.ticketTimer = r2
            r1 = 0
            int r0 = (r0 > r1 ? 1 : (r0 == r1 ? 0 : -1))
            if (r0 <= 0) goto Lc1
            r0 = r8
            r1 = r11
            int r1 = r1.getX()
            int r1 = net.minecraft.core.SectionPos.blockToSectionCoord(r1)
            if (r0 != r1) goto Lc1
            r0 = r9
            r1 = r11
            int r1 = r1.getZ()
            int r1 = net.minecraft.core.SectionPos.blockToSectionCoord(r1)
            if (r0 == r1) goto Lda
        Lc1:
            r0 = r10
            boolean r0 = r0 instanceof net.minecraft.server.level.ServerPlayer
            if (r0 == 0) goto Lda
            r0 = r10
            net.minecraft.server.level.ServerPlayer r0 = (net.minecraft.server.level.ServerPlayer) r0
            r12 = r0
            r0 = r6
            r1 = r12
            r2 = r6
            long r1 = r1.registerAndUpdateEnderPearlTicket(r2)
            r0.ticketTimer = r1
        Lda:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl.tick():void");
    }

    private void playSound(final Level level, final Vec3 position) {
        level.playSound((Entity) null, position.x, position.y, position.z, SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS);
    }

    @Override // net.minecraft.world.entity.Entity
    public Entity teleport(final TeleportTransition transition) {
        Entity newEntity = super.teleport(transition);
        if (newEntity != null) {
            newEntity.placePortalTicket(BlockPos.containing(newEntity.position()));
        }
        return newEntity;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canTeleport(final Level from, final Level to) {
        if (from.dimension() == Level.END && to.dimension() == Level.OVERWORLD) {
            Entity owner = getOwner();
            if (owner instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) owner;
                return super.canTeleport(from, to) && player.seenCredits;
            }
        }
        return super.canTeleport(from, to);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void onInsideBlock(final BlockState state, final BooleanSupplier centerInsideBlock) {
        super.onInsideBlock(state, centerInsideBlock);
        if (state.is((BlockState) Blocks.END_GATEWAY)) {
            Entity owner = getOwner();
            if (owner instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) owner;
                player.onInsideBlock(state, centerInsideBlock);
            }
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void onRemoval(final Entity.RemovalReason reason) {
        if (reason != Entity.RemovalReason.UNLOADED_WITH_PLAYER) {
            deregisterFromCurrentOwner();
        }
        super.onRemoval(reason);
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void onAboveBubbleColumn(final boolean dragDown, final BlockPos pos) {
        Entity.handleOnAboveBubbleColumn(this, dragDown, pos);
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void onInsideBubbleColumn(final boolean dragDown) {
        Entity.handleOnInsideBubbleColumn(this, dragDown);
    }
}
