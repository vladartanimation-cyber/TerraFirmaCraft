/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model.entity;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderType;

import net.dries007.tfc.client.render.blockentity.VaneBlockEntityRenderer.RenderState;

public class VaneModel extends Model<RenderState>
{
    private final ModelPart base;
    private final ModelPart staticParts;
    private final ModelPart spinny;

    public VaneModel(ModelPart root)
    {
        super(root, RenderType::entityCutoutNoCull);
        this.base = root.getChild("base");
        this.staticParts = root.getChild("static");
        this.spinny = root.getChild("spinny");
    }

    public static LayerDefinition createBodyLayer()
    {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        base.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(48, 58).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        PartDefinition staticParts = partdefinition.addOrReplaceChild("static", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        staticParts.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 1).addBox(0.0F, -7.0F, -8.0F, 1.0F, 7.0F, 16.0F, new CubeDeformation(0.0F))
            .texOffs(0, 33).addBox(-8.0F, -7.0F, 0.0F, 16.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        PartDefinition spinny = partdefinition.addOrReplaceChild("spinny", CubeListBuilder.create(), PartPose.offset(0.0F, 21.0F, 0.0F));
        spinny.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(0, 48).addBox(-8.0F, -18.0F, 0.0F, 16.0F, 15.0F, 1.0F, new CubeDeformation(0.0F))
            .texOffs(1, 0).addBox(0.0F, -18.0F, -1.0F, 1.0F, 15.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(RenderState state)
    {
        resetPose();
        base.visible = !state.attachedWindDevices;
        spinny.yRot = state.angle;
    }
}
