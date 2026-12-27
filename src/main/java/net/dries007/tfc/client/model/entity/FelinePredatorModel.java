/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model.entity;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;

import net.dries007.tfc.client.render.entity.TFCAnimalRenderState;

import net.dries007.tfc.common.entities.predator.FelinePredator;

public class FelinePredatorModel<E extends FelinePredator> extends HierarchicalAnimatedModel<E>
{
    private final AnimationDefinition sleep;
    private final AnimationDefinition walk;
    private final AnimationDefinition run;
    private final AnimationDefinition attack;

    public FelinePredatorModel(ModelPart root, AnimationDefinition sleep, AnimationDefinition walk, AnimationDefinition run, AnimationDefinition attack)
    {
        super(root);
        this.sleep = sleep;
        this.walk = walk;
        this.run = run;
        this.attack = attack;
    }

    @Override
    public void setupAnim(TFCAnimalRenderState state)
    {
        super.setupAnim(state);
        final float limbSwing = state.walkAnimationPos;
        final float limbSwingAmount = state.walkAnimationSpeed;
        if (state.sleepingAnimation.isStarted())
        {
            setupSleeping();
            this.animate(state.sleepingAnimation, sleep, state.ageInTicks);
        }
        else
        {
            if (state.isInWaterOrBubble || !state.isAggressive || !state.isMovingOnLand)
            {
                this.animateWalk(walk, limbSwing, limbSwingAmount, 2.5f, 2.5f);
            }
            else
            {
                this.animateWalk(run, limbSwing, limbSwingAmount, 1f, 2.5f);
            }
            this.animate(state.attackingAnimation, attack, state.ageInTicks);
            setupHeadRotations(state.yRot, state.xRot);
        }
    }

    public void setupHeadRotations(float yaw, float pitch)
    {

    }

    public void setupSleeping()
    {

    }
}
