package com.gtnewhorizon.gtnhlib.entity.ai.sensing;

import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiPredicate;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.gtnewhorizon.gtnhlib.entity.ai.BrainHolder;
import com.gtnewhorizon.gtnhlib.entity.ai.memory.MemoryModuleType;

public abstract class Sensor<E extends EntityLivingBase & BrainHolder> {

    private static final int DEFAULT_SCAN_RATE = 20;
    private static final int DEFAULT_TARGETING_RANGE = 16;
    private static final TargetingConditions TARGET_CONDITIONS = TargetingConditions.forNonCombat().range(16.0);
    private static final TargetingConditions TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING = TargetingConditions
            .forNonCombat().range(16.0).ignoreInvisibilityTesting();
    private static final TargetingConditions ATTACK_TARGET_CONDITIONS = TargetingConditions.forCombat().range(16.0);
    private static final TargetingConditions ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING = TargetingConditions
            .forCombat().range(16.0).ignoreInvisibilityTesting();
    private static final TargetingConditions ATTACK_TARGET_CONDITIONS_IGNORE_LINE_OF_SIGHT = TargetingConditions
            .forCombat().range(16.0).ignoreLineOfSight();
    private static final TargetingConditions ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_AND_LINE_OF_SIGHT = TargetingConditions
            .forCombat().range(16.0).ignoreLineOfSight().ignoreInvisibilityTesting();
    private final int scanRate;
    private long timeToTick;

    public Sensor(int scanRate) {
        this.scanRate = scanRate;
    }

    public Sensor() {
        this(20);
    }

    public void randomlyDelayStart(RandomSource randomSource) {
        this.timeToTick = randomSource.nextInt(this.scanRate);
    }

    public final void tick(WorldServer level, E body) {
        if (--this.timeToTick <= 0L) {
            this.timeToTick = this.scanRate;
            this.updateTargetingConditionRanges(body);
            this.doTick(level, body);
        }
    }

    private void updateTargetingConditionRanges(E body) {
        double followRange = body.getAttributeValue(Attributes.FOLLOW_RANGE);
        TARGET_CONDITIONS.range(followRange);
        TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.range(followRange);
        ATTACK_TARGET_CONDITIONS.range(followRange);
        ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.range(followRange);
        ATTACK_TARGET_CONDITIONS_IGNORE_LINE_OF_SIGHT.range(followRange);
        ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_AND_LINE_OF_SIGHT.range(followRange);
    }

    protected abstract void doTick(final WorldServer level, final E body);

    public abstract Set<MemoryModuleType<?>> requires();

    public static <E extends EntityLivingBase & BrainHolder> boolean isEntityTargetable(World level, E body,
            EntityLivingBase entity) {
        return body.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, entity)
                ? TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.test(level, body, entity)
                : TARGET_CONDITIONS.test(level, body, entity);
    }

    public static <E extends EntityLivingBase & BrainHolder> boolean isEntityAttackable(WorldServer level, E body,
            EntityLivingBase target) {
        return body.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, target)
                ? ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.test(level, body, target)
                : ATTACK_TARGET_CONDITIONS.test(level, body, target);
    }

    public static BiPredicate<WorldServer, EntityLivingBase> wasEntityAttackableLastNTicks(EntityLivingBase body,
            int ticks) {
        return rememberPositives(ticks, (level, target) -> isEntityAttackable(level, body, target));
    }

    public static <E extends EntityLivingBase & BrainHolder> boolean isEntityAttackableIgnoringLineOfSight(
            EntityLivingBase level, E body, EntityLivingBase target) {
        return body.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, target)
                ? ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_AND_LINE_OF_SIGHT.test(level, body, target)
                : ATTACK_TARGET_CONDITIONS_IGNORE_LINE_OF_SIGHT.test(level, body, target);
    }

    public static <T, U> BiPredicate<T, U> rememberPositives(int invocations, BiPredicate<T, U> predicate) {
        AtomicInteger positivesLeft = new AtomicInteger(0);
        return (t, u) -> {
            if (predicate.test(t, u)) {
                positivesLeft.set(invocations);
                return true;
            } else {
                return positivesLeft.decrementAndGet() >= 0;
            }
        };
    }
}
