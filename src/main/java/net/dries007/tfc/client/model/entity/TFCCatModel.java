/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model.entity;

import net.minecraft.client.model.animal.feline.AdultCatModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * TFC's feline model uses the 26.4 cat render state.
 */
public class TFCCatModel extends AdultCatModel
{
    public TFCCatModel(ModelPart root)
    {
        super(root);
    }
}
