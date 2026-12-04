package net.minecraft.server.level;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EntityGetter;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/server/level/ServerEntityGetter.class */
public interface ServerEntityGetter extends EntityGetter {
    ServerLevel getLevel();

    default Player getNearestPlayer(final TargetingConditions targetConditions, final LivingEntity source) {
        return (Player) getNearestEntity(players(), targetConditions, source, source.getX(), source.getY(), source.getZ());
    }

    default Player getNearestPlayer(final TargetingConditions targetConditions, final LivingEntity source, final double x, final double y, final double z) {
        return (Player) getNearestEntity(players(), targetConditions, source, x, y, z);
    }

    default Player getNearestPlayer(final TargetingConditions targetConditions, final double x, final double y, final double z) {
        return (Player) getNearestEntity(players(), targetConditions, null, x, y, z);
    }

    default <T extends LivingEntity> T getNearestEntity(final Class<? extends T> type, final TargetingConditions targetConditions, final LivingEntity source, final double x, final double y, final double z, final AABB bb) {
        return (T) getNearestEntity(getEntitiesOfClass(type, bb, entity -> {
            return true;
        }), targetConditions, source, x, y, z);
    }

    default LivingEntity getNearestEntity(final TagKey<EntityType<?>> tag, final TargetingConditions targetConditions, final LivingEntity source, final double x, final double y, final double z, final AABB bb) {
        double bestDistance = Double.MAX_VALUE;
        LivingEntity nearestEntity = null;
        for (LivingEntity entity : getEntitiesOfClass(LivingEntity.class, bb, e -> {
            return e.is(tag);
        })) {
            if (targetConditions.test(getLevel(), source, entity)) {
                double distance = entity.distanceToSqr(x, y, z);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    nearestEntity = entity;
                }
            }
        }
        return nearestEntity;
    }

    default <T extends Entity> T getNearestEntity(final List<? extends T> entities, final double x, final double y, final double z) {
        double best = -1.0d;
        T result = null;
        for (T entity : entities) {
            double dist = entity.distanceToSqr(x, y, z);
            if (best == -1.0d || dist < best) {
                best = dist;
                result = entity;
            }
        }
        return result;
    }

    default <T extends LivingEntity> T getNearestEntity(final List<? extends T> entities, final TargetingConditions targetConditions, final LivingEntity source, final double x, final double y, final double z) {
        double best = -1.0d;
        T result = null;
        for (T entity : entities) {
            if (targetConditions.test(getLevel(), source, entity)) {
                double dist = entity.distanceToSqr(x, y, z);
                if (best == -1.0d || dist < best) {
                    best = dist;
                    result = entity;
                }
            }
        }
        return result;
    }

    default List<Player> getNearbyPlayers(final TargetingConditions targetConditions, final LivingEntity source, final AABB bb) {
        List<Player> foundPlayers = new ArrayList<>();
        for (Player player : players()) {
            if (bb.contains(player.getX(), player.getY(), player.getZ()) && targetConditions.test(getLevel(), source, player)) {
                foundPlayers.add(player);
            }
        }
        return foundPlayers;
    }

    default <T extends LivingEntity> List<T> getNearbyEntities(final Class<T> type, final TargetingConditions targetConditions, final LivingEntity source, final AABB bb) {
        List<T> nearby = getEntitiesOfClass(type, bb, entity -> {
            return true;
        });
        List<T> entities = new ArrayList<>();
        for (T entity2 : nearby) {
            if (targetConditions.test(getLevel(), source, entity2)) {
                entities.add(entity2);
            }
        }
        return entities;
    }
}
