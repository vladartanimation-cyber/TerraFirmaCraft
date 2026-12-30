/*
 * Licensed under the EUPL, Version 1.2.
 * You may not use this file except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.ai.predator;

import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PackLeaderSensorTest
{
    private static final UUID LOWER_ID = new UUID(0L, 1L);
    private static final UUID HIGHER_ID = new UUID(0L, 2L);

    @Test
    void higherRespectAlwaysWins()
    {
        assertTrue(PackLeaderSensor.outranks(8, HIGHER_ID, 7, LOWER_ID));
        assertFalse(PackLeaderSensor.outranks(7, LOWER_ID, 8, HIGHER_ID));
    }

    @Test
    void equalRespectUsesStableUuidTieBreak()
    {
        assertTrue(PackLeaderSensor.outranks(5, LOWER_ID, 5, HIGHER_ID));
        assertFalse(PackLeaderSensor.outranks(5, HIGHER_ID, 5, LOWER_ID));
    }

    @Test
    void equalPriorityDoesNotReplaceCurrentLeader()
    {
        assertFalse(PackLeaderSensor.outranks(5, LOWER_ID, 5, LOWER_ID));
    }

    @Test
    void respectOutranksUuid()
    {
        assertTrue(PackLeaderSensor.outranks(6, HIGHER_ID, 5, LOWER_ID));
    }
}
