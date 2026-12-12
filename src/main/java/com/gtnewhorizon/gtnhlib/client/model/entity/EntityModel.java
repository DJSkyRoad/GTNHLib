package com.gtnewhorizon.gtnhlib.client.model.entity;

import net.minecraft.entity.Entity;

import com.gtnewhorizon.gtnhlib.client.model.geom.ModelPart;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public abstract class EntityModel<T extends EntityRenderState> extends Model<T> {

    public static final float MODEL_Y_OFFSET = -1.501F;

    private T state;

    protected EntityModel(ModelPart root) {
        super(root);
    }

    protected abstract T createRendererState();

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
            float headPitch, float scale) {
        if (this.state == null) {
            this.state = this.createRendererState();
        }
        T state = this.state;
        state.entity = entity;
        state.ageInTicks = ageInTicks;
        if (state instanceof LivingEntityRenderState living) {
            living.walkAnimationPos = limbSwing;
            living.walkAnimationSpeed = limbSwingAmount;
            living.yRot = netHeadYaw;
            living.xRot = headPitch;
            living.isBaby = this.isChild;
        }
        this.setupAnim(state);
        this.renderToBuffer();
        state.entity = null;
    }
}
