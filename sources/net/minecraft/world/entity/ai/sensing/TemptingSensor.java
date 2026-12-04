package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/TemptingSensor.class */
public class TemptingSensor extends Sensor<PathfinderMob> {
    private static final TargetingConditions TEMPT_TARGETING = TargetingConditions.forNonCombat().ignoreLineOfSight();
    private final BiPredicate<PathfinderMob, ItemStack> temptations;

    public TemptingSensor(final Predicate<ItemStack> tt) {
        this(m, i -> {
            return tt.test(i);
        });
    }

    public static TemptingSensor forAnimal() {
        return new TemptingSensor(m, i -> {
            if (m instanceof Animal) {
                Animal animal = (Animal) m;
                return animal.isFood(i);
            }
            return false;
        });
    }

    private TemptingSensor(final BiPredicate<PathfinderMob, ItemStack> temptations) {
        this.temptations = temptations;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public void doTick(final ServerLevel level, final PathfinderMob body) {
        Brain<?> brain = body.getBrain();
        TargetingConditions targeting = TEMPT_TARGETING.copy().range((float) body.getAttributeValue(Attributes.TEMPT_RANGE));
        Stream<ServerPlayer> filter = level.players().stream().filter(EntitySelector.NO_SPECTATORS).filter(player -> {
            return targeting.test(level, body, player);
        }).filter(p -> {
            return playerHoldingTemptation(body, p);
        }).filter(player2 -> {
            return !body.hasPassenger(player2);
        });
        Objects.requireNonNull(body);
        List<Player> players = (List) filter.sorted(Comparator.comparingDouble((v1) -> {
            return r1.distanceToSqr(v1);
        })).collect(Collectors.toList());
        if (!players.isEmpty()) {
            Player player3 = players.get(0);
            brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.TEMPTING_PLAYER, (MemoryModuleType) player3);
            return;
        }
        brain.eraseMemory(MemoryModuleType.TEMPTING_PLAYER);
    }

    private boolean playerHoldingTemptation(final PathfinderMob mob, final Player player) {
        return isTemptation(mob, player.getMainHandItem()) || isTemptation(mob, player.getOffhandItem());
    }

    private boolean isTemptation(final PathfinderMob mob, final ItemStack itemStack) {
        return this.temptations.test(mob, itemStack);
    }

    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.TEMPTING_PLAYER);
    }
}
