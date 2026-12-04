package net.minecraft.world.entity.decoration;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/entity/decoration/BlockAttachedEntity.class */
public abstract class BlockAttachedEntity extends Entity {
    public static final String TAG_BLOCK_POS = "block_pos";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int CHECK_INTERVAL = 100;
    private int ticksSinceLastCheck;
    protected BlockPos pos;
    protected DamageSource lastDamageSource;

    protected abstract void recalculateBoundingBox();

    public abstract boolean survives();

    public abstract void dropItem(ServerLevel level, Entity causedBy);

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockAttachedEntity(final EntityType<? extends BlockAttachedEntity> type, final Level level) {
        super(type, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockAttachedEntity(final EntityType<? extends BlockAttachedEntity> type, final Level level, final BlockPos pos) {
        this(type, level);
        this.pos = pos;
    }

    @Override // net.minecraft.world.entity.Entity
    public void tick() {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            checkBelowWorld();
            int i = this.ticksSinceLastCheck;
            this.ticksSinceLastCheck = i + 1;
            if (i >= 100) {
                this.ticksSinceLastCheck = 0;
                tickAtCheckInterval();
                if (!isRemoved() && !survives()) {
                    discard();
                    dropItem(level2, null);
                }
            }
        }
    }

    protected void tickAtCheckInterval() {
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPickable() {
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean skipAttackInteraction(final Entity source) {
        if (source instanceof Player) {
            Player player = (Player) source;
            if (!level().mayInteract(player, this.pos)) {
                return true;
            }
            return hurtOrSimulate(damageSources().playerAttack(player), 0.0f);
        }
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean hurtClient(final DamageSource source) {
        return !isInvulnerableToBase(source);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void kill(final ServerLevel level, final DamageSource source) {
        this.lastDamageSource = source;
        kill(level);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (isInvulnerableToBase(source)) {
            return false;
        }
        if (!((Boolean) level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() && (source.getEntity() instanceof Mob)) {
            return false;
        }
        if (!isRemoved()) {
            kill(level, source);
            markHurt();
            dropItem(level, source.getEntity());
            return true;
        }
        return true;
    }

    public DamageSource getLastDamageSource() {
        return this.lastDamageSource;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean ignoreExplosion(final Explosion explosion) {
        Entity directEntity = explosion.getDirectSourceEntity();
        if ((directEntity == null || !directEntity.isInWater()) && explosion.shouldAffectBlocklikeEntities()) {
            return super.ignoreExplosion(explosion);
        }
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    public void move(final MoverType moverType, final Vec3 delta) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (!isRemoved() && delta.lengthSqr() > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                kill(level2);
                dropItem(level2, null);
            }
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void push(final double xa, final double ya, final double za) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (!isRemoved() && (xa * xa) + (ya * ya) + (za * za) > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                kill(level2);
                dropItem(level2, null);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        output.store(TAG_BLOCK_POS, BlockPos.CODEC, getPos());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        BlockPos storedPos = (BlockPos) input.read(TAG_BLOCK_POS, BlockPos.CODEC).orElse(null);
        if (storedPos == null || !storedPos.closerThan(blockPosition(), 16.0d)) {
            LOGGER.error("Block-attached entity at invalid position: {}", storedPos);
        } else {
            this.pos = storedPos;
        }
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean repositionEntityAfterLoad() {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public void setPos(final double x, final double y, final double z) {
        this.pos = BlockPos.containing(x, y, z);
        recalculateBoundingBox();
        this.needsSync = true;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    @Override // net.minecraft.world.entity.Entity
    public void thunderHit(final ServerLevel level, final LightningBolt lightningBolt) {
    }

    @Override // net.minecraft.world.entity.Entity
    public void refreshDimensions() {
    }
}
