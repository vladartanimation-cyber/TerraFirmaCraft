/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.feature.coral;

import net.dries007.tfc.world.feature.TFCEmptyFeatureConfig;

/**
 * Compatibility alias retained for source compatibility.
 * Worldgen now uses the 26.4 vanilla coral feature record and the TFC coral-block placed feature.
 */
@Deprecated(forRemoval = true)
public class TFCCoralMushroomFeature extends TFCCoralBlockFeature
{
    public TFCCoralMushroomFeature(TFCEmptyFeatureConfig config)
    {
        super(config);
    }
}
