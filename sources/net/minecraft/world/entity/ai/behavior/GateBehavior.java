package net.minecraft.world.entity.ai.behavior;

import com.mojang.datafixers.util.Pair;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/GateBehavior.class */
public class GateBehavior<E extends LivingEntity> implements BehaviorControl<E> {
    private final Map<MemoryModuleType<?>, MemoryStatus> entryCondition;
    private final Set<MemoryModuleType<?>> exitErasedMemories;
    private final OrderPolicy orderPolicy;
    private final RunningPolicy runningPolicy;
    private final ShufflingList<BehaviorControl<? super E>> behaviors = new ShufflingList<>();
    private Behavior.Status status = Behavior.Status.STOPPED;

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/GateBehavior$RunningPolicy.class */
    public enum RunningPolicy {
        RUN_ONE { // from class: net.minecraft.world.entity.ai.behavior.GateBehavior.RunningPolicy.1
            @Override // net.minecraft.world.entity.ai.behavior.GateBehavior.RunningPolicy
            public <E extends LivingEntity> void apply(final Stream<BehaviorControl<? super E>> behaviors, final ServerLevel level, final E body, final long timestamp) {
                behaviors.filter(goal -> {
                    return goal.getStatus() == Behavior.Status.STOPPED;
                }).filter(goal2 -> {
                    return goal2.tryStart(level, body, timestamp);
                }).findFirst();
            }
        },
        TRY_ALL { // from class: net.minecraft.world.entity.ai.behavior.GateBehavior.RunningPolicy.2
            @Override // net.minecraft.world.entity.ai.behavior.GateBehavior.RunningPolicy
            public <E extends LivingEntity> void apply(final Stream<BehaviorControl<? super E>> behaviors, final ServerLevel level, final E body, final long timestamp) {
                behaviors.filter(goal -> {
                    return goal.getStatus() == Behavior.Status.STOPPED;
                }).forEach(goal2 -> {
                    goal2.tryStart(level, body, timestamp);
                });
            }
        };

        public abstract <E extends LivingEntity> void apply(final Stream<BehaviorControl<? super E>> behaviors, final ServerLevel level, final E body, final long timestamp);
    }

    public GateBehavior(final Map<MemoryModuleType<?>, MemoryStatus> entryCondition, final Set<MemoryModuleType<?>> exitErasedMemories, final OrderPolicy orderPolicy, final RunningPolicy runningPolicy, final List<Pair<? extends BehaviorControl<? super E>, Integer>> behaviors) {
        this.entryCondition = entryCondition;
        this.exitErasedMemories = exitErasedMemories;
        this.orderPolicy = orderPolicy;
        this.runningPolicy = runningPolicy;
        behaviors.forEach(entry -> {
            this.behaviors.add((BehaviorControl) entry.getFirst(), ((Integer) entry.getSecond()).intValue());
        });
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public Behavior.Status getStatus() {
        return this.status;
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public Set<MemoryModuleType<?>> getRequiredMemories() {
        Set<MemoryModuleType<?>> memories = new HashSet<>(this.entryCondition.keySet());
        Iterator<BehaviorControl<? super E>> it = this.behaviors.iterator();
        while (it.hasNext()) {
            BehaviorControl<? super E> behavior = it.next();
            memories.addAll(behavior.getRequiredMemories());
        }
        return memories;
    }

    private boolean hasRequiredMemories(final E body) {
        for (Map.Entry<MemoryModuleType<?>, MemoryStatus> entry : this.entryCondition.entrySet()) {
            MemoryModuleType<?> memoryType = entry.getKey();
            MemoryStatus requiredStatus = entry.getValue();
            if (!body.getBrain().checkMemory(memoryType, requiredStatus)) {
                return false;
            }
        }
        return true;
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public final boolean tryStart(final ServerLevel level, final E body, final long timestamp) {
        if (hasRequiredMemories(body)) {
            this.status = Behavior.Status.RUNNING;
            this.orderPolicy.apply(this.behaviors);
            this.runningPolicy.apply(this.behaviors.stream(), level, body, timestamp);
            return true;
        }
        return false;
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public final void tickOrStop(final ServerLevel level, final E body, final long timestamp) {
        this.behaviors.stream().filter(goal -> {
            return goal.getStatus() == Behavior.Status.RUNNING;
        }).forEach(goal2 -> {
            goal2.tickOrStop(level, body, timestamp);
        });
        if (this.behaviors.stream().noneMatch(g -> {
            return g.getStatus() == Behavior.Status.RUNNING;
        })) {
            doStop(level, body, timestamp);
        }
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public final void doStop(final ServerLevel level, final E body, final long timestamp) {
        this.status = Behavior.Status.STOPPED;
        this.behaviors.stream().filter(goal -> {
            return goal.getStatus() == Behavior.Status.RUNNING;
        }).forEach(goal2 -> {
            goal2.doStop(level, body, timestamp);
        });
        Set<MemoryModuleType<?>> set = this.exitErasedMemories;
        Brain<? extends LivingEntity> brain = body.getBrain();
        Objects.requireNonNull(brain);
        set.forEach(this::eraseMemory);
    }

    @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
    public String debugString() {
        Set<String> runningBehaviours = (Set) this.behaviors.stream().filter(goal -> {
            return goal.getStatus() == Behavior.Status.RUNNING;
        }).map(b -> {
            return b.getClass().getSimpleName();
        }).collect(Collectors.toSet());
        return getClass().getSimpleName() + ": " + String.valueOf(runningBehaviours);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/GateBehavior$OrderPolicy.class */
    public enum OrderPolicy {
        ORDERED(t -> {
        }),
        SHUFFLED((v0) -> {
            v0.shuffle();
        });
        
        private final Consumer<ShufflingList<?>> consumer;

        OrderPolicy(final Consumer consumer) {
            this.consumer = consumer;
        }

        public void apply(final ShufflingList<?> list) {
            this.consumer.accept(list);
        }
    }
}
