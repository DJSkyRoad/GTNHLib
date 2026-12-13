package com.gtnewhorizon.gtnhlib.entity.ai.behavior;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.WorldServer;

import com.gtnewhorizon.gtnhlib.entity.ai.BrainHolder;
import com.gtnewhorizon.gtnhlib.entity.ai.behavior.declarative.Trigger;

public abstract class OneShot<E extends EntityLivingBase & BrainHolder> implements BehaviorControl<E>, Trigger<E> {

    private Behavior.Status status = Behavior.Status.STOPPED;

    @Override
    public final Behavior.Status getStatus() {
        return this.status;
    }

    @Override
    public final boolean tryStart(WorldServer level, E body, long timestamp) {
        if (this.trigger(level, body, timestamp)) {
            this.status = Behavior.Status.RUNNING;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public final void tickOrStop(WorldServer level, E body, long timestamp) {
        this.doStop(level, body, timestamp);
    }

    @Override
    public final void doStop(WorldServer level, E body, long timestamp) {
        this.status = Behavior.Status.STOPPED;
    }

    @Override
    public String debugString() {
        return this.getClass().getSimpleName();
    }
}
