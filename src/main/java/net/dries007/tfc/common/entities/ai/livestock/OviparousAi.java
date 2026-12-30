/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.ai.livestock;

import java.util.List;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.EraseMemoryIf;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetAwayFrom;
import net.minecraft.world.entity.ai.behavior.Swim;

import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;

import net.dries007.tfc.common.entities.ai.SetLookTarget;
import net.dries007.tfc.common.entities.ai.TFCBrain;
import net.dries007.tfc.common.entities.ai.prey.AvoidPredatorAndRammersBehavior;
import net.dries007.tfc.common.entities.ai.prey.PreyAi;
import net.dries007.tfc.common.entities.livestock.OviparousAnimal;

/**
 * Brain activity provider for egg-laying animals. It extends the standard
 * livestock behavior set with nest-box sensing and egg laying.
 */
public class OviparousAi
{
    public static final ImmutableList<SensorType<? extends Sensor<? super OviparousAnimal>>> SENSOR_TYPES = ImmutableList.of(
        SensorType.NEAREST_LIVING_ENTITIES,
        SensorType.NEAREST_PLAYERS,
        SensorType.NEAREST_ITEMS,
        SensorType.NEAREST_ADULT,
        SensorType.HURT_BY,
        TFCBrain.TEMPTATION_SENSOR.get(),
        TFCBrain.NEST_BOX_SENSOR.get()
    );

    public static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
        MemoryModuleType.LOOK_TARGET,
        MemoryModuleType.NEAREST_LIVING_ENTITIES,
        MemoryModuleType.NEAREST_PLAYERS,
        MemoryModuleType.NEAREST_VISIBLE_PLAYER,
        MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER,
        MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS,
        MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM,
        MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
        MemoryModuleType.WALK_TARGET,
        MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
        MemoryModuleType.PATH,
        MemoryModuleType.ATE_RECENTLY,
        MemoryModuleType.BREED_TARGET,
        MemoryModuleType.TEMPTING_PLAYER,
        MemoryModuleType.NEAREST_VISIBLE_ADULT,
        MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,

        MemoryModuleType.AVOID_TARGET,
        MemoryModuleType.HURT_BY_ENTITY,
        MemoryModuleType.HURT_BY,
        MemoryModuleType.IS_PANICKING,
        TFCBrain.NEST_BOX_MEMORY.get()
    );

    public static Brain.Provider<OviparousAnimal> provider()
    {
        return Brain.provider(MEMORY_TYPES, SENSOR_TYPES, OviparousAi::createActivities);
    }

    private static List<ActivityData<OviparousAnimal>> createActivities(OviparousAnimal animal)
    {
        return ImmutableList.of(
            ActivityData.create(Activity.CORE, 0, ImmutableList.<BehaviorControl<? super OviparousAnimal>>of(
                new Swim(0.8F),
                new LookAtTargetSink(45, 90),
                new MoveToTargetSink(),
                new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS)
            )),
            ActivityData.create(Activity.IDLE, 0, ImmutableList.<BehaviorControl<? super OviparousAnimal>>of(
                SetLookTarget.create(Player.class, 6.0F, UniformInt.of(30, 60)),
                AvoidPredatorAndRammersBehavior.create(true),
                new LayEggBehavior(),
                new BreedBehavior<>(1.0F),
                new AnimalPanic<>(2.0F),
                new FollowTemptation(e -> e.isBaby() ? 1.5F : 1.25F),
                BabyFollowAdult.create(UniformInt.of(5, 16), 1.25F),
                LivestockAi.createIdleMovementBehaviors()
            )),
            ActivityData.create(Activity.AVOID, 10, ImmutableList.<BehaviorControl<? super OviparousAnimal>>of(
                SetWalkTargetAwayFrom.entity(MemoryModuleType.AVOID_TARGET, 1.3F, 15, false),
                LivestockAi.createIdleMovementBehaviors(),
                SetLookTarget.create(8.0F, UniformInt.of(30, 60)),
                EraseMemoryIf.create(PreyAi::wantsToStopFleeing, MemoryModuleType.AVOID_TARGET)
            ), MemoryModuleType.AVOID_TARGET)
        );
    }
}
