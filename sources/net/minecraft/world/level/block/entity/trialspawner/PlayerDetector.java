package net.minecraft.world.level.block.entity.trialspawner;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/trialspawner/PlayerDetector.class */
public interface PlayerDetector {
    public static final PlayerDetector NO_CREATIVE_PLAYERS = level, selector, pos, requiredPlayerRange, requireLineOfSight -> {
        return selector.getPlayers(level, p -> {
            return (!p.blockPosition().closerThan(pos, requiredPlayerRange) || p.isCreative() || p.isSpectator()) ? false : true;
        }).stream().filter(player -> {
            return !requireLineOfSight || inLineOfSight(level, Vec3.atCenterOf(pos), player.getEyePosition());
        }).map((v0) -> {
            return v0.getUUID();
        }).toList();
    };
    public static final PlayerDetector INCLUDING_CREATIVE_PLAYERS = level, selector, pos, requiredPlayerRange, requireLineOfSight -> {
        return selector.getPlayers(level, p -> {
            return p.blockPosition().closerThan(pos, requiredPlayerRange) && !p.isSpectator();
        }).stream().filter(player -> {
            return !requireLineOfSight || inLineOfSight(level, Vec3.atCenterOf(pos), player.getEyePosition());
        }).map((v0) -> {
            return v0.getUUID();
        }).toList();
    };
    public static final PlayerDetector SHEEP = level, selector, pos, requiredPlayerRange, requireLineOfSight -> {
        AABB area = new AABB(pos).inflate(requiredPlayerRange);
        return selector.getEntities(level, EntityTypes.SHEEP, area, (v0) -> {
            return v0.isAlive();
        }).stream().filter(entity -> {
            return !requireLineOfSight || inLineOfSight(level, Vec3.atCenterOf(pos), entity.getEyePosition());
        }).map((v0) -> {
            return v0.getUUID();
        }).toList();
    };

    List<UUID> detect(final ServerLevel level, final EntitySelector selector, final BlockPos spawnerPos, final double requiredPlayerRange, final boolean requireLineOfSight);

    private static boolean inLineOfSight(final Level level, final Vec3 origin, final Vec3 dest) {
        BlockHitResult hitResult = level.clip(new ClipContext(dest, origin, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hitResult.getBlockPos().equals(BlockPos.containing(origin)) || hitResult.getType() == HitResult.Type.MISS;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/trialspawner/PlayerDetector$EntitySelector.class */
    public interface EntitySelector {
        public static final EntitySelector SELECT_FROM_LEVEL = new EntitySelector() { // from class: net.minecraft.world.level.block.entity.trialspawner.PlayerDetector.EntitySelector.1
            @Override // net.minecraft.world.level.block.entity.trialspawner.PlayerDetector.EntitySelector
            public List<ServerPlayer> getPlayers(final ServerLevel level, final Predicate<? super Player> selector) {
                return level.getPlayers(selector);
            }

            @Override // net.minecraft.world.level.block.entity.trialspawner.PlayerDetector.EntitySelector
            public <T extends Entity> List<T> getEntities(final ServerLevel level, final EntityTypeTest<Entity, T> type, final AABB aabb, final Predicate<? super T> selector) {
                return level.getEntities(type, aabb, selector);
            }
        };

        List<? extends Player> getPlayers(final ServerLevel level, final Predicate<? super Player> selector);

        <T extends Entity> List<T> getEntities(final ServerLevel level, final EntityTypeTest<Entity, T> type, final AABB bb, final Predicate<? super T> selector);

        static EntitySelector onlySelectPlayer(final Player player) {
            return onlySelectPlayers(List.of(player));
        }

        static EntitySelector onlySelectPlayers(final List<Player> players) {
            return new EntitySelector() { // from class: net.minecraft.world.level.block.entity.trialspawner.PlayerDetector.EntitySelector.2
                @Override // net.minecraft.world.level.block.entity.trialspawner.PlayerDetector.EntitySelector
                public List<Player> getPlayers(final ServerLevel level, final Predicate<? super Player> selector) {
                    return players.stream().filter(selector).toList();
                }

                @Override // net.minecraft.world.level.block.entity.trialspawner.PlayerDetector.EntitySelector
                public <T extends Entity> List<T> getEntities(final ServerLevel level, final EntityTypeTest<Entity, T> type, final AABB bb, final Predicate<? super T> selector) {
                    Stream stream = players.stream();
                    Objects.requireNonNull(type);
                    return stream.map((v1) -> {
                        return r1.tryCast(v1);
                    }).filter((v0) -> {
                        return Objects.nonNull(v0);
                    }).filter(selector).toList();
                }
            };
        }
    }
}
