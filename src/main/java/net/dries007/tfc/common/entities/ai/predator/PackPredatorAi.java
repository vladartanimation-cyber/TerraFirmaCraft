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
                StartAttacking.create((level, mob) -> getDisturbedAttackTarget(mob)),
                PredatorBehaviors.findNewHome(),
                StrollToPoi.create(MemoryModuleType.HOME, 1.2F, 5, PredatorAi.MAX_WANDER_DISTANCE),
                PredatorBehaviors.startSleeping(),
                PredatorBehaviors.tickScheduleAndWake(),
                PredatorBehaviors.wakeFromDisturbance()
            )),
            ActivityData.create(Activity.FIGHT, 10, ImmutableList.of(
                PredatorBehaviors.becomePassiveIf(p -> p.getHealth() < 5f || isAlphaPassive(p), 200),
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

    public static Optional<? extends LivingEntity> getDisturbedAttackTarget(Predator predator)
    {
        return predator.getBrain().hasMemoryValue(TFCBrain.WAKEUP_TICKS.get())
            ? getAttackTarget(predator)
            : Optional.empty();
    }

    public static boolean isAlphaPassive(Predator predator)
    {
        final var alphaBrain = getAlpha(predator).getBrain();
        return alphaBrain.hasMemoryValue(MemoryModuleType.PACIFIED)
            || alphaBrain.hasMemoryValue(MemoryModuleType.HUNTED_RECENTLY);
    }

    public static Optional<? extends LivingEntity> getAttackTarget(Predator predator)
    {
        final PackPredator alpha = getAlpha(predator);
        final var brain = predator.getBrain();
        if (!canAcquireAttackTarget(
            predator.isBaby(),
            brain.hasMemoryValue(MemoryModuleType.PACIFIED),
            brain.hasMemoryValue(MemoryModuleType.HUNTED_RECENTLY),
            alpha != predator && isAlphaPassive(alpha)))
        {
            return Optional.empty();
        }
        final Optional<? extends LivingEntity> target = alpha == predator
            ? PredatorAi.getAttackTarget(predator)
            : alpha.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
        return target.filter(candidate ->
            candidate.isAlive()
                && candidate.getType() != predator.getType()
                && predator.canAttack(candidate)
        );
    }

    static boolean canAcquireAttackTarget(boolean baby, boolean pacified, boolean huntedRecently, boolean alphaPassive)
    {
        return !baby && !pacified && !huntedRecently && !alphaPassive;
    }

    static boolean canRetaliateAgainst(boolean sameEntityType, boolean targetIsAttackable)
    {
        return !sameEntityType && targetIsAttackable;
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
        // Do not rely on the periodically refreshed NEAREST_LIVING_ENTITIES memory
        // for an event-driven alert: it may be absent or stale on this exact tick.
        final var nearby = predator.level().getEntitiesOfClass(
            PackPredator.class,
            predator.getBoundingBox().inflate(16.0D),
            other -> other != predator && other.isAlive() && other.getType() == predator.getType()
        );
        for (PackPredator otherPredator : nearby)
        {
            if (otherPredator.isBaby())
            {
                // A pack alert may wake young members, but must not make them fight.
                otherPredator.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            }
            else if (target == null || canRetaliateAgainst(target.getType() == otherPredator.getType(), otherPredator.canAttack(target)))
            {
                if (target != null)
                {
                    otherPredator.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, target);
                }
                otherPredator.getBrain().eraseMemory(MemoryModuleType.HUNTED_RECENTLY);
                otherPredator.getBrain().eraseMemory(MemoryModuleType.PACIFIED);
                otherPredator.getBrain().setActiveActivityIfPossible(Activity.FIGHT);
            }
            otherPredator.setSleeping(false);
        }
    }

    public static PackPredator getAlpha(Predator predator)
    {
        final PackPredator mob = (PackPredator) predator;
        final var brain = mob.getBrain();
        final Optional<PackPredator> rememberedMemory = brain.getMemory(TFCBrain.ALPHA.get());

        if (rememberedMemory.isPresent())
        {
            final PackPredator remembered = rememberedMemory.get();
            // A self-reference is the expected fallback until the next leader-sensor update.
            if (remembered == mob)
            {
                return mob;
            }
            if (remembered != mob
                && remembered.isAlive()
                && !remembered.isBaby()
                && remembered.level() == mob.level()
                && remembered.getType().equals(mob.getType()))
            {
                return remembered;
            }
        }

        // ALPHA is transient and is absent after an entity reload. The same
        // recovery path also handles a remembered leader that died or became invalid.
        final var nearby = brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).orElse(ImmutableList.of());
        final PackPredator replacement = PackLeaderSensor.findAlpha(mob, nearby);
        brain.setMemory(TFCBrain.ALPHA.get(), replacement);
        return replacement;
    }
}
