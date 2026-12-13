package com.gtnewhorizon.gtnhlib.entity.ai.behavior.declarative;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.WorldServer;

import com.gtnewhorizon.gtnhlib.entity.ai.BrainHolder;

public interface Trigger<E extends EntityLivingBase & BrainHolder> {

    boolean trigger(final WorldServer level, final E body, final long timestamp);
}
