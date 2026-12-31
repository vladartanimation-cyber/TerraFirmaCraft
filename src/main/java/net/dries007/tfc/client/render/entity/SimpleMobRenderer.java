/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.entity;

import java.util.function.Function;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.entities.GenderedRenderAnimal;
import net.dries007.tfc.common.entities.EntityHelpers;
import net.dries007.tfc.common.entities.aquatic.AmphibiousAnimal;
import net.dries007.tfc.common.entities.aquatic.AquaticCritter;
import net.dries007.tfc.common.entities.aquatic.Jellyfish;
import net.dries007.tfc.common.entities.aquatic.Manatee;
import net.dries007.tfc.common.entities.aquatic.TFCDolphin;
import net.dries007.tfc.common.entities.aquatic.TFCTurtle;
import net.dries007.tfc.common.entities.prey.Pest;
import net.dries007.tfc.common.entities.prey.RammingPrey;
import net.dries007.tfc.common.entities.prey.Prey;
import net.dries007.tfc.common.entities.prey.WildAnimal;
import net.dries007.tfc.common.entities.predator.Predator;
import net.dries007.tfc.common.entities.livestock.pet.Dog;

/** Render-state based renderer used by most of TFC's custom mobs. */
public class SimpleMobRenderer<T extends Mob, M extends EntityModel<? super TFCAnimalRenderState>> extends MobRenderer<T, TFCAnimalRenderState, M>
{
    private final Identifier texture;
    @Nullable
    private final Identifier babyTexture;
    @Nullable
    private final Function<T, Identifier> textureGetter;
    private final boolean doesFlop;
    private final float scale;

    public SimpleMobRenderer(EntityRendererProvider.Context ctx, M model, String name, float shadow, boolean flop, float scale, boolean hasBabyTexture, boolean itemInMouth, @Nullable Function<T, Identifier> textureGetter)
    {
        super(ctx, model, shadow);
        this.doesFlop = flop;
        this.texture = RenderHelpers.animalTexture(name);
        this.babyTexture = hasBabyTexture ? RenderHelpers.animalTexture(name + "_young") : null;
        this.textureGetter = textureGetter != null ? textureGetter : entity -> babyTexture != null && entity.isBaby() ? babyTexture : texture;
        this.scale = scale;
        // The item-in-mouth layer remains disabled until it can be represented by the new submit pipeline.
    }

    @Override
    public TFCAnimalRenderState createRenderState()
    {
        return new TFCAnimalRenderState();
    }

    @Override
    public void extractRenderState(T entity, TFCAnimalRenderState state, float partialTick)
    {
        super.extractRenderState(entity, state, partialTick);

        state.texture = textureGetter.apply(entity);
        state.isOnGround = entity.onGround();
        state.isInWaterOrBubble = entity.isInWater();
        state.isAggressive = entity.isAggressive();
        state.isMovingOnLand = EntityHelpers.isMovingOnLand(entity);
        state.isMale = entity instanceof WildAnimal wildAnimal && wildAnimal.isMale();
        if (entity instanceof GenderedRenderAnimal gendered)
        {
            state.displayMaleCharacteristics = gendered.displayMaleCharacteristics();
            state.displayFemaleCharacteristics = gendered.displayFemaleCharacteristics();
        }
        if (entity instanceof AmphibiousAnimal amphibiousAnimal) state.isPlayingDead = amphibiousAnimal.isPlayingDead();
        state.isSitting = entity.getPose() == Pose.SITTING;
        state.landSpeed = (float) entity.getDeltaMovement().lengthSqr() * 80f;

        if (entity instanceof Predator predator)
        {
            state.sleepingAnimation.copyFrom(predator.sleepingAnimation);
            state.attackingAnimation.copyFrom(predator.attackingAnimation);
            state.isSleeping = predator.isSleeping();
            state.bearCrawlsOn = entity.getBlockStateOn().is(TFCTags.Blocks.BEAR_CRAWLS_ON);
            state.hurtByEntity = predator.getBrain().checkMemory(MemoryModuleType.HURT_BY_ENTITY, MemoryStatus.VALUE_PRESENT);
        }
        if (entity instanceof AquaticCritter critter)
        {
            state.idleAnimation.copyFrom(critter.idleAnimation);
            state.hurtAnimation.copyFrom(critter.hurtAnimation);
        }
        if (entity instanceof RammingPrey rammingPrey)
        {
            state.walkingAnimation.copyFrom(rammingPrey.walkingAnimation);
            state.attackingAnimation.copyFrom(rammingPrey.attackingAnimation);
            state.isTelegraphingAttack = rammingPrey.isTelegraphingAttack();
            state.telegraphAttackTick = rammingPrey.getTelegraphAttackTick();
        }
        if (entity instanceof Prey prey)
        {
            state.walkingAnimation.copyFrom(prey.walkingAnimation);
        }
        if (entity instanceof Pest pest)
        {
            state.eatingAnimation.copyFrom(pest.eatingAnimation);
            state.searchingAnimation.copyFrom(pest.searchingAnimation);
            state.sniffingAnimation.copyFrom(pest.sniffingAnimation);
            state.draggingAnimation.copyFrom(pest.draggingAnimation);
            state.isClimbing = pest.isClimbing();
        }
        if (entity instanceof Manatee manatee)
        {
            state.swimmingAnimation.copyFrom(manatee.swimmingAnimation);
            state.idleAnimation.copyFrom(manatee.idleAnimation);
        }
        if (entity instanceof TFCDolphin dolphin)
        {
            state.attackingAnimation.copyFrom(dolphin.attackingAnimation);
        }
        if (entity instanceof Jellyfish jellyfish)
        {
            state.swimmingAnimation.copyFrom(jellyfish.swimmingAnimation);
            state.idleAnimation.copyFrom(jellyfish.idleAnimation);
            state.thrownAnimation.copyFrom(jellyfish.thrownAnimation);
        }
        if (entity instanceof TFCTurtle turtle)
        {
            state.hidingAnimation.copyFrom(turtle.hidingAnimation);
        }
        if (entity instanceof Dog dog)
        {
            state.headRollAngle = dog.getHeadRollAngle(partialTick);
            state.isSleeping = dog.isSleeping();
            state.isSitting = dog.isSitting();
            state.hasDogOwner = dog.getOwnerUUID() != null;
            state.dogCollarColor = CommonColors.TEXTURE_TINT_COLORS.pick(dog.getCollarColor());
        }
    }

    @Override
    protected void setupRotations(TFCAnimalRenderState state, PoseStack poseStack, float bodyRot, float entityScale)
    {
        super.setupRotations(state, poseStack, bodyRot, entityScale);
        if (doesFlop)
        {
            // Patchouli's preview can be positioned at the origin; do not rotate that preview.
            if (Math.abs(state.x) < 0.01f && Math.abs(state.y) < 0.01f && Math.abs(state.z) < 0.01f)
            {
                return;
            }
            poseStack.rotateDegrees(Axis.ZP, Mth.sin(0.6F * state.ageInTicks));
            if (!state.isInWater)
            {
                poseStack.translate(0.1f, 0.1f, -0.1f);
                poseStack.rotateDegrees(Axis.ZP, 90f);
            }
        }
    }

    @Override
    protected void scale(TFCAnimalRenderState state, PoseStack poseStack)
    {
        final float amount = state.isBaby ? this.scale * 0.7f : this.scale;
        poseStack.scale(amount, amount, amount);
        super.scale(state, poseStack);
    }

    @Override
    public Identifier getTextureLocation(TFCAnimalRenderState state)
    {
        return state.texture != null ? state.texture : texture;
    }

    public static class Builder<T extends Mob, M extends EntityModel<? super TFCAnimalRenderState>>
    {
        private final EntityRendererProvider.Context ctx;
        private final Function<ModelPart, M> model;
        private final String name;

        private float shadow = 0.3f;
        private boolean flop;
        private float scale = 1f;
        private boolean hasBabyTexture;
        private boolean itemInMouth;
        @Nullable
        private Function<T, Identifier> textureGetter;

        public Builder(EntityRendererProvider.Context ctx, Function<ModelPart, M> model, String name)
        {
            this.ctx = ctx;
            this.model = model;
            this.name = name;
        }

        public Builder<T, M> flops()
        {
            this.flop = true;
            return this;
        }

        public Builder<T, M> shadow(float size)
        {
            this.shadow = size;
            return this;
        }

        public Builder<T, M> scale(float scale)
        {
            this.scale = scale;
            return this;
        }

        public Builder<T, M> hasBabyTexture()
        {
            this.hasBabyTexture = true;
            return this;
        }

        public Builder<T, M> mouthy()
        {
            this.itemInMouth = true;
            return this;
        }

        public Builder<T, M> texture(Function<T, Identifier> getter)
        {
            this.textureGetter = getter;
            return this;
        }

        public SimpleMobRenderer<T, M> build()
        {
            return new SimpleMobRenderer<>(ctx, model.apply(RenderHelpers.bakeSimple(ctx, name)), name, shadow, flop, scale, hasBabyTexture, itemInMouth, textureGetter);
        }
    }
}
