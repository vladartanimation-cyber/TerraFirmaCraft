/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.ai.predator;

import java.util.List;
import java.util.Collection;
import java.util.Optional;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import net.minecraft.util.Util;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetAwayFrom;
import net.minecraft.world.entity.ai.behavior.StrollToPoi;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;

import net.dries007.tfc.common.entities.ai.SetLookTarget;

import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.entities.ai.TFCBrain;
import net.dries007.tfc.common.entities.ai.pet.MoveToTargetSinkIfNotSleeping;
import net.dries007.tfc.common.entities.predator.Predator;

public class PackPredatorAi
{
    public static final ImmutableList<SensorType<? extends Sensor<? super PackPredator>>> SENSOR_TYPES = Util.make(() -> {
        List<SensorType<? extends Sensor<? super PackPredator>>> list = Lists.newArrayList(PredatorAi.SENSOR_TYPES);
        list.add(TFCBrain.PACK_LEADER_SENSOR.get());
        list.add(TFCBrain.TEMPTATION_SENSOR.get());
        return ImmutableList.copyOf(list);
    });

    public static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = Util.make(() -> {
        List<MemoryModuleType<?>> list = Lists.newArrayList(PredatorAi.MEMORY_TYPES);
        list.add(TFCBrain.ALPHA.get());
        list.add(MemoryModuleType.TEMPTING_PLAYER);
        list.add(MemoryModuleType.IS_PANICKING);
        list.add(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS);
        return ImmutableList.copyOf(list);
    });

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Brain.Provider<Predator> provider()
    {
        // This provider is installed only on PackPredator instances. Its additional sensor is subtype-specific.
        return Brain.provider(MEMORY_TYPES, (Collection) SENSOR_TYPES, PackPredatorAi::createActivities);
    }

    private static List<ActivityData<Predator>> createActivities(Predator predator)
    {
        return ImmutableList.of(
            ActivityData.create(Activity.CORE, 0, ImmutableList.of(
                new AggressiveSwim(0.8F),
                new LookAtTargetSink(45, 90),
                new MoveToTargetSinkIfNotSleeping(),
                new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS)
            )),
            ActivityData.create(TFCBrain.HUNT.get(), 10, ImmutableList.of(
                PredatorBehaviors.becomePassiveIf(p -> p.getHealth() < 5f || isAlphaPassive(p), 200),
                PredatorBehaviors.becomePassiveIf(p -> p.getBrain().hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER), 400),
                StartAttacking.create((level, mob) -> getAttackTarget(mob)),
                SetLookTarget.create(8.0F, UniformInt.of(30, 60)),
                PredatorBehaviors.findNewHome(),
                PredatorBehaviors.listenToAlpha(),
                new FollowTemptation(e -> e.isBaby() ? 1.5f : 1.2f),
                BabyFollowAdult.create(UniformInt.of(5, 16), 1.25F),
                PredatorAi.createIdleMovementBehaviors(),
                PredatorBehaviors.tickScheduleAndWake()
            )),
            ActivityData.create(Activity.AVOID, 10, ImmutableList.of(
                BehaviorBuilder.triggerIf(PredatorAi::hasNearbyAttacker, SetWalkTargetAwayFrom.entity(MemoryModuleType.HURT_BY_ENTITY, 1.2f, 16, true)),
                StrollToPoi.create(MemoryModuleType.HOME, 1.2f, 5, PredatorAi.MAX_WANDER_DISTANCE),
                PredatorAi.createIdleMovementBehaviors()
            ), MemoryModuleType.PACIFIED),
            ActivityData.create(Activity.REST, 10, ImmutableList.of(
                StartAttacking.create((level, mob) -> PredatorAi.getDisturbedAttackTarget(mob)),
                PredatorBehaviors.findNewHome(),
                StrollToPoi.create(MemoryModuleType.HOME, 1.2F, 5, PredatorAi.MAX_WANDER_DISTANCE),
                PredatorBehaviors.startSleeping(),
                PredatorBehaviors.tickScheduleAndWake(),
                PredatorBehaviors.wakeFromDisturbance()
            )),
            ActivityData.create(Activity.FIGHT, 10, ImmutableList.of(
                PredatorBehaviors.becomePassiveIf(p -> p.getHealth() < 5f, 200),
                SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.15F),
                MeleeAttack.create(40),
                PredatorBehaviors.stopAttackingIfTooFarFromHome()
            ), MemoryModuleType.ATTACK_TARGET)
        );
    }

    public static Brain<Predator> makeBrain(Predator predator, Brain.Packed packedBrain)
    {
        Brain<Predator> brain = provider().makeBrain(predator, packedBrain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(TFCBrain.HUNT.get());
        brain.setActiveActivityIfPossible(TFCBrain.HUNT.get());
        PredatorAi.updateDayNightActivity(predator);
        return brain;
    }

    /**
     * Updates the pack predator's own activity set. The regular Predator updater
     * falls back to HUNT and would therefore overwrite the REST activity selected
     * by the day/night schedule on every server AI tick.
     */
    public static void updateActivity(PackPredator predator)
    {
        Brain<Predator> brain = predator.getBrain();
        if (brain.hasMemoryValue(MemoryModuleType.PACIFIED) || brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET))
        {
            brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.AVOID, Activity.FIGHT));
        }
        else
        {
            PredatorAi.updateDayNightActivity(predator);
        }
        predator.setAggressive(brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET));
    }

    public static boolean isAlphaPassive(Predator predator)
    {
        return getAlpha(predator).getBrain().getMemory(MemoryModuleType.PACIFIED).orElse(false);
    }

    public static Optional<? extends LivingEntity> getAttackTarget(Predator predator)
    {
        return isAlpha(predator) ? PredatorAi.getAttackTarget(predator) : getMemoryFromAlpha(predator, MemoryModuleType.ATTACK_TARGET);
    }

    public static <T> Optional<T> getMemoryFromAlpha(Predator predator, MemoryModuleType<T> memory)
    {
        return getAlpha(predator).getBrain().getMemory(memory);
    }

    public static boolean isNotAlpha(Predator predator)
    {
        return !getAlpha(predator).equals(predator);
    }

    public static boolean isAlpha(Predator predator)
    {
        return getAlpha(predator).equals(predator);
    }

    public static void alertOthers(PackPredator predator, @Nullable LivingEntity target)
    {
        predator.getBrain().getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).ifPresent(list -> {
            list.forEach(entity -> {
                if (entity instanceof PackPredator otherPredator && otherPredator.getType() == predator.getType())
                {
                    if (target != null)
                    {
                        otherPredator.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, target);
                    }
                    otherPredator.getBrain().eraseMemory(MemoryModuleType.HUNTED_RECENTLY);
                    otherPredator.getBrain().eraseMemory(MemoryModuleType.PACIFIED);
                    otherPredator.getBrain().setActiveActivityIfPossible(Activity.FIGHT);
                    otherPredator.setSleeping(false);
                }
            });
        });
    }

    public static PackPredator getAlpha(Predator predator)
    {
        return predator.getBrain().getMemory(TFCBrain.ALPHA.get()).orElse((PackPredator) predator);
    }
}
