/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.entity;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;

/**
 * Immutable per-frame snapshot shared by TFC's custom mob renderers and models.
 * Animation states are copied from entities during extraction, keeping model
 * setup independent from live world entities.
 */
public class TFCAnimalRenderState extends LivingEntityRenderState
{
    public Identifier texture;

    public boolean isOnGround;
    public boolean isInWaterOrBubble;
    public boolean isAggressive;
    public boolean isMovingOnLand;
    public boolean isSleeping;
    public boolean isSitting;
    public boolean hurtByEntity;
    public boolean bearCrawlsOn;
    public boolean isTelegraphingAttack;

    public float landSpeed;
    public int telegraphAttackTick;
    public float headRollAngle;
    public float geneticScale = 1.0F;
    public float flap;
    public float flapSpeed;

    public boolean hasProduct;
    public boolean isMale;
    public boolean isPlayingDead;
    public boolean isClimbing;
    public boolean displayMaleCharacteristics;
    public boolean displayFemaleCharacteristics;
    public boolean hasDogOwner;
    public int dogCollarColor;

    public final AnimationState sitAnimationState = new AnimationState();
    public final AnimationState sitPoseAnimationState = new AnimationState();
    public final AnimationState sitUpAnimationState = new AnimationState();
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState dashAnimationState = new AnimationState();

    public final AnimationState sleepingAnimation = new AnimationState();
    public final AnimationState attackingAnimation = new AnimationState();
    public final AnimationState hurtAnimation = new AnimationState();
    public final AnimationState idleAnimation = new AnimationState();
    public final AnimationState swimmingAnimation = new AnimationState();
    public final AnimationState walkingAnimation = new AnimationState();
    public final AnimationState eatingAnimation = new AnimationState();
    public final AnimationState searchingAnimation = new AnimationState();
    public final AnimationState sniffingAnimation = new AnimationState();
    public final AnimationState draggingAnimation = new AnimationState();
    public final AnimationState thrownAnimation = new AnimationState();
    public final AnimationState hidingAnimation = new AnimationState();
}
