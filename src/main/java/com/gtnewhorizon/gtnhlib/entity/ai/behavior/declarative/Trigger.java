package com.gtnewhorizon.gtnhlib.entity.ai.behavior.declarative;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.WorldServer;

public interface Trigger<E extends EntityLivingBase> {

    boolean trigger(final WorldServer level, final E body, final long timestamp);
}
