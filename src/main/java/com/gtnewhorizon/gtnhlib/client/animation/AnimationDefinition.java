package com.gtnewhorizon.gtnhlib.client.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.github.bsideup.jabel.Desugar;
import com.google.common.collect.Maps;
import com.gtnewhorizon.gtnhlib.client.model.geom.ModelPart;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public @Desugar record AnimationDefinition(float lengthInSeconds, boolean looping,
        Map<String, List<AnimationChannel>> boneAnimations) {

    public KeyframeAnimation bake(ModelPart root) {
        return KeyframeAnimation.bake(root, this);
    }

    public static class Builder {

        private final float length;
        private final Map<String, List<AnimationChannel>> animationByBone = Maps.newHashMap();
        private boolean looping;

        public static AnimationDefinition.Builder withLength(float lengthInSeconds) {
            return new AnimationDefinition.Builder(lengthInSeconds);
        }

        private Builder(float length) {
            this.length = length;
        }

        public AnimationDefinition.Builder looping() {
            this.looping = true;
            return this;
        }

        public AnimationDefinition.Builder addAnimation(String boneName, AnimationChannel animation) {
            this.animationByBone.computeIfAbsent(boneName, k -> new ArrayList<>()).add(animation);
            return this;
        }

        public AnimationDefinition build() {
            return new AnimationDefinition(this.length, this.looping, this.animationByBone);
        }
    }
}
