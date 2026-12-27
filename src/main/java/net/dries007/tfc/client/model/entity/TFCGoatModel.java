/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model.entity;

import net.minecraft.client.model.animal.goat.GoatModel;
import net.minecraft.client.model.QuadrupedModel;
import net.dries007.tfc.client.render.entity.TFCAnimalRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;


public class TFCGoatModel extends QuadrupedModel<TFCAnimalRenderState>
{
    public static LayerDefinition createBodyLayer()
    {
        return GoatModel.createBodyLayer();
    }

    public TFCGoatModel(ModelPart root)
    {
        super(root);
    }

    @Override
    public void setupAnim(TFCAnimalRenderState state)
    {
        super.setupAnim(state);
        this.head.getChild("left_horn").visible = !state.isBaby;
        this.head.getChild("right_horn").visible = !state.isBaby;
        final float hornYOffset = state.displayFemaleCharacteristics ? 2.0F : 0.0F;
        this.head.getChild("left_horn").y = hornYOffset;
        this.head.getChild("right_horn").y = hornYOffset;
    }
}

