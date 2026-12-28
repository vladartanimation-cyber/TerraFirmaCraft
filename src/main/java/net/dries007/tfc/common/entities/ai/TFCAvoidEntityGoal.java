/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.ai;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.player.Player;

import net.dries007.tfc.common.entities.misc.TFCFishingHook;
import net.dries007.tfc.util.Helpers;

public class TFCAvoidEntityGoal<T extends LivingEntity> extends AvoidEntityGoal<T>
{
    public TFCAvoidEntityGoal(PathfinderMob mob, Class<T> avoidClass, float dist, double farSpeed, double nearSpeed, TagKey<EntityType<?>> tag)
    {
        super(mob, avoidClass, dist, farSpeed, nearSpeed, entity -> EntitySelector.NO_SPECTATORS.test(entity) && Helpers.isEntity(entity, tag));
    }

    public TFCAvoidEntityGoal(PathfinderMob mob, Class<T> avoidClass, float dist, double farSpeed, double nearSpeed)
    {
        super(mob, avoidClass, dist, farSpeed, nearSpeed);
    }

    @Override
    public boolean canContinueToUse()
    {
        return super.canContinueToUse() && !isHooked();
    }

    @Override
    public boolean canUse()
    {
        if (!super.canUse() || toAvoid == null)
        {
            return false;
        }
        if ((toAvoid.isSteppingCarefully() || toAvoid.getDeltaMovement().length() < 0.01D) && !toAvoid.isInWater())
        {
            return false; // TFC: standing still or sneaking avoids fish.
        }
        return !isHooked();
    }

    private boolean isHooked()
    {
        return toAvoid != null && toAvoid instanceof Player player && player.fishing instanceof TFCFishingHook hook && hook.getHookedIn() == mob;
    }
}
