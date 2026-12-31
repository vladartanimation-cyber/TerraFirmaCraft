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
    @Test
    void partialRangeSettersAreIndependentOfCallOrder()
    {
        final var lowerBoundsFirst = new Fauna.Builder()
            .minTemperature(-15f).maxTemperature(24f)
            .minGroundwater(0.2f).maxGroundwater(0.9f)
            .minRainVariance(-0.7f).maxRainVariance(0.45f)
            .minForest(1).maxForest(3)
            .minElevation(-20).maxElevation(260)
            .build().climate();

        final var upperBoundsFirst = new Fauna.Builder()
            .maxTemperature(24f).minTemperature(-15f)
            .maxGroundwater(0.9f).minGroundwater(0.2f)
            .maxRainVariance(0.45f).minRainVariance(-0.7f)
            .maxForest(3).minForest(1)
            .maxElevation(260).minElevation(-20)
            .build().climate();

        assertEquals(-15f, lowerBoundsFirst.getMinTemp(), 0.0f);
        assertEquals(24f, lowerBoundsFirst.getMaxTemp(), 0.0f);
        assertEquals(0.2f, lowerBoundsFirst.getMinGroundwater(), 0.0f);
        assertEquals(0.9f, lowerBoundsFirst.getMaxGroundwater(), 0.0f);
        assertEquals(-0.7f, lowerBoundsFirst.getMinRainVariance(), 0.0f);
        assertEquals(0.45f, lowerBoundsFirst.getMaxRainVariance(), 0.0f);
        assertEquals(1, lowerBoundsFirst.getMinForest());
        assertEquals(3, lowerBoundsFirst.getMaxForest());
        assertEquals(-20, lowerBoundsFirst.getMinElevation());
        assertEquals(260, lowerBoundsFirst.getMaxElevation());

        assertEquals(lowerBoundsFirst.getMinTemp(), upperBoundsFirst.getMinTemp(), 0.0f);
        assertEquals(lowerBoundsFirst.getMaxTemp(), upperBoundsFirst.getMaxTemp(), 0.0f);
        assertEquals(lowerBoundsFirst.getMinGroundwater(), upperBoundsFirst.getMinGroundwater(), 0.0f);
        assertEquals(lowerBoundsFirst.getMaxGroundwater(), upperBoundsFirst.getMaxGroundwater(), 0.0f);
        assertEquals(lowerBoundsFirst.getMinRainVariance(), upperBoundsFirst.getMinRainVariance(), 0.0f);
        assertEquals(lowerBoundsFirst.getMaxRainVariance(), upperBoundsFirst.getMaxRainVariance(), 0.0f);
        assertEquals(lowerBoundsFirst.getMinForest(), upperBoundsFirst.getMinForest());
        assertEquals(lowerBoundsFirst.getMaxForest(), upperBoundsFirst.getMaxForest());
        assertEquals(lowerBoundsFirst.getMinElevation(), upperBoundsFirst.getMinElevation());
        assertEquals(lowerBoundsFirst.getMaxElevation(), upperBoundsFirst.getMaxElevation());
    }

    @Test
    void partialRainVarianceSettersPreserveAbsoluteMode()
    {
        final var climate = new Fauna.Builder()
            .rainVariance(-0.6f, 0.6f, true)
            .minRainVariance(-0.2f)
            .maxRainVariance(0.3f)
            .build()
            .climate();

        assertEquals(-0.2f, climate.getMinRainVariance(), 0.0f);
        assertEquals(0.3f, climate.getMaxRainVariance(), 0.0f);
        assertTrue(climate.isRainVarianceAbsolute());
    }

}
