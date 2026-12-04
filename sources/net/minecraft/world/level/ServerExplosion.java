package net.minecraft.world.level;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundAddEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/ServerExplosion.class */
public class ServerExplosion implements Explosion {
    private static final ExplosionDamageCalculator EXPLOSION_DAMAGE_CALCULATOR = new ExplosionDamageCalculator();
    private static final int MAX_DROPS_PER_COMBINED_STACK = 16;
    private static final float LARGE_EXPLOSION_RADIUS = 2.0f;
    private final boolean fire;
    private final Explosion.BlockInteraction blockInteraction;
    private final ServerLevel level;
    private final Vec3 center;
    private final Entity source;
    private final float radius;
    private final DamageSource damageSource;
    private final ExplosionDamageCalculator damageCalculator;

    public ServerExplosion(final ServerLevel level, final Entity source, final DamageSource damageSource, final ExplosionDamageCalculator damageCalculator, final Vec3 center, final float radius, final boolean fire, final Explosion.BlockInteraction blockInteraction) {
        this.level = level;
        this.source = source;
        this.radius = radius;
        this.center = center;
        this.fire = fire;
        this.blockInteraction = blockInteraction;
        this.damageSource = damageSource == null ? level.damageSources().explosion(this) : damageSource;
        this.damageCalculator = damageCalculator == null ? makeDamageCalculator(source) : damageCalculator;
    }

    private ExplosionDamageCalculator makeDamageCalculator(final Entity source) {
        return source == null ? EXPLOSION_DAMAGE_CALCULATOR : new EntityBasedExplosionDamageCalculator(source);
    }

    public static float getSeenPercent(final Vec3 center, final Entity entity) {
        AABB bb = entity.getBoundingBox();
        double xs = 1.0d / (((bb.maxX - bb.minX) * 2.0d) + 1.0d);
        double ys = 1.0d / (((bb.maxY - bb.minY) * 2.0d) + 1.0d);
        double zs = 1.0d / (((bb.maxZ - bb.minZ) * 2.0d) + 1.0d);
        double xOffset = (1.0d - (Math.floor(1.0d / xs) * xs)) / 2.0d;
        double zOffset = (1.0d - (Math.floor(1.0d / zs) * zs)) / 2.0d;
        if (xs < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || ys < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || zs < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            return 0.0f;
        }
        int hits = 0;
        int count = 0;
        double d = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        while (true) {
            double xx = d;
            if (xx <= 1.0d) {
                double d2 = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
                while (true) {
                    double yy = d2;
                    if (yy <= 1.0d) {
                        double d3 = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
                        while (true) {
                            double zz = d3;
                            if (zz <= 1.0d) {
                                double x = Mth.lerp(xx, bb.minX, bb.maxX);
                                double y = Mth.lerp(yy, bb.minY, bb.maxY);
                                double z = Mth.lerp(zz, bb.minZ, bb.maxZ);
                                Vec3 from = new Vec3(x + xOffset, y, z + zOffset);
                                if (entity.level().clip(new ClipContext(from, center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity)).getType() == HitResult.Type.MISS) {
                                    hits++;
                                }
                                count++;
                                d3 = zz + zs;
                            }
                        }
                        d2 = yy + ys;
                    }
                }
                d = xx + xs;
            } else {
                return hits / count;
            }
        }
    }

    @Override // net.minecraft.world.level.Explosion
    public float radius() {
        return this.radius;
    }

    @Override // net.minecraft.world.level.Explosion
    public Vec3 center() {
        return this.center;
    }

    private List<BlockPos> calculateExplodedPositions() {
        Set<BlockPos> toBlowSet = new HashSet<>();
        for (int xx = 0; xx < 16; xx++) {
            for (int yy = 0; yy < 16; yy++) {
                for (int zz = 0; zz < 16; zz++) {
                    if (xx == 0 || xx == 15 || yy == 0 || yy == 15 || zz == 0 || zz == 15) {
                        double xd = ((xx / 15.0f) * 2.0f) - 1.0f;
                        double yd = ((yy / 15.0f) * 2.0f) - 1.0f;
                        double zd = ((zz / 15.0f) * 2.0f) - 1.0f;
                        double d = Math.sqrt((xd * xd) + (yd * yd) + (zd * zd));
                        double xd2 = xd / d;
                        double yd2 = yd / d;
                        double zd2 = zd / d;
                        float remainingPower = this.radius * (0.7f + (this.level.random.nextFloat() * 0.6f));
                        double xp = this.center.x;
                        double yp = this.center.y;
                        double zp = this.center.z;
                        while (remainingPower > 0.0f) {
                            BlockPos pos = BlockPos.containing(xp, yp, zp);
                            BlockState block = this.level.getBlockState(pos);
                            FluidState fluid = this.level.getFluidState(pos);
                            if (!this.level.isInWorldBounds(pos)) {
                                break;
                            }
                            Optional<Float> resistance = this.damageCalculator.getBlockExplosionResistance(this, this.level, pos, block, fluid);
                            if (resistance.isPresent()) {
                                remainingPower -= (resistance.get().floatValue() + 0.3f) * 0.3f;
                            }
                            if (remainingPower > 0.0f && this.damageCalculator.shouldBlockExplode(this, this.level, pos, block, remainingPower)) {
                                toBlowSet.add(pos);
                            }
                            xp += xd2 * 0.30000001192092896d;
                            yp += yd2 * 0.30000001192092896d;
                            zp += zd2 * 0.30000001192092896d;
                            remainingPower -= 0.22500001f;
                        }
                    }
                }
            }
        }
        return new ObjectArrayList(toBlowSet);
    }

    private void hurtEntities() {
        double d;
        if (this.radius < 1.0E-5f) {
            return;
        }
        float doubleRadius = this.radius * 2.0f;
        int x0 = Mth.floor((this.center.x - doubleRadius) - 1.0d);
        int x1 = Mth.floor(this.center.x + doubleRadius + 1.0d);
        int y0 = Mth.floor((this.center.y - doubleRadius) - 1.0d);
        int y1 = Mth.floor(this.center.y + doubleRadius + 1.0d);
        int z0 = Mth.floor((this.center.z - doubleRadius) - 1.0d);
        int z1 = Mth.floor(this.center.z + doubleRadius + 1.0d);
        List<Entity> entities = this.level.getEntities(this.source, new AABB(x0, y0, z0, x1, y1, z1));
        for (Entity entity : entities) {
            if (!entity.ignoreExplosion(this)) {
                double dist = Math.sqrt(entity.distanceToSqr(this.center)) / doubleRadius;
                if (dist <= 1.0d) {
                    Vec3 entityOrigin = entity instanceof PrimedTnt ? entity.position() : entity.getEyePosition();
                    Vec3 direction = entityOrigin.subtract(this.center).normalize();
                    boolean shouldDamageEntity = this.damageCalculator.shouldDamageEntity(this, entity);
                    float knockbackMultiplier = this.damageCalculator.getKnockbackMultiplier(entity);
                    float exposure = (shouldDamageEntity || knockbackMultiplier != 0.0f) ? getSeenPercent(this.center, entity) : 0.0f;
                    if (shouldDamageEntity && (this.source == null || this.source.doTeamsAllowDamage(entity))) {
                        entity.hurtServer(this.level, this.damageSource, this.damageCalculator.getEntityDamageAmount(this, entity, exposure));
                    }
                    if (entity.isPushedByExplosions()) {
                        if (entity instanceof LivingEntity) {
                            LivingEntity livingEntity = (LivingEntity) entity;
                            d = livingEntity.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE);
                        } else {
                            d = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
                        }
                        double knockbackResistance = d;
                        double knockbackPower = (1.0d - dist) * exposure * knockbackMultiplier * (1.0d - knockbackResistance);
                        Vec3 knockback = direction.scale(knockbackPower);
                        Entity controllingPassengerOrSelf = entity.getControllingPassengerOrSelf();
                        if (controllingPassengerOrSelf instanceof ServerPlayer) {
                            ServerPlayer serverPlayer = (ServerPlayer) controllingPassengerOrSelf;
                            serverPlayer.connection.send(new ClientboundAddEntityMotionPacket(entity.getId(), knockback));
                            if (entity.canSimulateMovement()) {
                                entity.pushFromExplosion(knockback);
                            }
                        } else {
                            entity.pushFromExplosion(knockback);
                        }
                    }
                    if (entity.is((TagKey) EntityTypeTags.REDIRECTABLE_PROJECTILE) && (entity instanceof Projectile)) {
                        Projectile projectile = (Projectile) entity;
                        projectile.setOwner(this.damageSource.getEntity());
                    }
                    entity.onExplosionHit(this.source);
                }
            }
        }
    }

    private void interactWithBlocks(final List<BlockPos> targetBlocks) {
        List<StackCollector> stacks = new ArrayList<>();
        Util.shuffle(targetBlocks, this.level.random);
        for (BlockPos pos : targetBlocks) {
            this.level.getBlockState(pos).onExplosionHit(this.level, pos, this, stack, position -> {
                addOrAppendStack(stacks, stack, position);
            });
        }
        for (StackCollector stack2 : stacks) {
            Block.popResource(this.level, stack2.pos, stack2.stack);
        }
    }

    private void createFire(final List<BlockPos> targetBlocks) {
        for (BlockPos pos : targetBlocks) {
            if (this.level.random.nextInt(3) == 0 && this.level.getBlockState(pos).isAir() && this.level.getBlockState(pos.below()).isSolidRender()) {
                this.level.setBlockAndUpdate(pos, BaseFireBlock.getState(this.level, pos));
            }
        }
    }

    public int explode() {
        this.level.gameEvent(this.source, GameEvent.EXPLODE, this.center);
        List<BlockPos> toBlow = calculateExplodedPositions();
        hurtEntities();
        if (interactsWithBlocks()) {
            ProfilerFiller profiler = Profiler.get();
            profiler.push("explosion_blocks");
            interactWithBlocks(toBlow);
            profiler.pop();
        }
        if (this.fire) {
            createFire(toBlow);
        }
        return toBlow.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/ServerExplosion$StackCollector.class */
    public static class StackCollector {
        private final BlockPos pos;
        private ItemStack stack;

        private StackCollector(final BlockPos pos, final ItemStack stack) {
            this.pos = pos;
            this.stack = stack;
        }

        public void tryMerge(final ItemStack input) {
            if (ItemEntity.areMergable(this.stack, input)) {
                this.stack = ItemEntity.merge(this.stack, input, 16);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void addOrAppendStack(final List<StackCollector> stacks, final ItemStack stack, final BlockPos pos) {
        for (StackCollector stackCollector : stacks) {
            stackCollector.tryMerge(stack);
            if (stack.isEmpty()) {
                return;
            }
        }
        stacks.add(new StackCollector(pos, stack));
    }

    private boolean interactsWithBlocks() {
        return this.blockInteraction != Explosion.BlockInteraction.KEEP;
    }

    @Override // net.minecraft.world.level.Explosion
    public ServerLevel level() {
        return this.level;
    }

    @Override // net.minecraft.world.level.Explosion
    public LivingEntity getIndirectSourceEntity() {
        return Explosion.getIndirectSourceEntity(this.source);
    }

    @Override // net.minecraft.world.level.Explosion
    public Entity getDirectSourceEntity() {
        return this.source;
    }

    public DamageSource getDamageSource() {
        return this.damageSource;
    }

    @Override // net.minecraft.world.level.Explosion
    public Explosion.BlockInteraction getBlockInteraction() {
        return this.blockInteraction;
    }

    @Override // net.minecraft.world.level.Explosion
    public boolean canTriggerBlocks() {
        if (this.blockInteraction != Explosion.BlockInteraction.TRIGGER_BLOCK) {
            return false;
        }
        if (this.source != null && this.source.is((Entity) EntityTypes.BREEZE_WIND_CHARGE)) {
            return ((Boolean) this.level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue();
        }
        return true;
    }

    @Override // net.minecraft.world.level.Explosion
    public boolean shouldAffectBlocklikeEntities() {
        boolean mobGriefingEnabled = ((Boolean) this.level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue();
        boolean isNotWindCharge = this.source == null || !(this.source.is((Entity) EntityTypes.BREEZE_WIND_CHARGE) || this.source.is((Entity) EntityTypes.WIND_CHARGE));
        if (mobGriefingEnabled) {
            return isNotWindCharge;
        }
        return this.blockInteraction.shouldAffectBlocklikeEntities() && isNotWindCharge;
    }

    public boolean isSmall() {
        return this.radius < 2.0f || !interactsWithBlocks();
    }
}
