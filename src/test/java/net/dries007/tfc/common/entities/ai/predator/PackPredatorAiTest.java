/*
 * Licensed under the EUPL, Version 1.2.
 * You may not use this file except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.ai.predator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PackPredatorAiTest
{
    @Test
    void activeAdultMayInheritAlphaTarget()
    {
        assertTrue(PackPredatorAi.canAcquireAttackTarget(false, false, false, false));
    }

    @Test
    void babiesNeverInheritAlphaTarget()
    {
        assertFalse(PackPredatorAi.canAcquireAttackTarget(true, false, false, false));
    }

    @Test
    void ownPacificationTakesPrecedenceOverAlpha()
    {
        assertFalse(PackPredatorAi.canAcquireAttackTarget(false, true, false, false));
    }

    @Test
    void ownHuntedRecentlyMemoryTakesPrecedenceOverAlpha()
    {
        assertFalse(PackPredatorAi.canAcquireAttackTarget(false, false, true, false));
    }

    @Test
    void passiveAlphaCannotKeepFollowersInCombat()
    {
        assertFalse(PackPredatorAi.canAcquireAttackTarget(false, false, false, true));
    }

    @Test
    void sameSpeciesCannotBecomePackRetaliationTarget()
    {
        assertFalse(PackPredatorAi.canRetaliateAgainst(true, true));
    }

    @Test
    void nonAttackableTargetCannotBecomePackRetaliationTarget()
    {
        assertFalse(PackPredatorAi.canRetaliateAgainst(false, false));
    }

    @Test
    void otherAttackableSpeciesCanBecomePackRetaliationTarget()
    {
        assertTrue(PackPredatorAi.canRetaliateAgainst(false, true));
    }

    @Test
    void alphaHuntedRecentlyBlocksFollowerTargetAcquisition()
    {
        assertFalse(PackPredatorAi.canAcquireAttackTarget(false, false, false, true));
    }

    @Test
    void environmentalDamageWakesSleepingPack()
    {
        assertTrue(PackPredatorAi.shouldWakePackWithoutValidLivingAttacker(true, true, false));
    }

    @Test
    void invalidLivingAttackerDoesNotTriggerSleepingPackAlert()
    {
        assertFalse(PackPredatorAi.shouldWakePackWithoutValidLivingAttacker(true, true, true));
    }

    @Test
    void rejectedDamageDoesNotTriggerSleepingPackAlert()
    {
        assertFalse(PackPredatorAi.shouldWakePackWithoutValidLivingAttacker(false, true, false));
    }
}
