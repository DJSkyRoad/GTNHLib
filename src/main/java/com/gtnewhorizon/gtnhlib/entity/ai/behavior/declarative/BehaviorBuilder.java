package com.gtnewhorizon.gtnhlib.entity.ai.behavior.declarative;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.*;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.WorldServer;

import org.jetbrains.annotations.Nullable;

import com.gtnewhorizon.gtnhlib.entity.ai.Brain;
import com.gtnewhorizon.gtnhlib.entity.ai.BrainHolder;
import com.gtnewhorizon.gtnhlib.entity.ai.behavior.OneShot;
import com.gtnewhorizon.gtnhlib.entity.ai.memory.MemoryModuleType;
import com.mojang.datafixers.kinds.*;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Unit;

public class BehaviorBuilder<E extends EntityLivingBase, M> implements App<BehaviorBuilder.Mu<E>, M> {

    private final BehaviorBuilder.TriggerWithResult<E, M> trigger;

    public static <E extends EntityLivingBase, M> BehaviorBuilder<E, M> unbox(App<BehaviorBuilder.Mu<E>, M> box) {
        return (BehaviorBuilder<E, M>) box;
    }

    public static <E extends EntityLivingBase & BrainHolder> BehaviorBuilder.Instance<E> instance() {
        return new BehaviorBuilder.Instance<>();
    }

    public static <E extends EntityLivingBase & BrainHolder> OneShot<E> create(
            Function<Instance<E>, ? extends App<Mu<E>, Trigger<E>>> builder) {
        final BehaviorBuilder.TriggerWithResult<E, Trigger<E>> resolvedBuilder = get(
                (App<BehaviorBuilder.Mu<E>, Trigger<E>>) builder.apply(instance()));
        return new OneShot<E>() {

            @Override
            public boolean trigger(WorldServer level, E body, long timestamp) {
                Trigger<E> trigger = resolvedBuilder.tryTrigger(level, body, timestamp);
                return trigger == null ? false : trigger.trigger(level, body, timestamp);
            }

            @Override
            public Set<MemoryModuleType<?>> getRequiredMemories() {
                return resolvedBuilder.memories();
            }

            @Override
            public String debugString() {
                return "OneShot[" + resolvedBuilder.debugString() + "]";
            }

            @Override
            public String toString() {
                return this.debugString();
            }
        };
    }

    public static <E extends EntityLivingBase & BrainHolder> OneShot<E> sequence(Trigger<? super E> first,
            OneShot<? super E> second) {
        final OneShot<E> wrapped = create(i -> i.group(i.ifTriggered(first)).apply(i, var1x -> second::trigger));
        return new OneShot<E>() {

            @Override
            public boolean trigger(WorldServer level, E body, long timestamp) {
                return wrapped.trigger(level, body, timestamp);
            }

            @Override
            public Set<MemoryModuleType<?>> getRequiredMemories() {
                Set<MemoryModuleType<?>> memories = new HashSet<>();
                memories.addAll(wrapped.getRequiredMemories());
                memories.addAll(second.getRequiredMemories());
                return memories;
            }

            @Override
            public String debugString() {
                return "OneShot[stuff]";
            }

            @Override
            public String toString() {
                return this.debugString();
            }
        };
    }

    public static <E extends EntityLivingBase & BrainHolder> OneShot<E> triggerIf(Predicate<E> predicate,
            OneShot<? super E> behavior) {
        return sequence(triggerIf(predicate), behavior);
    }

    public static <E extends EntityLivingBase & BrainHolder> OneShot<E> triggerIf(Predicate<E> predicate) {
        return create(i -> i.point((level, body, timestamp) -> predicate.test(body)));
    }

    public static <E extends EntityLivingBase & BrainHolder> OneShot<E> triggerIf(
            BiPredicate<WorldServer, E> predicate) {
        return create(i -> i.point((level, body, timestamp) -> predicate.test(level, body)));
    }

    private static <E extends EntityLivingBase, M> BehaviorBuilder.TriggerWithResult<E, M> get(
            App<BehaviorBuilder.Mu<E>, M> box) {
        return unbox(box).trigger;
    }

    private BehaviorBuilder(BehaviorBuilder.TriggerWithResult<E, M> trigger) {
        this.trigger = trigger;
    }

    private static <E extends EntityLivingBase, M> BehaviorBuilder<E, M> create(
            BehaviorBuilder.TriggerWithResult<E, M> instanceFactory) {
        return new BehaviorBuilder<>(instanceFactory);
    }

    private static final class Constant<E extends EntityLivingBase, A> extends BehaviorBuilder<E, A> {

        private Constant(A a) {
            this(a, () -> "C[" + a + "]");
        }

        private Constant(A a, Supplier<String> debugString) {
            super(new BehaviorBuilder.TriggerWithResult<E, A>() {

                @Override
                public A tryTrigger(WorldServer level, E body, long timestamp) {
                    return a;
                }

                @Override
                public Set<MemoryModuleType<?>> memories() {
                    return Set.of();
                }

                @Override
                public String debugString() {
                    return debugString.get();
                }

                @Override
                public String toString() {
                    return this.debugString();
                }
            });
        }
    }

    public static final class Instance<E extends EntityLivingBase & BrainHolder>
            implements Applicative<Mu<E>, Instance.Mu<E>> {

        public <Value> Optional<Value> tryGet(MemoryAccessor<OptionalBox.Mu, Value> box) {
            return OptionalBox.unbox(box.value());
        }

        public <Value> Value get(MemoryAccessor<IdF.Mu, Value> box) {
            return IdF.get(box.value());
        }

        public <Value> BehaviorBuilder<E, MemoryAccessor<OptionalBox.Mu, Value>> registered(
                MemoryModuleType<Value> memory) {
            return new BehaviorBuilder.PureMemory<>(new MemoryCondition.Registered<>(memory));
        }

        public <Value> BehaviorBuilder<E, MemoryAccessor<IdF.Mu, Value>> present(MemoryModuleType<Value> memory) {
            return new BehaviorBuilder.PureMemory<>(new MemoryCondition.Present<>(memory));
        }

        public <Value> BehaviorBuilder<E, MemoryAccessor<Const.Mu<Unit>, Value>> absent(
                MemoryModuleType<Value> memory) {
            return new BehaviorBuilder.PureMemory<>(new MemoryCondition.Absent<>(memory));
        }

        public BehaviorBuilder<E, Unit> ifTriggered(Trigger<? super E> dependentTrigger) {
            return new BehaviorBuilder.TriggerWrapper<>(dependentTrigger);
        }

        public <A> BehaviorBuilder<E, A> point(A a) {
            return new BehaviorBuilder.Constant<>(a);
        }

        public <A> BehaviorBuilder<E, A> point(Supplier<String> debugString, A a) {
            return new BehaviorBuilder.Constant<>(a, debugString);
        }

        @Override
        public <A, R> Function<App<BehaviorBuilder.Mu<E>, A>, App<BehaviorBuilder.Mu<E>, R>> lift1(
                App<BehaviorBuilder.Mu<E>, Function<A, R>> function) {
            return a -> {
                final BehaviorBuilder.TriggerWithResult<E, A> aTrigger = BehaviorBuilder.get(a);
                final BehaviorBuilder.TriggerWithResult<E, Function<A, R>> fTrigger = BehaviorBuilder.get(function);
                return BehaviorBuilder.create(new BehaviorBuilder.TriggerWithResult<E, R>() {

                    @Override
                    public R tryTrigger(WorldServer level, E body, long timestamp) {
                        A ra = (A) aTrigger.tryTrigger(level, body, timestamp);
                        if (ra == null) {
                            return null;
                        }

                        Function<A, R> rf = (Function<A, R>) fTrigger.tryTrigger(level, body, timestamp);
                        return (R) (rf == null ? null : rf.apply(ra));
                    }

                    @Override
                    public Set<MemoryModuleType<?>> memories() {
                        Set<MemoryModuleType<?>> memories = new HashSet<>();
                        memories.addAll(aTrigger.memories());
                        memories.addAll(fTrigger.memories());
                        return memories;
                    }

                    @Override
                    public String debugString() {
                        return fTrigger.debugString() + " * " + aTrigger.debugString();
                    }

                    @Override
                    public String toString() {
                        return this.debugString();
                    }
                });
            };
        }

        public <T, R> BehaviorBuilder<E, R> map(Function<? super T, ? extends R> func,
                App<BehaviorBuilder.Mu<E>, T> ts) {
            final BehaviorBuilder.TriggerWithResult<E, T> tTrigger = BehaviorBuilder.get(ts);
            return BehaviorBuilder.create(new BehaviorBuilder.TriggerWithResult<E, R>() {

                @Override
                public R tryTrigger(WorldServer level, E body, long timestamp) {
                    T t = tTrigger.tryTrigger(level, body, timestamp);
                    return (R) (t == null ? null : func.apply(t));
                }

                @Override
                public Set<MemoryModuleType<?>> memories() {
                    return tTrigger.memories();
                }

                @Override
                public String debugString() {
                    return tTrigger.debugString() + ".map[" + func + "]";
                }

                @Override
                public String toString() {
                    return this.debugString();
                }
            });
        }

        public <A, B, R> BehaviorBuilder<E, R> ap2(App<BehaviorBuilder.Mu<E>, BiFunction<A, B, R>> func,
                App<BehaviorBuilder.Mu<E>, A> a, App<BehaviorBuilder.Mu<E>, B> b) {
            final BehaviorBuilder.TriggerWithResult<E, A> aTrigger = BehaviorBuilder.get(a);
            final BehaviorBuilder.TriggerWithResult<E, B> bTrigger = BehaviorBuilder.get(b);
            final BehaviorBuilder.TriggerWithResult<E, BiFunction<A, B, R>> fTrigger = BehaviorBuilder.get(func);
            return BehaviorBuilder.create(new BehaviorBuilder.TriggerWithResult<E, R>() {

                @Override
                public R tryTrigger(WorldServer level, E body, long timestamp) {
                    A ra = aTrigger.tryTrigger(level, body, timestamp);
                    if (ra == null) {
                        return null;
                    }

                    B rb = bTrigger.tryTrigger(level, body, timestamp);
                    if (rb == null) {
                        return null;
                    }

                    BiFunction<A, B, R> fr = fTrigger.tryTrigger(level, body, timestamp);
                    return fr == null ? null : fr.apply(ra, rb);
                }

                @Override
                public Set<MemoryModuleType<?>> memories() {
                    Set<MemoryModuleType<?>> memories = new HashSet<>();
                    memories.addAll(aTrigger.memories());
                    memories.addAll(bTrigger.memories());
                    memories.addAll(fTrigger.memories());
                    return memories;
                }

                @Override
                public String debugString() {
                    return fTrigger.debugString() + " * " + aTrigger.debugString() + " * " + bTrigger.debugString();
                }

                @Override
                public String toString() {
                    return this.debugString();
                }
            });
        }

        public <T1, T2, T3, R> BehaviorBuilder<E, R> ap3(App<BehaviorBuilder.Mu<E>, Function3<T1, T2, T3, R>> func,
                App<BehaviorBuilder.Mu<E>, T1> t1, App<BehaviorBuilder.Mu<E>, T2> t2,
                App<BehaviorBuilder.Mu<E>, T3> t3) {
            final BehaviorBuilder.TriggerWithResult<E, T1> t1Trigger = BehaviorBuilder.get(t1);
            final BehaviorBuilder.TriggerWithResult<E, T2> t2Trigger = BehaviorBuilder.get(t2);
            final BehaviorBuilder.TriggerWithResult<E, T3> t3Trigger = BehaviorBuilder.get(t3);
            final BehaviorBuilder.TriggerWithResult<E, Function3<T1, T2, T3, R>> fTrigger = BehaviorBuilder.get(func);
            return BehaviorBuilder.create(new BehaviorBuilder.TriggerWithResult<E, R>() {

                @Override
                public R tryTrigger(WorldServer level, E body, long timestamp) {
                    T1 r1 = t1Trigger.tryTrigger(level, body, timestamp);
                    if (r1 == null) {
                        return null;
                    }

                    T2 r2 = t2Trigger.tryTrigger(level, body, timestamp);
                    if (r2 == null) {
                        return null;
                    }

                    T3 r3 = t3Trigger.tryTrigger(level, body, timestamp);
                    if (r3 == null) {
                        return null;
                    }

                    Function3<T1, T2, T3, R> rf = fTrigger.tryTrigger(level, body, timestamp);
                    return rf == null ? null : rf.apply(r1, r2, r3);
                }

                @Override
                public Set<MemoryModuleType<?>> memories() {
                    Set<MemoryModuleType<?>> memories = new HashSet<>();
                    memories.addAll(t1Trigger.memories());
                    memories.addAll(t2Trigger.memories());
                    memories.addAll(t3Trigger.memories());
                    memories.addAll(fTrigger.memories());
                    return memories;
                }

                @Override
                public String debugString() {
                    return fTrigger.debugString() + " * "
                            + t1Trigger.debugString()
                            + " * "
                            + t2Trigger.debugString()
                            + " * "
                            + t3Trigger.debugString();
                }

                @Override
                public String toString() {
                    return this.debugString();
                }
            });
        }

        public <T1, T2, T3, T4, R> BehaviorBuilder<E, R> ap4(
                App<BehaviorBuilder.Mu<E>, Function4<T1, T2, T3, T4, R>> func, App<BehaviorBuilder.Mu<E>, T1> t1,
                App<BehaviorBuilder.Mu<E>, T2> t2, App<BehaviorBuilder.Mu<E>, T3> t3,
                App<BehaviorBuilder.Mu<E>, T4> t4) {
            final BehaviorBuilder.TriggerWithResult<E, T1> t1Trigger = BehaviorBuilder.get(t1);
            final BehaviorBuilder.TriggerWithResult<E, T2> t2Trigger = BehaviorBuilder.get(t2);
            final BehaviorBuilder.TriggerWithResult<E, T3> t3Trigger = BehaviorBuilder.get(t3);
            final BehaviorBuilder.TriggerWithResult<E, T4> t4Trigger = BehaviorBuilder.get(t4);
            final BehaviorBuilder.TriggerWithResult<E, Function4<T1, T2, T3, T4, R>> fTrigger = BehaviorBuilder
                    .get(func);
            return BehaviorBuilder.create(new BehaviorBuilder.TriggerWithResult<E, R>() {

                @Override
                public R tryTrigger(WorldServer level, E body, long timestamp) {
                    T1 r1 = t1Trigger.tryTrigger(level, body, timestamp);
                    if (r1 == null) {
                        return null;
                    }

                    T2 r2 = t2Trigger.tryTrigger(level, body, timestamp);
                    if (r2 == null) {
                        return null;
                    }

                    T3 r3 = t3Trigger.tryTrigger(level, body, timestamp);
                    if (r3 == null) {
                        return null;
                    }

                    T4 r4 = t4Trigger.tryTrigger(level, body, timestamp);
                    if (r4 == null) {
                        return null;
                    }

                    Function4<T1, T2, T3, T4, R> rf = fTrigger.tryTrigger(level, body, timestamp);
                    return rf == null ? null : rf.apply(r1, r2, r3, r4);
                }

                @Override
                public Set<MemoryModuleType<?>> memories() {
                    Set<MemoryModuleType<?>> memories = new HashSet<>();
                    memories.addAll(t1Trigger.memories());
                    memories.addAll(t2Trigger.memories());
                    memories.addAll(t3Trigger.memories());
                    memories.addAll(t4Trigger.memories());
                    memories.addAll(fTrigger.memories());
                    return memories;
                }

                @Override
                public String debugString() {
                    return fTrigger.debugString() + " * "
                            + t1Trigger.debugString()
                            + " * "
                            + t2Trigger.debugString()
                            + " * "
                            + t3Trigger.debugString()
                            + " * "
                            + t4Trigger.debugString();
                }

                @Override
                public String toString() {
                    return this.debugString();
                }
            });
        }

        private static final class Mu<E extends EntityLivingBase> implements Applicative.Mu {
        }
    }

    public static final class Mu<E extends EntityLivingBase> implements K1 {
    }

    private static final class PureMemory<E extends EntityLivingBase & BrainHolder, F extends K1, Value>
            extends BehaviorBuilder<E, MemoryAccessor<F, Value>> {

        private PureMemory(MemoryCondition<F, Value> condition) {
            super(new BehaviorBuilder.TriggerWithResult<E, MemoryAccessor<F, Value>>() {

                public @Nullable MemoryAccessor<F, Value> tryTrigger(WorldServer level, E body, long timestamp) {
                    Brain<?> brain = body.getBrain();
                    Optional<Value> value = brain.getMemoryInternal(condition.memory());
                    return value == null ? null : condition.createAccessor(brain, value);
                }

                @Override
                public Set<MemoryModuleType<?>> memories() {
                    return Set.of(condition.memory());
                }

                @Override
                public String debugString() {
                    return "M[" + condition + "]";
                }

                @Override
                public String toString() {
                    return this.debugString();
                }
            });
        }
    }

    private interface TriggerWithResult<E extends EntityLivingBase, R> {

        @Nullable
        R tryTrigger(final WorldServer level, final E body, final long timestamp);

        Set<MemoryModuleType<?>> memories();

        String debugString();
    }

    private static final class TriggerWrapper<E extends EntityLivingBase & BrainHolder>
            extends BehaviorBuilder<E, Unit> {

        private TriggerWrapper(Trigger<? super E> dependentTrigger) {
            super(new BehaviorBuilder.TriggerWithResult<E, Unit>() {

                public @Nullable Unit tryTrigger(WorldServer level, E body, long timestamp) {
                    return dependentTrigger.trigger(level, body, timestamp) ? Unit.INSTANCE : null;
                }

                @Override
                public Set<MemoryModuleType<?>> memories() {
                    return Set.of();
                }

                @Override
                public String debugString() {
                    return "T[" + dependentTrigger + "]";
                }
            });
        }
    }
}
