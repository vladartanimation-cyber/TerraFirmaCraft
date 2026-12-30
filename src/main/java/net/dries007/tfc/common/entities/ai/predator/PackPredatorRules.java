/*
 * Licensed under the EUPL, Version 1.2.
 * You may not use this file except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.ai.predator;

import java.util.UUID;

/**
 * Pure decision rules for pack behavior.
 *
 * Kept independent of Minecraft and NeoForge registries so the rules can be
 * verified by ordinary JUnit tests without bootstrapping the mod runtime.
 */
final class PackPredatorRules
{
    private PackPredatorRules() {}

    static boolean outranks(int candidateRespect, UUID candidateId, int currentRespect, UUID currentId)
    {
        return candidateRespect > currentRespect
            || (candidateRespect == currentRespect && candidateId.compareTo(currentId) < 0);
    }

    static boolean isRememberedAlphaValid(boolean isSelf, boolean alive, boolean baby, boolean sameWorld, boolean sameEntityType)
    {
        return isSelf || (alive && !baby && sameWorld && sameEntityType);
    }

    static boolean isEligibleLeaderCandidate(boolean isSelf, boolean alive, boolean baby, boolean sameWorld, boolean sameEntityType)
    {
        return !isSelf && alive && !baby && sameWorld && sameEntityType;
    }

    static boolean isAlphaPassive(boolean pacified, boolean huntedRecently)
    {
        return pacified || huntedRecently;
    }

    static boolean canAcquireAttackTarget(boolean baby, boolean pacified, boolean huntedRecently, boolean alphaPassive)
    {
        return !baby && !pacified && !huntedRecently && !alphaPassive;
    }

    static boolean canRetaliateAgainst(boolean sameEntityType, boolean targetIsAttackable)
    {
        return !sameEntityType && targetIsAttackable;
    }

    static boolean shouldWakePackWithoutValidLivingAttacker(boolean hurt, boolean wasSleeping, boolean hasLivingAttacker)
    {
        return hurt && wasSleeping && !hasLivingAttacker;
    }
}
