package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/PlayerSensor.class */
public class PlayerSensor extends Sensor<LivingEntity> {
    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_PLAYERS, MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS);
    }

    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    protected void doTick(final ServerLevel level, final LivingEntity body) {
        Stream<ServerPlayer> filter = level.players().stream().filter(EntitySelector.NO_SPECTATORS).filter(player -> {
            return body.closerThan(player, getFollowDistance(body));
        });
        Objects.requireNonNull(body);
        List<Player> players = (List) filter.sorted(Comparator.comparingDouble((v1) -> {
            return r1.distanceToSqr(v1);
        })).collect(Collectors.toList());
        Brain<?> brain = body.getBrain();
        brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.NEAREST_PLAYERS, (MemoryModuleType) players);
        List<Player> visiblePlayers = (List) players.stream().filter(livingEntity -> {
            return isEntityTargetable(level, body, livingEntity);
        }).collect(Collectors.toList());
        brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.NEAREST_VISIBLE_PLAYER, (MemoryModuleType) (visiblePlayers.isEmpty() ? null : visiblePlayers.get(0)));
        List<Player> visibleAttackablePlayers = visiblePlayers.stream().filter(livingEntity2 -> {
            return isEntityAttackable(level, body, livingEntity2);
        }).toList();
        brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS, (MemoryModuleType) visibleAttackablePlayers);
        brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, (MemoryModuleType) (visibleAttackablePlayers.isEmpty() ? null : visibleAttackablePlayers.get(0)));
    }

    protected double getFollowDistance(final LivingEntity body) {
        return body.getAttributeValue(Attributes.FOLLOW_RANGE);
    }
}
