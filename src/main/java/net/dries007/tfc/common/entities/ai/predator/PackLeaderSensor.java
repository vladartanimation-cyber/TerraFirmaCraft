/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.ai.predator;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import com.google.common.collect.ImmutableSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.phys.AABB;

import net.dries007.tfc.common.entities.ai.TFCBrain;

public class PackLeaderSensor extends Sensor<PackPredator>
{
    public PackLeaderSensor()
    {
        super(120);
    }

    @Override
    public Set<MemoryModuleType<?>> requires()
    {
        return ImmutableSet.of(TFCBrain.ALPHA.get());
    }

    @Override
    protected void doTick(ServerLevel level, PackPredator predator)
    {
        predator.getBrain().setMemory(TFCBrain.ALPHA.get(), findAlpha(predator));
    }

    /**
     * Performs a live lookup so leader recovery does not depend on a possibly
     * uninitialized or stale NEAREST_LIVING_ENTITIES memory after entity reload.
     */
    public static PackPredator findAlpha(PackPredator mob)
    {
        final AABB aabb = mob.getBoundingBox().inflate(32.0D, 32.0D, 32.0D);
        final List<LivingEntity> nearby = mob.level().getEntitiesOfClass(
            LivingEntity.class,
            aabb,
            entity -> entity.isAlive()
                && entity != mob
                && entity.getType().equals(mob.getType())
        );
        return findAlpha(mob, nearby);
    }

    /**
     * Selects one leader deterministically. All members that see the same adults
     * choose the same alpha, including when respect values are tied.
     */
    static boolean outranks(int candidateRespect, UUID candidateId, int currentRespect, UUID currentId)
    {
        return candidateRespect > currentRespect
            || (candidateRespect == currentRespect && candidateId.compareTo(currentId) < 0);
    }

    public static PackPredator findAlpha(PackPredator mob, Iterable<? extends LivingEntity> nearby)
    {
        PackPredator alpha = mob.isBaby() ? null : mob;
        for (LivingEntity entity : nearby)
        {
            if (entity instanceof PackPredator candidate
                && candidate != mob
                && candidate.isAlive()
                && !candidate.isBaby()
                && candidate.level() == mob.level()
                && candidate.getType().equals(mob.getType()))
            {
                if (alpha == null || outranks(candidate.getRespect(), candidate.getUUID(), alpha.getRespect(), alpha.getUUID()))
                {
                    alpha = candidate;
                }
            }
        }
        // An isolated juvenile has no adult leader yet; use itself until one is found.
        return alpha == null ? mob : alpha;
    }
}
