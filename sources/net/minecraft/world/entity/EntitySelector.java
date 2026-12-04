package net.minecraft.world.entity;

import com.google.common.base.Predicates;
import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Team;

/* loaded from: client (1).jar:net/minecraft/world/entity/EntitySelector.class */
public final class EntitySelector {
    public static final Predicate<Entity> ENTITY_STILL_ALIVE = (v0) -> {
        return v0.isAlive();
    };
    public static final Predicate<Entity> LIVING_ENTITY_STILL_ALIVE = entity -> {
        return entity.isAlive() && (entity instanceof LivingEntity);
    };
    public static final Predicate<Entity> ENTITY_NOT_BEING_RIDDEN = entity -> {
        return (!entity.isAlive() || entity.isVehicle() || entity.isPassenger()) ? false : true;
    };
    public static final Predicate<Entity> CONTAINER_ENTITY_SELECTOR = entity -> {
        return (entity instanceof Container) && entity.isAlive();
    };
    public static final Predicate<Entity> NO_CREATIVE_OR_SPECTATOR = entity -> {
        if (entity instanceof Player) {
            Player player = (Player) entity;
            if (entity.isSpectator() || player.isCreative()) {
                return false;
            }
        }
        return true;
    };
    public static final Predicate<Entity> NO_SPECTATORS = entity -> {
        return !entity.isSpectator();
    };
    public static final Predicate<Entity> CAN_BE_COLLIDED_WITH = NO_SPECTATORS.and(entity -> {
        return entity.canBeCollidedWith(null);
    });
    public static final Predicate<Entity> CAN_BE_PICKED = (v0) -> {
        return v0.isPickable();
    };

    private EntitySelector() {
    }

    public static Predicate<Entity> withinDistance(final double centerX, final double centerY, final double centerZ, final double distance) {
        double distanceSqr = distance * distance;
        return input -> {
            return input.distanceToSqr(centerX, centerY, centerZ) <= distanceSqr;
        };
    }

    public static Predicate<Entity> pushableBy(final Entity entity) {
        Team ownTeam = entity.getTeam();
        Team.CollisionRule ownCollisionRule = ownTeam == null ? Team.CollisionRule.ALWAYS : ownTeam.getCollisionRule();
        if (ownCollisionRule == Team.CollisionRule.NEVER) {
            return Predicates.alwaysFalse();
        }
        return NO_SPECTATORS.and(input -> {
            if (!input.isPushable()) {
                return false;
            }
            if (entity.level().isClientSide()) {
                if (!(input instanceof Player)) {
                    return false;
                }
                Player player = (Player) input;
                if (!player.isLocalPlayer()) {
                    return false;
                }
            }
            Team theirTeam = input.getTeam();
            Team.CollisionRule theirCollisionRule = theirTeam == null ? Team.CollisionRule.ALWAYS : theirTeam.getCollisionRule();
            if (theirCollisionRule == Team.CollisionRule.NEVER) {
                return false;
            }
            boolean sameTeam = ownTeam != null && ownTeam.isAlliedTo(theirTeam);
            if ((ownCollisionRule == Team.CollisionRule.PUSH_OWN_TEAM || theirCollisionRule == Team.CollisionRule.PUSH_OWN_TEAM) && sameTeam) {
                return false;
            }
            if ((ownCollisionRule == Team.CollisionRule.PUSH_OTHER_TEAMS || theirCollisionRule == Team.CollisionRule.PUSH_OTHER_TEAMS) && !sameTeam) {
                return false;
            }
            return true;
        });
    }

    public static Predicate<Entity> notRiding(final Entity entity) {
        return input -> {
            while (input.isPassenger()) {
                input = input.getVehicle();
                if (input == entity) {
                    return false;
                }
            }
            return true;
        };
    }
}
