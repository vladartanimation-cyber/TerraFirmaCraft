/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FaunaBuilderTest
{
    @Test
    void groundwaterAndRainVarianceRangesRemainIndependent()
    {
        final var climate = new Fauna.Builder()
            .groundwater(0.2F, 0.8F)
            .rainVariance(-0.4F, 0.6F, true)
            .build()
            .climate();

        assertEquals(0.2F, climate.getMinGroundwater(), 0.0F);
        assertEquals(0.8F, climate.getMaxGroundwater(), 0.0F);
        assertEquals(-0.4F, climate.getMinRainVariance(), 0.0F);
        assertEquals(0.6F, climate.getMaxRainVariance(), 0.0F);
        assertTrue(climate.isRainVarianceAbsolute());
    }

    @Test
    void settingGroundwaterAfterRainVarianceDoesNotOverwriteRainVariance()
    {
        final var climate = new Fauna.Builder()
            .rainVariance(-0.25F, 0.5F, false)
            .groundwater(0.1F, 0.9F)
            .build()
            .climate();

        assertEquals(0.1F, climate.getMinGroundwater(), 0.0F);
        assertEquals(0.9F, climate.getMaxGroundwater(), 0.0F);
        assertEquals(-0.25F, climate.getMinRainVariance(), 0.0F);
        assertEquals(0.5F, climate.getMaxRainVariance(), 0.0F);
    }
}
