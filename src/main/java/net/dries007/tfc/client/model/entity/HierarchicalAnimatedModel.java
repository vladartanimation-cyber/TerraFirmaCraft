/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model.entity;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;

import net.dries007.tfc.client.render.entity.TFCAnimalRenderState;

/**
 * Shared model base for TFC's animated creatures. Animation definitions are baked
 * once per model instance and reused for all render-state snapshots.
 */
public abstract class HierarchicalAnimatedModel<E extends Entity> extends EntityModel<TFCAnimalRenderState>
{
    private final Map<AnimationDefinition, KeyframeAnimation> animations = new HashMap<>();

    protected HierarchicalAnimatedModel(ModelPart root)
    {
        super(root);
    }

    @Override
    public void setupAnim(TFCAnimalRenderState state)
    {
        resetPose();
    }

    /**
     * Legacy entity-based overload retained temporarily for models that are being
     * migrated in groups. The renderer calls the render-state overload above.
     */
    public void setupAnim(E entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch)
    {
        resetPose();
    }

    public float getAdjustedLandSpeed(E entity)
    {
        return getAdjustedLandSpeed(entity, 80f, 8f);
    }

    public float getAdjustedLandSpeed(E entity, float scale, float max)
    {
        return Math.min((float) entity.getDeltaMovement().lengthSqr() * scale, max);
    }

    protected final KeyframeAnimation animation(AnimationDefinition definition)
    {
        return animations.computeIfAbsent(definition, key -> key.bake(root()));
    }

    protected final void animate(AnimationState state, AnimationDefinition definition, float ageInTicks)
    {
        animation(definition).apply(state, ageInTicks);
    }

    protected final void animate(AnimationState state, AnimationDefinition definition, float ageInTicks, float speedFactor)
    {
        animation(definition).apply(state, ageInTicks, speedFactor);
    }

    protected final void animateWalk(AnimationDefinition definition, float limbSwing, float limbSwingAmount, float speedFactor, float scaleFactor)
    {
        animation(definition).applyWalk(limbSwing, limbSwingAmount, speedFactor, scaleFactor);
    }
}
