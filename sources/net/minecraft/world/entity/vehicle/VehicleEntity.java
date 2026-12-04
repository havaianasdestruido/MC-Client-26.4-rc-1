package net.minecraft.world.entity.vehicle;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/VehicleEntity.class */
public abstract class VehicleEntity extends Entity {
    protected static final EntityDataAccessor<Integer> DATA_ID_HURT = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Integer> DATA_ID_HURTDIR = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Float> DATA_ID_DAMAGE = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);

    protected abstract Item getDropItem();

    public VehicleEntity(final EntityType<?> type, final Level level) {
        super(type, level);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean hurtClient(final DamageSource source) {
        return true;
    }

    /* JADX WARN: Removed duplicated region for block: B:25:0x008a  */
    /* JADX WARN: Removed duplicated region for block: B:29:? A[RETURN, SYNTHETIC] */
    @Override // net.minecraft.world.entity.Entity
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean hurtServer(final net.minecraft.server.level.ServerLevel r6, final net.minecraft.world.damagesource.DamageSource r7, final float r8) {
        /*
            r5 = this;
            r0 = r5
            boolean r0 = r0.isRemoved()
            if (r0 == 0) goto L9
            r0 = 1
            return r0
        L9:
            r0 = r5
            r1 = r7
            boolean r0 = r0.isInvulnerableToBase(r1)
            if (r0 == 0) goto L13
            r0 = 0
            return r0
        L13:
            r0 = r5
            r1 = r5
            int r1 = r1.getHurtDir()
            int r1 = -r1
            r0.setHurtDir(r1)
            r0 = r5
            r1 = 10
            r0.setHurtTime(r1)
            r0 = r5
            r0.markHurt()
            r0 = r5
            r1 = r5
            float r1 = r1.getDamage()
            r2 = r8
            r3 = 1092616192(0x41200000, float:10.0)
            float r2 = r2 * r3
            float r1 = r1 + r2
            r0.setDamage(r1)
            r0 = r5
            net.minecraft.core.Holder$Reference<net.minecraft.world.level.gameevent.GameEvent> r1 = net.minecraft.world.level.gameevent.GameEvent.ENTITY_DAMAGE
            r2 = r7
            net.minecraft.world.entity.Entity r2 = r2.getEntity()
            r0.gameEvent(r1, r2)
            r0 = r7
            net.minecraft.world.entity.Entity r0 = r0.getEntity()
            r11 = r0
            r0 = r11
            boolean r0 = r0 instanceof net.minecraft.world.entity.player.Player
            if (r0 == 0) goto L62
            r0 = r11
            net.minecraft.world.entity.player.Player r0 = (net.minecraft.world.entity.player.Player) r0
            r10 = r0
            r0 = r10
            net.minecraft.world.entity.player.Abilities r0 = r0.getAbilities()
            boolean r0 = r0.instabuild
            if (r0 == 0) goto L62
            r0 = 1
            goto L63
        L62:
            r0 = 0
        L63:
            r9 = r0
            r0 = r9
            if (r0 != 0) goto L74
            r0 = r5
            float r0 = r0.getDamage()
            r1 = 1109393408(0x42200000, float:40.0)
            int r0 = (r0 > r1 ? 1 : (r0 == r1 ? 0 : -1))
            if (r0 > 0) goto L7c
        L74:
            r0 = r5
            r1 = r7
            boolean r0 = r0.shouldSourceDestroy(r1)
            if (r0 == 0) goto L85
        L7c:
            r0 = r5
            r1 = r6
            r2 = r7
            r0.destroy(r1, r2)
            goto L8e
        L85:
            r0 = r9
            if (r0 == 0) goto L8e
            r0 = r5
            r0.discard()
        L8e:
            r0 = 1
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.vehicle.VehicleEntity.hurtServer(net.minecraft.server.level.ServerLevel, net.minecraft.world.damagesource.DamageSource, float):boolean");
    }

    protected boolean shouldSourceDestroy(final DamageSource source) {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean ignoreExplosion(final Explosion explosion) {
        return (explosion.getIndirectSourceEntity() instanceof Mob) && !((Boolean) explosion.level().getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue();
    }

    public void destroy(final ServerLevel level, final Item dropItem) {
        kill(level);
        if (!((Boolean) level.getGameRules().get(GameRules.ENTITY_DROPS)).booleanValue()) {
            return;
        }
        ItemStack itemStack = new ItemStack(dropItem);
        itemStack.set(DataComponents.CUSTOM_NAME, getCustomName());
        spawnAtLocation(level, itemStack);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(DATA_ID_HURT, 0);
        entityData.define(DATA_ID_HURTDIR, 1);
        entityData.define(DATA_ID_DAMAGE, Float.valueOf(0.0f));
    }

    public void setHurtTime(final int hurtTime) {
        this.entityData.set(DATA_ID_HURT, Integer.valueOf(hurtTime));
    }

    public void setHurtDir(final int hurtDir) {
        this.entityData.set(DATA_ID_HURTDIR, Integer.valueOf(hurtDir));
    }

    public void setDamage(final float damage) {
        this.entityData.set(DATA_ID_DAMAGE, Float.valueOf(damage));
    }

    public float getDamage() {
        return ((Float) this.entityData.get(DATA_ID_DAMAGE)).floatValue();
    }

    public int getHurtTime() {
        return ((Integer) this.entityData.get(DATA_ID_HURT)).intValue();
    }

    public int getHurtDir() {
        return ((Integer) this.entityData.get(DATA_ID_HURTDIR)).intValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void destroy(final ServerLevel level, final DamageSource source) {
        destroy(level, getDropItem());
    }

    @Override // net.minecraft.world.entity.Entity
    public int getDimensionChangingDelay() {
        return 10;
    }
}
