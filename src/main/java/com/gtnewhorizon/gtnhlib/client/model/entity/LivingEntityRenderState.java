package com.gtnewhorizon.gtnhlib.client.model.entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class LivingEntityRenderState extends EntityRenderState {

    public float yRot;
    public float xRot;
    public float walkAnimationPos;
    public float walkAnimationSpeed;
    public boolean isBaby;
}
