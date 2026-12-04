package net.minecraft.world.item;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/item/MaceItem.class */
public class MaceItem extends Item {
    private static final int DEFAULT_ATTACK_DAMAGE = 5;
    private static final float DEFAULT_ATTACK_SPEED = -3.4f;
    public static final float SMASH_ATTACK_FALL_THRESHOLD = 1.5f;
    private static final float SMASH_ATTACK_HEAVY_THRESHOLD = 5.0f;
    public static final float SMASH_ATTACK_KNOCKBACK_RADIUS = 3.5f;
    private static final float SMASH_ATTACK_KNOCKBACK_POWER = 0.7f;

    public MaceItem(final Item.Properties properties) {
        super(properties);
    }

    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 5.0d, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -3.4000000953674316d, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build();
    }

    public static Tool createToolProperties() {
        return new Tool(List.of(), 1.0f, 2, false);
    }

    @Override // net.minecraft.world.item.Item
    public void hurtEnemy(final ItemStack itemStack, final LivingEntity mob, final LivingEntity attacker) {
        SoundEvent sound;
        if (canSmashAttack(attacker)) {
            ServerLevel level = (ServerLevel) attacker.level();
            attacker.setDeltaMovement(attacker.getDeltaMovement().with(Direction.Axis.Y, 0.009999999776482582d));
            attacker.setIgnoreFallDamageFromCurrentImpulse(true, calculateImpactPosition(attacker));
            if (attacker instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) attacker;
                player.connection.send(new ClientboundSetEntityMotionPacket(player));
            }
            if (mob.onGround()) {
                if (attacker instanceof ServerPlayer) {
                    ((ServerPlayer) attacker).setSpawnExtraParticlesOnFall(true);
                }
                sound = attacker.fallDistance > 5.0d ? SoundEvents.MACE_SMASH_GROUND_HEAVY : SoundEvents.MACE_SMASH_GROUND;
            } else {
                sound = SoundEvents.MACE_SMASH_AIR;
            }
            if (!attacker.isSilent()) {
                level.playSound((Entity) null, attacker.getX(), attacker.getY(), attacker.getZ(), sound, attacker.getSoundSource());
            }
            knockback(level, attacker, mob);
        }
    }

    private Vec3 calculateImpactPosition(final LivingEntity attacker) {
        if (attacker.isIgnoringFallDamageFromCurrentImpulse() && attacker.currentImpulseImpactPos.y <= attacker.position().y) {
            return attacker.currentImpulseImpactPos;
        }
        return attacker.position();
    }

    @Override // net.minecraft.world.item.Item
    public void postHurtEnemy(final ItemStack itemStack, final LivingEntity mob, final LivingEntity attacker) {
        if (canSmashAttack(attacker)) {
            attacker.resetFallDistance();
        }
    }

    @Override // net.minecraft.world.item.Item
    public float getAttackDamageBonus(final Entity victim, final float ignoredDamage, final DamageSource damageSource) {
        double damage;
        Entity directEntity = damageSource.getDirectEntity();
        if (!(directEntity instanceof LivingEntity)) {
            return 0.0f;
        }
        LivingEntity attacker = (LivingEntity) directEntity;
        if (!canSmashAttack(attacker)) {
            return 0.0f;
        }
        double fallDistance = attacker.fallDistance;
        if (fallDistance <= 3.0d) {
            damage = 4.0d * fallDistance;
        } else if (fallDistance <= 8.0d) {
            damage = 12.0d + (2.0d * (fallDistance - 3.0d));
        } else {
            damage = (22.0d + fallDistance) - 8.0d;
        }
        Level level = attacker.level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            return (float) (damage + (EnchantmentHelper.modifyFallBasedDamage(level2, attacker.getWeaponItem(), victim, damageSource, 0.0f) * fallDistance));
        }
        return (float) damage;
    }

    private static void knockback(final Level level, final Entity attacker, final Entity entity) {
        level.levelEvent(LevelEvent.PARTICLES_SMASH_ATTACK, entity.getOnPos(), 750);
        level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(3.5d), knockbackPredicate(attacker, entity)).forEach(nearby -> {
            Vec3 direction = nearby.position().subtract(entity.position());
            double knockbackPower = getKnockbackPower(attacker, nearby, direction);
            Vec3 knockbackVector = direction.normalize().scale(knockbackPower);
            if (knockbackPower > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                nearby.push(knockbackVector.x, 0.699999988079071d, knockbackVector.z);
                if (nearby instanceof ServerPlayer) {
                    ServerPlayer otherPlayer = (ServerPlayer) nearby;
                    otherPlayer.connection.send(new ClientboundSetEntityMotionPacket(otherPlayer));
                }
            }
        });
    }

    private static Predicate<LivingEntity> knockbackPredicate(final Entity attacker, final Entity entity) {
        return nearby -> {
            boolean z;
            boolean notTamedByPlayer;
            boolean z2;
            boolean notArmorStand;
            boolean withinRange;
            boolean z3;
            boolean notSpectator = !nearby.isSpectator();
            boolean notPlayer = (nearby == attacker || nearby == entity) ? false : true;
            boolean notAlliedToPlayer = !attacker.isAlliedTo(nearby);
            if (nearby instanceof TamableAnimal) {
                TamableAnimal animal = (TamableAnimal) nearby;
                if (entity instanceof LivingEntity) {
                    LivingEntity livingAttacker = (LivingEntity) entity;
                    if (animal.isTame() && animal.isOwnedBy(livingAttacker)) {
                        z = true;
                        notTamedByPlayer = z;
                        if (nearby instanceof ArmorStand) {
                            ArmorStand armorStand = (ArmorStand) nearby;
                            if (armorStand.isMarker()) {
                                z2 = false;
                                notArmorStand = z2;
                                withinRange = entity.distanceToSqr(nearby) <= Math.pow(3.5d, 2.0d);
                                if (nearby instanceof Player) {
                                    Player player = (Player) nearby;
                                    if (player.isCreative() && player.getAbilities().flying) {
                                        z3 = true;
                                        boolean notFlyingInCreative = z3;
                                        return !notSpectator && notPlayer && notAlliedToPlayer && notTamedByPlayer && notArmorStand && withinRange && notFlyingInCreative;
                                    }
                                }
                                z3 = false;
                                boolean notFlyingInCreative2 = z3;
                                if (notSpectator) {
                                }
                            }
                        }
                        z2 = true;
                        notArmorStand = z2;
                        withinRange = entity.distanceToSqr(nearby) <= Math.pow(3.5d, 2.0d);
                        if (nearby instanceof Player) {
                        }
                        z3 = false;
                        boolean notFlyingInCreative22 = z3;
                        if (notSpectator) {
                        }
                    }
                }
            }
            z = false;
            notTamedByPlayer = z;
            if (nearby instanceof ArmorStand) {
            }
            z2 = true;
            notArmorStand = z2;
            withinRange = entity.distanceToSqr(nearby) <= Math.pow(3.5d, 2.0d);
            if (nearby instanceof Player) {
            }
            z3 = false;
            boolean notFlyingInCreative222 = z3;
            if (notSpectator) {
            }
        };
    }

    private static double getKnockbackPower(final Entity attacker, final LivingEntity nearby, final Vec3 direction) {
        return (3.5d - direction.length()) * 0.699999988079071d * (attacker.fallDistance > 5.0d ? 2 : 1) * (1.0d - nearby.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
    }

    public static boolean canSmashAttack(final LivingEntity attacker) {
        return attacker.fallDistance > 1.5d && !attacker.isFallFlying();
    }

    @Override // net.minecraft.world.item.Item
    public DamageSource getItemDamageSource(final LivingEntity attacker) {
        if (canSmashAttack(attacker)) {
            return attacker.damageSources().mace(attacker);
        }
        return super.getItemDamageSource(attacker);
    }
}
