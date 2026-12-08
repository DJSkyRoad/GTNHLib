package com.gtnewhorizon.gtnhlib.client.model.geom.builders;

import java.util.Set;

import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import com.gtnewhorizon.gtnhlib.client.model.geom.ModelPart;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

// parity coming from vanilla 26.3
@SideOnly(Side.CLIENT)
public final class CubeDefinition {

    private final @Nullable String comment;
    private final Vector3fc origin;
    private final Vector3fc dimensions;
    private final CubeDeformation grow;
    private final boolean mirror;
    private final UVPair texCoord;
    private final UVPair texScale;
    private final Set<ForgeDirection> visibleFaces;

    public CubeDefinition(@Nullable String comment, float xTexOffs, float yTexOffs, float minX, float minY, float minZ,
            float width, float height, float depth, CubeDeformation grow, boolean mirror, float xTexScale,
            float yTexScale, Set<ForgeDirection> visibleFaces) {
        this.comment = comment;
        this.texCoord = new UVPair(xTexOffs, yTexOffs);
        this.origin = new Vector3f(minX, minY, minZ);
        this.dimensions = new Vector3f(width, height, depth);
        this.grow = grow;
        this.mirror = mirror;
        this.texScale = new UVPair(xTexScale, yTexScale);
        this.visibleFaces = visibleFaces;
    }

    public ModelPart.Cube bake(int texScaleX, int texScaleY) {
        return new ModelPart.Cube(
                (int) this.texCoord.u(),
                (int) this.texCoord.v(),
                this.origin.x(),
                this.origin.y(),
                this.origin.z(),
                this.dimensions.x(),
                this.dimensions.y(),
                this.dimensions.z(),
                this.grow.growX,
                this.grow.growY,
                this.grow.growZ,
                this.mirror,
                texScaleX * this.texScale.u(),
                texScaleY * this.texScale.v(),
                this.visibleFaces);
    }
}
