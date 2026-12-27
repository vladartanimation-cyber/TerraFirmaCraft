/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.mixin.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.dries007.tfc.common.items.JavelinItem;

/**
 * Uses Minecraft 26.4's skeleton render state to select the spear pose for TFC javelins.
 */
@Mixin(SkeletonModel.class)
public abstract class SkeletonModelMixin extends HumanoidModel<SkeletonRenderState>
{
    public SkeletonModelMixin(ModelPart root)
    {
        super(root);
    }

    @Inject(method = "setupAnim", at = @At("HEAD"))
    private void tfc$setupJavelinPose(SkeletonRenderState state, CallbackInfo ci)
    {
        if (state.isAggressive && state.getMainHandItemStack().getItem() instanceof JavelinItem)
        {
            if (state.mainArm == HumanoidArm.RIGHT)
            {
                state.rightArmPose = ArmPose.SPEAR;
            }
            else
            {
                state.leftArmPose = ArmPose.SPEAR;
            }
        }
    }
}
