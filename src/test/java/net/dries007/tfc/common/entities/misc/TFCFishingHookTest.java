/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.misc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TFCFishingHookTest
{
    @Test
    public void verticalPullBoostIsSymmetric()
    {
        for (double dx : new double[] {-4.9D, 4.9D})
        {
            for (double dz : new double[] {-4.9D, 4.9D})
            {
                assertTrue(TFCFishingHook.shouldBoostVerticalPull(dx, 0.1D, dz));
            }
        }
    }

    @Test
    public void verticalPullBoostKeepsItsOriginalDistanceAndHeightLimits()
    {
        assertFalse(TFCFishingHook.shouldBoostVerticalPull(-5.0D, 1.0D, 0.0D));
        assertFalse(TFCFishingHook.shouldBoostVerticalPull(5.0D, 1.0D, 0.0D));
        assertFalse(TFCFishingHook.shouldBoostVerticalPull(0.0D, 1.0D, -5.0D));
        assertFalse(TFCFishingHook.shouldBoostVerticalPull(0.0D, 1.0D, 5.0D));
        assertFalse(TFCFishingHook.shouldBoostVerticalPull(0.0D, 0.0D, 0.0D));
        assertFalse(TFCFishingHook.shouldBoostVerticalPull(0.0D, -0.1D, 0.0D));
    }
}
