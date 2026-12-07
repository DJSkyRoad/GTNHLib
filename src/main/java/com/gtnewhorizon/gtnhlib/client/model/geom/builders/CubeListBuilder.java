package com.gtnewhorizon.gtnhlib.client.model.geom.builders;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import net.minecraftforge.common.util.ForgeDirection;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

// Direct parity coming from vanilla 26.3
@SideOnly(Side.CLIENT)
public class CubeListBuilder {

    private static final Set<ForgeDirection> ALL_VISIBLE = EnumSet.of(
            ForgeDirection.DOWN,
            ForgeDirection.UP,
            ForgeDirection.NORTH,
            ForgeDirection.SOUTH,
            ForgeDirection.WEST,
            ForgeDirection.EAST);
    private final List<CubeDefinition> cubes = Lists.newArrayList();
    private int xTexOffs;
    private int yTexOffs;
    private boolean mirror;

    public CubeListBuilder texOffs(int xTexOffs, int yTexOffs) {
        this.xTexOffs = xTexOffs;
        this.yTexOffs = yTexOffs;
        return this;
    }

    public CubeListBuilder mirror() {
        return this.mirror(true);
    }

    public CubeListBuilder mirror(boolean mirror) {
        this.mirror = mirror;
        return this;
    }

    public CubeListBuilder addBox(String id, float x0, float y0, float z0, int w, int h, int d, CubeDeformation g,
            int xTexOffs, int yTexOffs) {
        this.texOffs(xTexOffs, yTexOffs);
        this.cubes.add(
                new CubeDefinition(
                        id,
                        this.xTexOffs,
                        this.yTexOffs,
                        x0,
                        y0,
                        z0,
                        w,
                        h,
                        d,
                        g,
                        this.mirror,
                        1.0F,
                        1.0F,
                        ALL_VISIBLE));
        return this;
    }

    public CubeListBuilder addBox(String id, float x0, float y0, float z0, int w, int h, int d, int xTexOffs,
            int yTexOffs) {
        this.texOffs(xTexOffs, yTexOffs);
        this.cubes.add(
                new CubeDefinition(
                        id,
                        this.xTexOffs,
                        this.yTexOffs,
                        x0,
                        y0,
                        z0,
                        w,
                        h,
                        d,
                        CubeDeformation.NONE,
                        this.mirror,
                        1.0F,
                        1.0F,
                        ALL_VISIBLE));
        return this;
    }

    public CubeListBuilder addBox(float x0, float y0, float z0, float w, float h, float d) {
        this.cubes.add(
                new CubeDefinition(
                        null,
                        this.xTexOffs,
                        this.yTexOffs,
                        x0,
                        y0,
                        z0,
                        w,
                        h,
                        d,
                        CubeDeformation.NONE,
                        this.mirror,
                        1.0F,
                        1.0F,
                        ALL_VISIBLE));
        return this;
    }

    public CubeListBuilder addBox(float x0, float y0, float z0, float w, float h, float d,
            Set<ForgeDirection> visibleSides) {
        this.cubes.add(
                new CubeDefinition(
                        null,
                        this.xTexOffs,
                        this.yTexOffs,
                        x0,
                        y0,
                        z0,
                        w,
                        h,
                        d,
                        CubeDeformation.NONE,
                        this.mirror,
                        1.0F,
                        1.0F,
                        visibleSides));
        return this;
    }

    public CubeListBuilder addBox(String id, float x0, float y0, float z0, float w, float h, float d) {
        this.cubes.add(
                new CubeDefinition(
                        id,
                        this.xTexOffs,
                        this.yTexOffs,
                        x0,
                        y0,
                        z0,
                        w,
                        h,
                        d,
                        CubeDeformation.NONE,
                        this.mirror,
                        1.0F,
                        1.0F,
                        ALL_VISIBLE));
        return this;
    }

    public CubeListBuilder addBox(String id, float x0, float y0, float z0, float w, float h, float d,
            CubeDeformation g) {
        this.cubes.add(
                new CubeDefinition(
                        id,
                        this.xTexOffs,
                        this.yTexOffs,
                        x0,
                        y0,
                        z0,
                        w,
                        h,
                        d,
                        g,
                        this.mirror,
                        1.0F,
                        1.0F,
                        ALL_VISIBLE));
        return this;
    }

    public CubeListBuilder addBox(float x0, float y0, float z0, float w, float h, float d, boolean mirror) {
        this.cubes.add(
                new CubeDefinition(
                        null,
                        this.xTexOffs,
                        this.yTexOffs,
                        x0,
                        y0,
                        z0,
                        w,
                        h,
                        d,
                        CubeDeformation.NONE,
                        mirror,
                        1.0F,
                        1.0F,
                        ALL_VISIBLE));
        return this;
    }

    public CubeListBuilder addBox(float x0, float y0, float z0, float w, float h, float d, CubeDeformation g,
            float xTexScale, float yTexScale) {
        this.cubes.add(
                new CubeDefinition(
                        null,
                        this.xTexOffs,
                        this.yTexOffs,
                        x0,
                        y0,
                        z0,
                        w,
                        h,
                        d,
                        g,
                        this.mirror,
                        xTexScale,
                        yTexScale,
                        ALL_VISIBLE));
        return this;
    }

    public CubeListBuilder addBox(float x0, float y0, float z0, float w, float h, float d, CubeDeformation g) {
        this.cubes.add(
                new CubeDefinition(
                        null,
                        this.xTexOffs,
                        this.yTexOffs,
                        x0,
                        y0,
                        z0,
                        w,
                        h,
                        d,
                        g,
                        this.mirror,
                        1.0F,
                        1.0F,
                        ALL_VISIBLE));
        return this;
    }

    public List<CubeDefinition> getCubes() {
        return ImmutableList.copyOf(this.cubes);
    }

    public static CubeListBuilder create() {
        return new CubeListBuilder();
    }
}
