/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.ai.prey;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.world.entity.ai.ActivityData;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.EraseMemoryIf;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetAwayFrom;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;

import net.dries007.tfc.common.entities.ai.SetLookTarget;
import net.dries007.tfc.common.entities.prey.Prey;

public class PreyAi
{
    public static final int AVOID_RANGE = 20 * 20;

    private static final UniformInt RETREAT_DURATION = TimeUtil.rangeOfSeconds(7, 22);

    public static final ImmutableList<SensorType<? extends Sensor<? super Prey>>> SENSOR_TYPES = ImmutableList.of(
        SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS, SensorType.NEAREST_ADULT, SensorType.HURT_BY
    );

    public static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
        MemoryModuleType.LOOK_TARGET, MemoryModuleType.NEAREST_LIVING_ENTITIES, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryModuleType.NEAREST_PLAYERS,
        MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS, MemoryModuleType.WALK_TARGET,
        MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.PATH, MemoryModuleType.AVOID_TARGET, MemoryModuleType.NEAREST_VISIBLE_ADULT,
        MemoryModuleType.IS_PANICKING, MemoryModuleType.HURT_BY, MemoryModuleType.HURT_BY_ENTITY
    );

    public static Brain.Provider<Prey> provider()
    {
        return Brain.provider(MEMORY_TYPES, SENSOR_TYPES, PreyAi::createActivities);
    }

    private static List<ActivityData<Prey>> createActivities(Prey prey)
    {
        return ImmutableList.of(
            ActivityData.create(Activity.CORE, 0, ImmutableList.<BehaviorControl<? super Prey>>of(
                new Swim(0.7F),
                new AnimalPanic<>(2.0F),
                new LookAtTargetSink(45, 90),
                new MoveToTargetSink()
            )),
            ActivityData.create(Activity.IDLE, 0, ImmutableList.<BehaviorControl<? super Prey>>of(
                SetLookTarget.create(Player.class, 6.0F, UniformInt.of(30, 60)),
                AvoidPredatorAndRammersBehavior.create(false),
                BabyFollowAdult.create(UniformInt.of(5, 16), 1.25F),
                createIdleMovementBehaviors()
            )),
            ActivityData.create(Activity.AVOID, 10, ImmutableList.<BehaviorControl<? super Prey>>of(
                SetWalkTargetAwayFrom.entity(MemoryModuleType.AVOID_TARGET, 1.1F, 15, false),
                createIdleMovementBehaviors(),
                SetLookTarget.create(8.0F, UniformInt.of(30, 60)),
                EraseMemoryIf.create(PreyAi::wantsToStopFleeing, MemoryModuleType.AVOID_TARGET)
            ), MemoryModuleType.AVOID_TARGET)
        );
    }

    public static RunOne<Prey> createIdleMovementBehaviors()
    {
        return new RunOne<>(
            ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT),
            ImmutableList.of(
                // Chooses one of these behaviors to run. Notice that all three of these are basically the fallback walking around behaviors, and it doesn't make sense to check them all every time
                Pair.of(RandomStroll.stroll(1.0F), 1), // picks a random place to walk to
                Pair.of(SetWalkTargetFromLookTarget.create(1.0F, 3), 1), // walk to what it is looking at
                Pair.of(new DoNothing(30, 60), 1) // do nothing for a certain period of time
            )
        );
    }

    public static void updateActivity(Prey prey)
    {
        prey.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.AVOID, Activity.IDLE));
    }

    public static Optional<LivingEntity> getAvoidTarget(LivingEntity prey)
    {
        return prey.getBrain().hasMemoryValue(MemoryModuleType.AVOID_TARGET) ? prey.getBrain().getMemory(MemoryModuleType.AVOID_TARGET) : Optional.empty();
    }

    public static void wasHurtBy(LivingEntity prey, LivingEntity attacker)
    {
        Brain<?> brain = prey.getBrain();
        getAvoidTarget(prey).ifPresent(avoid -> {
            if (avoid.getType() != attacker.getType())
            {
                brain.eraseMemory(MemoryModuleType.AVOID_TARGET);
                brain.setMemoryWithExpiry(MemoryModuleType.AVOID_TARGET, attacker, RETREAT_DURATION.sample(prey.getRandom()));
                broadcastAvoidTarget(prey, attacker);
            }
        });
    }

    public static void broadcastAvoidTarget(LivingEntity prey, LivingEntity attacker)
    {
        Brain<?> brain = prey.getBrain();
        brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).ifPresent(entities -> {
            entities.findAll(e -> e.getType() == prey.getType()).forEach(friend -> {
                LivingEntity closest = BehaviorUtils.getNearestTarget(friend, friend.getBrain().getMemory(MemoryModuleType.AVOID_TARGET), attacker);
                setAvoidTarget(friend, closest);
            });
        });
    }

    public static void setAvoidTarget(LivingEntity prey, LivingEntity attacker)
    {
        Brain<?> brain = prey.getBrain();
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        brain.eraseMemory(MemoryModuleType.LOOK_TARGET);
        brain.setMemoryWithExpiry(MemoryModuleType.AVOID_TARGET, attacker, RETREAT_DURATION.sample(prey.getRandom()));
    }

    public static boolean wantsToStopFleeing(LivingEntity prey)
    {
        final Brain<?> brain = prey.getBrain();
        return !brain.hasMemoryValue(MemoryModuleType.AVOID_TARGET) || brain.getMemory(MemoryModuleType.AVOID_TARGET).get().distanceToSqr(prey) > AVOID_RANGE;
    }
}
