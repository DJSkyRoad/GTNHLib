package com.gtnewhorizon.gtnhlib.client.model.geom.builders;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

// Direct parity coming from vanilla 26.3
@SideOnly(Side.CLIENT)
public class MaterialDefinition {

    final int xTexSize;
    final int yTexSize;

    public MaterialDefinition(int xTexSize, int yTexSize) {
        this.xTexSize = xTexSize;
        this.yTexSize = yTexSize;
    }
}
