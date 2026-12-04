package net.minecraft.world.damagesource;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/damagesource/DamageSources.class */
public class DamageSources {
    private final HolderGetter<DamageType> damageTypes;
    private final DamageSource inFire = source(DamageTypes.IN_FIRE);
    private final DamageSource campfire = source(DamageTypes.CAMPFIRE);
    private final DamageSource lightningBolt = source(DamageTypes.LIGHTNING_BOLT);
    private final DamageSource onFire = source(DamageTypes.ON_FIRE);
    private final DamageSource lava = source(DamageTypes.LAVA);
    private final DamageSource hotFloor = source(DamageTypes.HOT_FLOOR);
    private final DamageSource inWall = source(DamageTypes.IN_WALL);
    private final DamageSource cramming = source(DamageTypes.CRAMMING);
    private final DamageSource drown = source(DamageTypes.DROWN);
    private final DamageSource starve = source(DamageTypes.STARVE);
    private final DamageSource cactus = source(DamageTypes.CACTUS);
    private final DamageSource fall = source(DamageTypes.FALL);
    private final DamageSource enderPearl = source(DamageTypes.ENDER_PEARL);
    private final DamageSource flyIntoWall = source(DamageTypes.FLY_INTO_WALL);
    private final DamageSource fellOutOfWorld = source(DamageTypes.FELL_OUT_OF_WORLD);
    private final DamageSource generic = source(DamageTypes.GENERIC);
    private final DamageSource magic = source(DamageTypes.MAGIC);
    private final DamageSource wither = source(DamageTypes.WITHER);
    private final DamageSource dragonBreath = source(DamageTypes.DRAGON_BREATH);
    private final DamageSource dryOut = source(DamageTypes.DRY_OUT);
    private final DamageSource sweetBerryBush = source(DamageTypes.SWEET_BERRY_BUSH);
    private final DamageSource freeze = source(DamageTypes.FREEZE);
    private final DamageSource stalagmite = source(DamageTypes.STALAGMITE);
    private final DamageSource outsideBorder = source(DamageTypes.OUTSIDE_BORDER);
    private final DamageSource genericKill = source(DamageTypes.GENERIC_KILL);

    public DamageSources(final HolderGetter.Provider registries) {
        this.damageTypes = registries.lookupOrThrow(Registries.DAMAGE_TYPE);
    }

    private DamageSource source(final ResourceKey<DamageType> key) {
        return new DamageSource(this.damageTypes.getOrThrow(key));
    }

    private DamageSource source(final ResourceKey<DamageType> key, final Entity cause) {
        return new DamageSource(this.damageTypes.getOrThrow(key), cause);
    }

    private DamageSource source(final ResourceKey<DamageType> key, final Entity directEntity, final Entity causingEntity) {
        return new DamageSource(this.damageTypes.getOrThrow(key), directEntity, causingEntity);
    }

    public DamageSource inFire() {
        return this.inFire;
    }

    public DamageSource campfire() {
        return this.campfire;
    }

    public DamageSource lightningBolt() {
        return this.lightningBolt;
    }

    public DamageSource onFire() {
        return this.onFire;
    }

    public DamageSource lava() {
        return this.lava;
    }

    public DamageSource hotFloor() {
        return this.hotFloor;
    }

    public DamageSource inWall() {
        return this.inWall;
    }

    public DamageSource cramming() {
        return this.cramming;
    }

    public DamageSource drown() {
        return this.drown;
    }

    public DamageSource starve() {
        return this.starve;
    }

    public DamageSource cactus() {
        return this.cactus;
    }

    public DamageSource fall() {
        return this.fall;
    }

    public DamageSource enderPearl() {
        return this.enderPearl;
    }

    public DamageSource flyIntoWall() {
        return this.flyIntoWall;
    }

    public DamageSource fellOutOfWorld() {
        return this.fellOutOfWorld;
    }

    public DamageSource generic() {
        return this.generic;
    }

    public DamageSource magic() {
        return this.magic;
    }

    public DamageSource wither() {
        return this.wither;
    }

    public DamageSource dragonBreath() {
        return this.dragonBreath;
    }

    public DamageSource dryOut() {
        return this.dryOut;
    }

    public DamageSource sweetBerryBush() {
        return this.sweetBerryBush;
    }

    public DamageSource freeze() {
        return this.freeze;
    }

    public DamageSource stalagmite() {
        return this.stalagmite;
    }

    public DamageSource fallingBlock(final Entity entity) {
        return source(DamageTypes.FALLING_BLOCK, entity);
    }

    public DamageSource anvil(final Entity entity) {
        return source(DamageTypes.FALLING_ANVIL, entity);
    }

    public DamageSource fallingStalactite(final Entity entity) {
        return source(DamageTypes.FALLING_STALACTITE, entity);
    }

    public DamageSource sting(final LivingEntity mob) {
        return source(DamageTypes.STING, mob);
    }

    public DamageSource mobAttack(final LivingEntity mob) {
        return source(DamageTypes.MOB_ATTACK, mob);
    }

    public DamageSource noAggroMobAttack(final LivingEntity mob) {
        return source(DamageTypes.MOB_ATTACK_NO_AGGRO, mob);
    }

    public DamageSource playerAttack(final Player player) {
        return source(DamageTypes.PLAYER_ATTACK, player);
    }

    public DamageSource arrow(final AbstractArrow arrow, final Entity owner) {
        return source(DamageTypes.ARROW, arrow, owner);
    }

    public DamageSource trident(final Entity trident, final Entity owner) {
        return source(DamageTypes.TRIDENT, trident, owner);
    }

    public DamageSource mobProjectile(final Entity entity, final LivingEntity mob) {
        return source(DamageTypes.MOB_PROJECTILE, entity, mob);
    }

    public DamageSource spit(final Entity entity, final LivingEntity mob) {
        return source(DamageTypes.SPIT, entity, mob);
    }

    public DamageSource windCharge(final Entity entity, final LivingEntity mob) {
        return source(DamageTypes.WIND_CHARGE, entity, mob);
    }

    public DamageSource fireworks(final FireworkRocketEntity rocket, final Entity owner) {
        return source(DamageTypes.FIREWORKS, rocket, owner);
    }

    public DamageSource fireball(final Fireball fireball, final Entity owner) {
        if (owner == null) {
            return source(DamageTypes.UNATTRIBUTED_FIREBALL, fireball);
        }
        return source(DamageTypes.FIREBALL, fireball, owner);
    }

    public DamageSource witherSkull(final WitherSkull witherSkull, final Entity owner) {
        return source(DamageTypes.WITHER_SKULL, witherSkull, owner);
    }

    public DamageSource thrown(final Entity entity, final Entity owner) {
        return source(DamageTypes.THROWN, entity, owner);
    }

    public DamageSource indirectMagic(final Entity entity, final Entity owner) {
        return source(DamageTypes.INDIRECT_MAGIC, entity, owner);
    }

    public DamageSource thorns(final Entity source) {
        return source(DamageTypes.THORNS, source);
    }

    public DamageSource explosion(final Explosion explosion) {
        return explosion != null ? explosion(explosion.getDirectSourceEntity(), explosion.getIndirectSourceEntity()) : explosion(null, null);
    }

    public DamageSource explosion(final Entity entity, final Entity cause) {
        return source((cause == null || entity == null) ? DamageTypes.EXPLOSION : DamageTypes.PLAYER_EXPLOSION, entity, cause);
    }

    public DamageSource sonicBoom(final Entity entity) {
        return source(DamageTypes.SONIC_BOOM, entity);
    }

    public DamageSource badRespawnPointExplosion(final Vec3 boomPos) {
        return new DamageSource(this.damageTypes.getOrThrow(DamageTypes.BAD_RESPAWN_POINT), boomPos);
    }

    public DamageSource outOfBorder() {
        return this.outsideBorder;
    }

    public DamageSource genericKill() {
        return this.genericKill;
    }

    public DamageSource mace(final Entity owner) {
        return source(DamageTypes.MACE_SMASH, owner);
    }
}
