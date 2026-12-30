/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.ai.prey;

import java.util.List;

import com.google.common.collect.ImmutableList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.EraseMemoryIf;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetAwayFrom;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;

import net.dries007.tfc.common.entities.ai.SetLookTarget;
import net.dries007.tfc.common.entities.ai.TFCBrain;
import net.dries007.tfc.common.entities.ai.prey.AvoidPredatorAndRammersBehavior;
import net.dries007.tfc.common.entities.prey.Pest;

public class PestAi
{
    public static final ImmutableList<SensorType<? extends Sensor<? super Pest>>> SENSOR_TYPES = ImmutableList.of(
        SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS, SensorType.NEAREST_ADULT, SensorType.HURT_BY
    );

    public static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
        MemoryModuleType.LOOK_TARGET, MemoryModuleType.NEAREST_LIVING_ENTITIES, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryModuleType.NEAREST_PLAYERS,
        MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS,
        MemoryModuleType.WALK_TARGET, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.PATH,
        MemoryModuleType.AVOID_TARGET, MemoryModuleType.NEAREST_VISIBLE_ADULT, TFCBrain.SMELLY_POS.get(),
        MemoryModuleType.IS_PANICKING, MemoryModuleType.HURT_BY, MemoryModuleType.HURT_BY_ENTITY
    );

    public static Brain.Provider<Pest> provider()
    {
        return Brain.provider(MEMORY_TYPES, SENSOR_TYPES, PestAi::createActivities);
    }

    private static List<ActivityData<Pest>> createActivities(Pest pest)
    {
        return ImmutableList.of(
            ActivityData.create(Activity.CORE, 0, ImmutableList.<BehaviorControl<? super Pest>>of(
                new Swim(0.7F),
                new AnimalPanic<>(2.0F),
                new LookAtTargetSink(45, 90),
                new MoveToTargetSink()
            )),
            ActivityData.create(Activity.IDLE, 0, ImmutableList.<BehaviorControl<? super Pest>>of(
                SetLookTarget.create(Player.class, 6.0F, UniformInt.of(30, 60)),
                AvoidPredatorAndRammersBehavior.create(false),
                new PestFeastBehavior(TFCBrain.SMELLY_POS.get(), false),
                BabyFollowAdult.create(UniformInt.of(5, 16), 1.25F),
                PreyAi.createIdleMovementBehaviors()
            )),
            ActivityData.create(Activity.AVOID, 10, ImmutableList.<BehaviorControl<? super Pest>>of(
                SetWalkTargetAwayFrom.entity(MemoryModuleType.AVOID_TARGET, 1.1F, 15, false),
                PreyAi.createIdleMovementBehaviors(),
                SetLookTarget.create(8.0F, UniformInt.of(30, 60)),
                EraseMemoryIf.create(PreyAi::wantsToStopFleeing, MemoryModuleType.AVOID_TARGET)
            ), MemoryModuleType.AVOID_TARGET)
        );
    }

    public static void setSmelledPos(Pest pest, BlockPos pos)
    {
        pest.getBrain().setMemory(TFCBrain.SMELLY_POS.get(), GlobalPos.of(pest.level().dimension(), pos));
    }

    public static void updateActivity(Pest pest)
    {
        pest.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.AVOID, Activity.IDLE));
    }
}
