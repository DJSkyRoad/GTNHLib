package com.gtnewhorizon.gtnhlib.client.model.geom.builders;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

// Direct parity coming from vanilla 26.3
@SideOnly(Side.CLIENT)
public class CubeDeformation {

    public static final CubeDeformation NONE = new CubeDeformation(0.0F);
    final float growX;
    final float growY;
    final float growZ;

    public CubeDeformation(float growX, float growY, float growZ) {
        this.growX = growX;
        this.growY = growY;
        this.growZ = growZ;
    }

    public CubeDeformation(float grow) {
        this(grow, grow, grow);
    }

    public CubeDeformation extend(float factor) {
        return new CubeDeformation(this.growX + factor, this.growY + factor, this.growZ + factor);
    }

    public CubeDeformation extend(float factorX, float factorY, float factorZ) {
        return new CubeDeformation(this.growX + factorX, this.growY + factorY, this.growZ + factorZ);
    }
}
