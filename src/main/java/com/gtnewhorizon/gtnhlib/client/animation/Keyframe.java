package com.gtnewhorizon.gtnhlib.client.animation;

import org.joml.Vector3fc;

import com.github.bsideup.jabel.Desugar;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public @Desugar record Keyframe(float timestamp, Vector3fc preTarget, Vector3fc postTarget,
        AnimationChannel.Interpolation interpolation) {

    public Keyframe(float timestamp, Vector3fc postTarget, AnimationChannel.Interpolation interpolation) {
        this(timestamp, postTarget, postTarget, interpolation);
    }
}
