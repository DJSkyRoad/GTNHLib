package com.gtnewhorizon.gtnhlib.client.model.entity;

import net.minecraft.entity.Entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class EntityRenderState {

    public Entity entity;
    public float ageInTicks;

}
