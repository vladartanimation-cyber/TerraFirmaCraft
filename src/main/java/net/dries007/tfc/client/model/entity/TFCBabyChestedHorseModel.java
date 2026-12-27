/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model.entity;

import net.minecraft.client.model.animal.equine.BabyDonkeyModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.DonkeyRenderState;

/**
 * Baby variant of the TFC chested-equine model.
 */
public class TFCBabyChestedHorseModel extends BabyDonkeyModel
{
    private final ModelPart leftChest;
    private final ModelPart rightChest;
    private final boolean renderChest;

    public TFCBabyChestedHorseModel(ModelPart root, boolean renderChest)
    {
        super(root);
        this.leftChest = body.getChild("left_chest");
        this.rightChest = body.getChild("right_chest");
        this.renderChest = renderChest;
    }

    @Override
    public void setupAnim(DonkeyRenderState state)
    {
        super.setupAnim(state);
        leftChest.visible = renderChest && state.hasChest;
        rightChest.visible = renderChest && state.hasChest;
    }
}
