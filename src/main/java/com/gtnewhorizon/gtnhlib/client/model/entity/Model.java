package com.gtnewhorizon.gtnhlib.client.model.entity;

import java.util.List;

import net.minecraft.client.model.ModelBase;

import com.gtnewhorizon.gtnhlib.client.model.geom.ModelPart;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public abstract class Model<S> extends ModelBase {

    protected final ModelPart root;
    private final List<ModelPart> allParts;

    public Model(ModelPart root) {
        this.root = root;
        this.allParts = root.getAllParts();
    }

    public final void renderToBuffer() {
        this.root.render();
    }

    public final ModelPart root() {
        return this.root;
    }

    public final List<ModelPart> allParts() {
        return this.allParts;
    }

    public void setupAnim(S state) {
        this.resetPose();
    }

    public final void resetPose() {
        for (ModelPart part : this.allParts) {
            part.resetPose();
        }
    }

}
