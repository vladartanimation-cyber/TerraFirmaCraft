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
        assertTrue(PackPredatorRules.canAcquireAttackTarget(false, false, false, false));
    }

    @Test
    void babiesNeverInheritAlphaTarget()
    {
        assertFalse(PackPredatorRules.canAcquireAttackTarget(true, false, false, false));
    }

    @Test
    void ownPacificationTakesPrecedenceOverAlpha()
    {
        assertFalse(PackPredatorRules.canAcquireAttackTarget(false, true, false, false));
    }

    @Test
    void ownHuntedRecentlyMemoryTakesPrecedenceOverAlpha()
    {
        assertFalse(PackPredatorRules.canAcquireAttackTarget(false, false, true, false));
    }

    @Test
    void pacifiedAlphaIsPassive()
    {
        assertTrue(PackPredatorRules.isAlphaPassive(true, false));
    }

    @Test
    void alphaWithHuntedRecentlyMemoryIsPassive()
    {
        assertTrue(PackPredatorRules.isAlphaPassive(false, true));
    }

    @Test
    void activeAlphaIsNotPassive()
    {
        assertFalse(PackPredatorRules.isAlphaPassive(false, false));
    }

    @Test
    void passiveAlphaCannotKeepFollowersInCombat()
    {
        assertFalse(PackPredatorRules.canAcquireAttackTarget(false, false, false, true));
    }

    @Test
    void sameSpeciesCannotBecomePackRetaliationTarget()
    {
        assertFalse(PackPredatorRules.canRetaliateAgainst(true, true));
    }

    @Test
    void nonAttackableTargetCannotBecomePackRetaliationTarget()
    {
        assertFalse(PackPredatorRules.canRetaliateAgainst(false, false));
    }

    @Test
    void otherAttackableSpeciesCanBecomePackRetaliationTarget()
    {
        assertTrue(PackPredatorRules.canRetaliateAgainst(false, true));
    }

    @Test
    void environmentalDamageWakesSleepingPack()
    {
        assertTrue(PackPredatorRules.shouldWakePackWithoutValidLivingAttacker(true, true, false));
    }

    @Test
    void invalidLivingAttackerDoesNotTriggerSleepingPackAlert()
    {
        assertFalse(PackPredatorRules.shouldWakePackWithoutValidLivingAttacker(true, true, true));
    }

    @Test
    void rejectedDamageDoesNotTriggerSleepingPackAlert()
    {
        assertFalse(PackPredatorRules.shouldWakePackWithoutValidLivingAttacker(false, true, false));
    }

    @Test
    void selfReferenceIsValidFallbackEvenForBaby()
    {
        assertTrue(PackPredatorRules.isRememberedAlphaValid(true, true, true, true, true));
    }

    @Test
    void livingAdultSameWorldSameSpeciesIsValidRememberedAlpha()
    {
        assertTrue(PackPredatorRules.isRememberedAlphaValid(false, true, false, true, true));
    }

    @Test
    void deadRememberedAlphaIsInvalid()
    {
        assertFalse(PackPredatorRules.isRememberedAlphaValid(false, false, false, true, true));
    }

    @Test
    void babyRememberedAlphaIsInvalidForAnotherMember()
    {
        assertFalse(PackPredatorRules.isRememberedAlphaValid(false, true, true, true, true));
    }

    @Test
    void rememberedAlphaFromAnotherWorldIsInvalid()
    {
        assertFalse(PackPredatorRules.isRememberedAlphaValid(false, true, false, false, true));
    }

    @Test
    void rememberedAlphaOfAnotherSpeciesIsInvalid()
    {
        assertFalse(PackPredatorRules.isRememberedAlphaValid(false, true, false, true, false));
    }
}
