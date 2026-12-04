package net.minecraft.world.level;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/EntityGetter.class */
public interface EntityGetter {
    List<Entity> getEntities(Entity except, AABB bb, Predicate<? super Entity> selector);

    <T extends Entity> List<T> getEntities(final EntityTypeTest<Entity, T> type, final AABB bb, final Predicate<? super T> selector);

    List<? extends Player> players();

    default <T extends Entity> List<T> getEntitiesOfClass(final Class<T> baseClass, final AABB bb, final Predicate<? super T> selector) {
        return getEntities(EntityTypeTest.forClass(baseClass), bb, selector);
    }

    default List<Entity> getEntities(final Entity except, final AABB bb) {
        return getEntities(except, bb, EntitySelector.NO_SPECTATORS);
    }

    default boolean isUnobstructed(final Entity source, final VoxelShape shape) {
        if (shape.isEmpty()) {
            return true;
        }
        for (Entity entity : getEntities(source, shape.bounds())) {
            if (!entity.isRemoved() && entity.blocksBuilding && (source == null || !entity.isPassengerOfSameVehicle(source))) {
                if (Shapes.joinIsNotEmpty(shape, Shapes.create(entity.getBoundingBox()), BooleanOp.AND)) {
                    return false;
                }
            }
        }
        return true;
    }

    default <T extends Entity> List<T> getEntitiesOfClass(final Class<T> baseClass, final AABB bb) {
        return getEntitiesOfClass(baseClass, bb, EntitySelector.NO_SPECTATORS);
    }

    default List<VoxelShape> getEntityCollisions(final Entity source, final AABB testArea) {
        Predicate<Entity> and;
        if (testArea.getSize() < 1.0E-7d) {
            return List.of();
        }
        if (source == null) {
            and = EntitySelector.CAN_BE_COLLIDED_WITH;
        } else {
            Predicate<Entity> predicate = EntitySelector.NO_SPECTATORS;
            Objects.requireNonNull(source);
            and = predicate.and(this::canCollideWith);
        }
        Predicate<Entity> canCollide = and;
        List<Entity> collidingEntities = getEntities(source, testArea.inflate(1.0E-7d), canCollide);
        if (collidingEntities.isEmpty()) {
            return List.of();
        }
        ImmutableList.Builder<VoxelShape> shapes = ImmutableList.builderWithExpectedSize(collidingEntities.size());
        for (Entity entity : collidingEntities) {
            shapes.add(Shapes.create(entity.getBoundingBox()));
        }
        return shapes.build();
    }

    default Player getNearestPlayer(final double x, final double y, final double z, final double range, final Predicate<Entity> predicate) {
        double best = -1.0d;
        Player result = null;
        for (Player player : players()) {
            if (predicate == null || predicate.test(player)) {
                double dist = player.distanceToSqr(x, y, z);
                if (range < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || dist < range * range) {
                    if (best == -1.0d || dist < best) {
                        best = dist;
                        result = player;
                    }
                }
            }
        }
        return result;
    }

    default Player getNearestPlayer(final Entity source, final double maxDist) {
        return getNearestPlayer(source.getX(), source.getY(), source.getZ(), maxDist, false);
    }

    default Player getNearestPlayer(final double x, final double y, final double z, final double maxDist, final boolean filterOutCreative) {
        Predicate<Entity> predicate = filterOutCreative ? EntitySelector.NO_CREATIVE_OR_SPECTATOR : EntitySelector.NO_SPECTATORS;
        return getNearestPlayer(x, y, z, maxDist, predicate);
    }

    default boolean hasNearbyAlivePlayer(final double x, final double y, final double z, final double range) {
        for (Player player : players()) {
            if (EntitySelector.NO_SPECTATORS.test(player) && EntitySelector.LIVING_ENTITY_STILL_ALIVE.test(player)) {
                double playerDist = player.distanceToSqr(x, y, z);
                if (range < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || playerDist < range * range) {
                    return true;
                }
            }
        }
        return false;
    }

    default Player getPlayerByUUID(final UUID uuid) {
        for (int i = 0; i < players().size(); i++) {
            Player player = players().get(i);
            if (uuid.equals(player.getUUID())) {
                return player;
            }
        }
        return null;
    }
}
