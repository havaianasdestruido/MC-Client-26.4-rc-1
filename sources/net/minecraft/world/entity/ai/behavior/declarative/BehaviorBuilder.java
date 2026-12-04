package net.minecraft.world.entity.ai.behavior.declarative;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.Const;
import com.mojang.datafixers.kinds.IdF;
import com.mojang.datafixers.kinds.K1;
import com.mojang.datafixers.kinds.OptionalBox;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Unit;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryCondition;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/declarative/BehaviorBuilder.class */
public class BehaviorBuilder<E extends LivingEntity, M> implements App<Mu<E>, M> {
    private final TriggerWithResult<E, M> trigger;

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/declarative/BehaviorBuilder$Mu.class */
    public static final class Mu<E extends LivingEntity> implements K1 {
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/declarative/BehaviorBuilder$TriggerWithResult.class */
    public interface TriggerWithResult<E extends LivingEntity, R> {
        R tryTrigger(final ServerLevel level, final E body, final long timestamp);

        Set<MemoryModuleType<?>> memories();

        String debugString();
    }

    public static <E extends LivingEntity, M> BehaviorBuilder<E, M> unbox(final App<Mu<E>, M> box) {
        return (BehaviorBuilder) box;
    }

    public static <E extends LivingEntity> Instance<E> instance() {
        return new Instance<>();
    }

    public static <E extends LivingEntity> OneShot<E> create(final Function<Instance<E>, ? extends App<Mu<E>, Trigger<E>>> builder) {
        final TriggerWithResult<E, Trigger<E>> resolvedBuilder = get(builder.apply(instance()));
        return (OneShot<E>) new OneShot<E>() { // from class: net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.1
            @Override // net.minecraft.world.entity.ai.behavior.declarative.Trigger
            public boolean trigger(final ServerLevel level, final E body, final long timestamp) {
                Trigger<E> trigger = (Trigger) TriggerWithResult.this.tryTrigger(level, body, timestamp);
                if (trigger == null) {
                    return false;
                }
                return trigger.trigger(level, body, timestamp);
            }

            @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
            public Set<MemoryModuleType<?>> getRequiredMemories() {
                return TriggerWithResult.this.memories();
            }

            @Override // net.minecraft.world.entity.ai.behavior.OneShot, net.minecraft.world.entity.ai.behavior.BehaviorControl
            public String debugString() {
                return "OneShot[" + TriggerWithResult.this.debugString() + "]";
            }

            public String toString() {
                return debugString();
            }
        };
    }

    public static <E extends LivingEntity> OneShot<E> sequence(final Trigger<? super E> first, final OneShot<? super E> second) {
        final OneShot<E> wrapped = create(i -> {
            return i.group(i.ifTriggered(first)).apply(i, unit -> {
                Objects.requireNonNull(second);
                return this::trigger;
            });
        });
        return (OneShot<E>) new OneShot<E>() { // from class: net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.2
            @Override // net.minecraft.world.entity.ai.behavior.declarative.Trigger
            public boolean trigger(final ServerLevel level, final E body, final long timestamp) {
                return OneShot.this.trigger(level, body, timestamp);
            }

            @Override // net.minecraft.world.entity.ai.behavior.BehaviorControl
            public Set<MemoryModuleType<?>> getRequiredMemories() {
                Set<MemoryModuleType<?>> memories = new HashSet<>();
                memories.addAll(OneShot.this.getRequiredMemories());
                memories.addAll(second.getRequiredMemories());
                return memories;
            }

            @Override // net.minecraft.world.entity.ai.behavior.OneShot, net.minecraft.world.entity.ai.behavior.BehaviorControl
            public String debugString() {
                return "OneShot[stuff]";
            }

            public String toString() {
                return debugString();
            }
        };
    }

    public static <E extends LivingEntity> OneShot<E> triggerIf(final Predicate<E> predicate, final OneShot<? super E> behavior) {
        return sequence(triggerIf(predicate), behavior);
    }

    public static <E extends LivingEntity> OneShot<E> triggerIf(final Predicate<E> predicate) {
        return create(i -> {
            return i.point((Instance) level, body, timestamp -> {
                return predicate.test(body);
            });
        });
    }

    public static <E extends LivingEntity> OneShot<E> triggerIf(final BiPredicate<ServerLevel, E> predicate) {
        return create(i -> {
            return i.point((Instance) level, body, timestamp -> {
                return predicate.test(level, body);
            });
        });
    }

    private static <E extends LivingEntity, M> TriggerWithResult<E, M> get(final App<Mu<E>, M> box) {
        return unbox(box).trigger;
    }

    private BehaviorBuilder(final TriggerWithResult<E, M> trigger) {
        this.trigger = trigger;
    }

    private static <E extends LivingEntity, M> BehaviorBuilder<E, M> create(final TriggerWithResult<E, M> instanceFactory) {
        return new BehaviorBuilder<>(instanceFactory);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/declarative/BehaviorBuilder$PureMemory.class */
    public static final class PureMemory<E extends LivingEntity, F extends K1, Value> extends BehaviorBuilder<E, MemoryAccessor<F, Value>> {
        private PureMemory(final MemoryCondition<F, Value> condition) {
            super(new TriggerWithResult<E, MemoryAccessor<F, Value>>() { // from class: net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.PureMemory.1
                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public /* bridge */ /* synthetic */ Object tryTrigger(final ServerLevel level, final LivingEntity body, final long timestamp) {
                    return tryTrigger(level, (ServerLevel) body, timestamp);
                }

                /* JADX WARN: Multi-variable type inference failed */
                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public MemoryAccessor<F, Value> tryTrigger(final ServerLevel level, final E body, final long timestamp) {
                    Brain<?> brain = body.getBrain();
                    Object memoryInternal = brain.getMemoryInternal(MemoryCondition.this.memory());
                    if (memoryInternal == null) {
                        return null;
                    }
                    return MemoryCondition.this.createAccessor(brain, memoryInternal);
                }

                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public Set<MemoryModuleType<?>> memories() {
                    return Set.of(MemoryCondition.this.memory());
                }

                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public String debugString() {
                    return "M[" + String.valueOf(MemoryCondition.this) + "]";
                }

                public String toString() {
                    return debugString();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/declarative/BehaviorBuilder$Constant.class */
    public static final class Constant<E extends LivingEntity, A> extends BehaviorBuilder<E, A> {
        private Constant(final A a) {
            this(a, () -> {
                return "C[" + String.valueOf(a) + "]";
            });
        }

        private Constant(final A a, final Supplier<String> debugString) {
            super(new TriggerWithResult<E, A>() { // from class: net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.Constant.1
                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public A tryTrigger(final ServerLevel level, final E body, final long timestamp) {
                    return (A) a;
                }

                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public Set<MemoryModuleType<?>> memories() {
                    return Set.of();
                }

                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public String debugString() {
                    return (String) debugString.get();
                }

                public String toString() {
                    return debugString();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/declarative/BehaviorBuilder$TriggerWrapper.class */
    public static final class TriggerWrapper<E extends LivingEntity> extends BehaviorBuilder<E, Unit> {
        private TriggerWrapper(final Trigger<? super E> dependentTrigger) {
            super(new TriggerWithResult<E, Unit>() { // from class: net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWrapper.1
                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public /* bridge */ /* synthetic */ Unit tryTrigger(final ServerLevel level, final LivingEntity body, final long timestamp) {
                    return tryTrigger(level, (ServerLevel) body, timestamp);
                }

                /* JADX WARN: Can't rename method to resolve collision */
                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public Unit tryTrigger(final ServerLevel level, final E body, final long timestamp) {
                    if (Trigger.this.trigger(level, body, timestamp)) {
                        return Unit.INSTANCE;
                    }
                    return null;
                }

                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public Set<MemoryModuleType<?>> memories() {
                    return Set.of();
                }

                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public String debugString() {
                    return "T[" + String.valueOf(Trigger.this) + "]";
                }
            });
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/declarative/BehaviorBuilder$Instance.class */
    public static final class Instance<E extends LivingEntity> implements Applicative<Mu<E>, Mu<E>> {

        /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/declarative/BehaviorBuilder$Instance$Mu.class */
        private static final class Mu<E extends LivingEntity> implements Applicative.Mu {
            private Mu() {
            }
        }

        /* renamed from: point  reason: collision with other method in class */
        public /* bridge */ /* synthetic */ App m3091point(final Object a) {
            return point((Instance<E>) a);
        }

        public <Value> Optional<Value> tryGet(final MemoryAccessor<OptionalBox.Mu, Value> box) {
            return OptionalBox.unbox(box.value());
        }

        public <Value> Value get(final MemoryAccessor<IdF.Mu, Value> box) {
            return (Value) IdF.get(box.value());
        }

        public <Value> BehaviorBuilder<E, MemoryAccessor<OptionalBox.Mu, Value>> registered(final MemoryModuleType<Value> memory) {
            return new PureMemory(new MemoryCondition.Registered(memory));
        }

        public <Value> BehaviorBuilder<E, MemoryAccessor<IdF.Mu, Value>> present(final MemoryModuleType<Value> memory) {
            return new PureMemory(new MemoryCondition.Present(memory));
        }

        public <Value> BehaviorBuilder<E, MemoryAccessor<Const.Mu<Unit>, Value>> absent(final MemoryModuleType<Value> memory) {
            return new PureMemory(new MemoryCondition.Absent(memory));
        }

        public BehaviorBuilder<E, Unit> ifTriggered(final Trigger<? super E> dependentTrigger) {
            return new TriggerWrapper(dependentTrigger);
        }

        public <A> BehaviorBuilder<E, A> point(final A a) {
            return new Constant(a);
        }

        public <A> BehaviorBuilder<E, A> point(final Supplier<String> debugString, final A a) {
            return new Constant(a, debugString);
        }

        public <A, R> Function<App<Mu<E>, A>, App<Mu<E>, R>> lift1(final App<Mu<E>, Function<A, R>> function) {
            return a -> {
                final TriggerWithResult triggerWithResult = BehaviorBuilder.get(a);
                final TriggerWithResult triggerWithResult2 = BehaviorBuilder.get(function);
                return BehaviorBuilder.create(new TriggerWithResult<E, R>(this) { // from class: net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.Instance.1
                    {
                        Objects.requireNonNull(this);
                    }

                    /* JADX WARN: Unknown type variable: A in type: A */
                    /* JADX WARN: Unknown type variable: A in type: java.util.function.Function<A, R> */
                    @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                    public R tryTrigger(final ServerLevel level, final E body, final long timestamp) {
                        Function function2;
                        Object tryTrigger = triggerWithResult.tryTrigger(level, body, timestamp);
                        if (tryTrigger == null || (function2 = (Function) triggerWithResult2.tryTrigger(level, body, timestamp)) == null) {
                            return null;
                        }
                        return (R) function2.apply(tryTrigger);
                    }

                    @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                    public Set<MemoryModuleType<?>> memories() {
                        Set<MemoryModuleType<?>> memories = new HashSet<>();
                        memories.addAll(triggerWithResult.memories());
                        memories.addAll(triggerWithResult2.memories());
                        return memories;
                    }

                    @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                    public String debugString() {
                        return triggerWithResult2.debugString() + " * " + triggerWithResult.debugString();
                    }

                    public String toString() {
                        return debugString();
                    }
                });
            };
        }

        /* renamed from: map */
        public <T, R> BehaviorBuilder<E, R> m3092map(final Function<? super T, ? extends R> func, final App<Mu<E>, T> ts) {
            final TriggerWithResult<E, T> tTrigger = BehaviorBuilder.get(ts);
            return BehaviorBuilder.create(new TriggerWithResult<E, R>(this) { // from class: net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.Instance.2
                {
                    Objects.requireNonNull(this);
                }

                /* JADX WARN: Unknown type variable: T in type: T */
                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public R tryTrigger(final ServerLevel level, final E body, final long timestamp) {
                    Object tryTrigger = tTrigger.tryTrigger(level, body, timestamp);
                    if (tryTrigger == null) {
                        return null;
                    }
                    return (R) func.apply(tryTrigger);
                }

                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public Set<MemoryModuleType<?>> memories() {
                    return tTrigger.memories();
                }

                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public String debugString() {
                    return tTrigger.debugString() + ".map[" + String.valueOf(func) + "]";
                }

                public String toString() {
                    return debugString();
                }
            });
        }

        /* renamed from: ap2 */
        public <A, B, R> BehaviorBuilder<E, R> m3090ap2(final App<Mu<E>, BiFunction<A, B, R>> func, final App<Mu<E>, A> a, final App<Mu<E>, B> b) {
            final TriggerWithResult<E, A> aTrigger = BehaviorBuilder.get(a);
            final TriggerWithResult<E, B> bTrigger = BehaviorBuilder.get(b);
            final TriggerWithResult<E, BiFunction<A, B, R>> fTrigger = BehaviorBuilder.get(func);
            return BehaviorBuilder.create(new TriggerWithResult<E, R>(this) { // from class: net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.Instance.3
                {
                    Objects.requireNonNull(this);
                }

                /* JADX WARN: Unknown type variable: A in type: A */
                /* JADX WARN: Unknown type variable: A in type: java.util.function.BiFunction<A, B, R> */
                /* JADX WARN: Unknown type variable: B in type: B */
                /* JADX WARN: Unknown type variable: B in type: java.util.function.BiFunction<A, B, R> */
                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public R tryTrigger(final ServerLevel level, final E body, final long timestamp) {
                    Object tryTrigger;
                    BiFunction biFunction;
                    Object tryTrigger2 = aTrigger.tryTrigger(level, body, timestamp);
                    if (tryTrigger2 == null || (tryTrigger = bTrigger.tryTrigger(level, body, timestamp)) == null || (biFunction = (BiFunction) fTrigger.tryTrigger(level, body, timestamp)) == null) {
                        return null;
                    }
                    return (R) biFunction.apply(tryTrigger2, tryTrigger);
                }

                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public Set<MemoryModuleType<?>> memories() {
                    Set<MemoryModuleType<?>> memories = new HashSet<>();
                    memories.addAll(aTrigger.memories());
                    memories.addAll(bTrigger.memories());
                    memories.addAll(fTrigger.memories());
                    return memories;
                }

                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public String debugString() {
                    return fTrigger.debugString() + " * " + aTrigger.debugString() + " * " + bTrigger.debugString();
                }

                public String toString() {
                    return debugString();
                }
            });
        }

        /* renamed from: ap3 */
        public <T1, T2, T3, R> BehaviorBuilder<E, R> m3089ap3(final App<Mu<E>, Function3<T1, T2, T3, R>> func, final App<Mu<E>, T1> t1, final App<Mu<E>, T2> t2, final App<Mu<E>, T3> t3) {
            final TriggerWithResult<E, T1> t1Trigger = BehaviorBuilder.get(t1);
            final TriggerWithResult<E, T2> t2Trigger = BehaviorBuilder.get(t2);
            final TriggerWithResult<E, T3> t3Trigger = BehaviorBuilder.get(t3);
            final TriggerWithResult<E, Function3<T1, T2, T3, R>> fTrigger = BehaviorBuilder.get(func);
            return BehaviorBuilder.create(new TriggerWithResult<E, R>(this) { // from class: net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.Instance.4
                {
                    Objects.requireNonNull(this);
                }

                /* JADX WARN: Unknown type variable: T1 in type: T1 */
                /* JADX WARN: Unknown type variable: T1 in type: com.mojang.datafixers.util.Function3<T1, T2, T3, R> */
                /* JADX WARN: Unknown type variable: T2 in type: T2 */
                /* JADX WARN: Unknown type variable: T2 in type: com.mojang.datafixers.util.Function3<T1, T2, T3, R> */
                /* JADX WARN: Unknown type variable: T3 in type: T3 */
                /* JADX WARN: Unknown type variable: T3 in type: com.mojang.datafixers.util.Function3<T1, T2, T3, R> */
                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public R tryTrigger(final ServerLevel level, final E body, final long timestamp) {
                    Object tryTrigger;
                    Object tryTrigger2;
                    Function3 function3;
                    Object tryTrigger3 = t1Trigger.tryTrigger(level, body, timestamp);
                    if (tryTrigger3 == null || (tryTrigger = t2Trigger.tryTrigger(level, body, timestamp)) == null || (tryTrigger2 = t3Trigger.tryTrigger(level, body, timestamp)) == null || (function3 = (Function3) fTrigger.tryTrigger(level, body, timestamp)) == null) {
                        return null;
                    }
                    return (R) function3.apply(tryTrigger3, tryTrigger, tryTrigger2);
                }

                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public Set<MemoryModuleType<?>> memories() {
                    Set<MemoryModuleType<?>> memories = new HashSet<>();
                    memories.addAll(t1Trigger.memories());
                    memories.addAll(t2Trigger.memories());
                    memories.addAll(t3Trigger.memories());
                    memories.addAll(fTrigger.memories());
                    return memories;
                }

                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public String debugString() {
                    return fTrigger.debugString() + " * " + t1Trigger.debugString() + " * " + t2Trigger.debugString() + " * " + t3Trigger.debugString();
                }

                public String toString() {
                    return debugString();
                }
            });
        }

        /* renamed from: ap4 */
        public <T1, T2, T3, T4, R> BehaviorBuilder<E, R> m3088ap4(final App<Mu<E>, Function4<T1, T2, T3, T4, R>> func, final App<Mu<E>, T1> t1, final App<Mu<E>, T2> t2, final App<Mu<E>, T3> t3, final App<Mu<E>, T4> t4) {
            final TriggerWithResult<E, T1> t1Trigger = BehaviorBuilder.get(t1);
            final TriggerWithResult<E, T2> t2Trigger = BehaviorBuilder.get(t2);
            final TriggerWithResult<E, T3> t3Trigger = BehaviorBuilder.get(t3);
            final TriggerWithResult<E, T4> t4Trigger = BehaviorBuilder.get(t4);
            final TriggerWithResult<E, Function4<T1, T2, T3, T4, R>> fTrigger = BehaviorBuilder.get(func);
            return BehaviorBuilder.create(new TriggerWithResult<E, R>(this) { // from class: net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.Instance.5
                {
                    Objects.requireNonNull(this);
                }

                /* JADX WARN: Unknown type variable: T1 in type: T1 */
                /* JADX WARN: Unknown type variable: T1 in type: com.mojang.datafixers.util.Function4<T1, T2, T3, T4, R> */
                /* JADX WARN: Unknown type variable: T2 in type: T2 */
                /* JADX WARN: Unknown type variable: T2 in type: com.mojang.datafixers.util.Function4<T1, T2, T3, T4, R> */
                /* JADX WARN: Unknown type variable: T3 in type: T3 */
                /* JADX WARN: Unknown type variable: T3 in type: com.mojang.datafixers.util.Function4<T1, T2, T3, T4, R> */
                /* JADX WARN: Unknown type variable: T4 in type: T4 */
                /* JADX WARN: Unknown type variable: T4 in type: com.mojang.datafixers.util.Function4<T1, T2, T3, T4, R> */
                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public R tryTrigger(final ServerLevel level, final E body, final long timestamp) {
                    Object tryTrigger;
                    Object tryTrigger2;
                    Object tryTrigger3;
                    Function4 function4;
                    Object tryTrigger4 = t1Trigger.tryTrigger(level, body, timestamp);
                    if (tryTrigger4 == null || (tryTrigger = t2Trigger.tryTrigger(level, body, timestamp)) == null || (tryTrigger2 = t3Trigger.tryTrigger(level, body, timestamp)) == null || (tryTrigger3 = t4Trigger.tryTrigger(level, body, timestamp)) == null || (function4 = (Function4) fTrigger.tryTrigger(level, body, timestamp)) == null) {
                        return null;
                    }
                    return (R) function4.apply(tryTrigger4, tryTrigger, tryTrigger2, tryTrigger3);
                }

                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public Set<MemoryModuleType<?>> memories() {
                    Set<MemoryModuleType<?>> memories = new HashSet<>();
                    memories.addAll(t1Trigger.memories());
                    memories.addAll(t2Trigger.memories());
                    memories.addAll(t3Trigger.memories());
                    memories.addAll(t4Trigger.memories());
                    memories.addAll(fTrigger.memories());
                    return memories;
                }

                @Override // net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult
                public String debugString() {
                    return fTrigger.debugString() + " * " + t1Trigger.debugString() + " * " + t2Trigger.debugString() + " * " + t3Trigger.debugString() + " * " + t4Trigger.debugString();
                }

                public String toString() {
                    return debugString();
                }
            });
        }
    }
}
