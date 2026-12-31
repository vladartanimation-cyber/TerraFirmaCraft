/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.util.Helpers;

public class TFCBellBlockEntityRenderer implements BlockEntityRenderer<BellBlockEntity, TFCBellBlockEntityRenderer.RenderState>
{
    public static final Map<Block, net.minecraft.resources.Identifier> TEXTURES = RenderHelpers.mapOf(map -> {
        map.accept(TFCBlocks.BRASS_BELL, Helpers.identifier("entity/bell/brass"));
        map.accept(TFCBlocks.BRONZE_BELL, Helpers.identifier("entity/bell/bronze"));
    });

    private final BellModel model;

    public TFCBellBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.model = new BellModel(context.bakeLayer(ModelLayers.BELL).getChild("bell_body"));
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(BellBlockEntity bell, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderState.extractBase(bell, state, breakProgress);
        final var texture = TEXTURES.get(bell.getBlockState().getBlock());
        state.sprite = texture == null ? null : RenderHelpers.blockTexture(texture);

        final float ticks = bell.ticks + partialTick;
        state.xRot = 0F;
        state.zRot = 0F;
        if (bell.shaking)
        {
            final float swing = Mth.sin(ticks / Mth.PI) / (4.0F + ticks / 3.0F);
            if (bell.clickDirection == Direction.NORTH)
            {
                state.xRot = -swing;
            }
            else if (bell.clickDirection == Direction.SOUTH)
            {
                state.xRot = swing;
            }
            else if (bell.clickDirection == Direction.EAST)
            {
                state.zRot = -swing;
            }
            else if (bell.clickDirection == Direction.WEST)
            {
                state.zRot = swing;
            }
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (state.sprite == null)
        {
            return;
        }

        model.setupAnim(state);
        collector.submitModel(
            model,
            state,
            poseStack,
            RenderTypes.entitySolid(RenderHelpers.BLOCKS_ATLAS),
            state.lightCoords,
            0,
            0xFFFFFFFF,
            state.sprite,
            0
        );
    }

    private static class BellModel extends Model<RenderState>
    {
        private final ModelPart bellBody;

        private BellModel(ModelPart root)
        {
            super(root, RenderTypes::entitySolid);
            this.bellBody = root;
        }

        @Override
        public void setupAnim(RenderState state)
        {
            resetPose();
            bellBody.xRot = state.xRot;
            bellBody.zRot = state.zRot;
        }
    }

    public static class RenderState extends BlockEntityRenderState
    {
        @Nullable public TextureAtlasSprite sprite;
        public float xRot;
        public float zRot;
    }
}
