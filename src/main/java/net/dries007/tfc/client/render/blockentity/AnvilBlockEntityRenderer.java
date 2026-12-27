/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.AnvilBlockEntity;

public class AnvilBlockEntityRenderer implements BlockEntityRenderer<AnvilBlockEntity, AnvilBlockEntityRenderer.RenderState>
{
    private final ItemModelResolver itemModelResolver;

    public AnvilBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(AnvilBlockEntity anvil, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(anvil, state, partialTick, cameraPosition, breakProgress);

        final var blockState = anvil.getBlockState();
        state.rotation = blockState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
            ? blockState.getValue(BlockStateProperties.HORIZONTAL_FACING).get2DDataValue()
            : 0;
        state.yOffset = anvil.getTier() == 0 ? 0.875f : 0.6875f;

        final AnvilBlockEntity.AnvilInventory inventory = anvil.getInventory();
        final ItemStack hammer = inventory.getStackInSlot(AnvilBlockEntity.SLOT_HAMMER);
        final ItemStack input1 = inventory.getStackInSlot(AnvilBlockEntity.SLOT_INPUT_MAIN);
        final ItemStack input2 = inventory.getStackInSlot(AnvilBlockEntity.SLOT_INPUT_SECOND);
        final ItemStack catalyst = inventory.getStackInSlot(AnvilBlockEntity.SLOT_CATALYST);

        updateItem(state.hammer, hammer, anvil);
        updateItem(state.input1, input1, anvil);
        updateItem(state.input2, input2, anvil);
        updateItem(state.catalyst, catalyst, anvil);

        state.input1Light = input1.isEmpty() ? state.lightCoords : RenderHelpers.getHeatedBrightness(input1, state.lightCoords);
        state.input2Light = input2.isEmpty() ? state.lightCoords : RenderHelpers.getHeatedBrightness(input2, state.lightCoords);
    }

    private void updateItem(ItemStackRenderState output, ItemStack stack, AnvilBlockEntity anvil)
    {
        output.clear();
        if (!stack.isEmpty())
        {
            itemModelResolver.updateForTopItem(output, stack, ItemDisplayContext.FIXED, anvil.getLevel(), null, 0);
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        poseStack.pushPose();
        poseStack.translate(0.5, 0.003125D + state.yOffset, 0.5);
        poseStack.scale(0.3f, 0.3f, 0.3f);
        poseStack.mulPose(Axis.XP.rotationDegrees(90f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(90f * state.rotation + 270f));
        poseStack.translate(-0.4f, 0, 0);

        submitItem(state.hammer, poseStack, collector, state.lightCoords);
        poseStack.translate(1.15f, 0, 0);
        submitItem(state.input1, poseStack, collector, state.input1Light);

        poseStack.translate(0.4f, 0, -0.05f);
        submitItem(state.input2, poseStack, collector, state.input2Light);

        if (!state.catalyst.isEmpty())
        {
            poseStack.pushPose();
            poseStack.translate(-0.9f, -0.25f, 0.05f);
            poseStack.scale(0.6f, 0.6f, 0.6f);
            submitItem(state.catalyst, poseStack, collector, state.lightCoords);
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private static void submitItem(ItemStackRenderState item, PoseStack poseStack, SubmitNodeCollector collector, int light)
    {
        if (!item.isEmpty())
        {
            item.submit(poseStack, collector, light, 0, 0);
        }
    }

    public static class RenderState extends BlockEntityRenderState
    {
        public final ItemStackRenderState hammer = new ItemStackRenderState();
        public final ItemStackRenderState input1 = new ItemStackRenderState();
        public final ItemStackRenderState input2 = new ItemStackRenderState();
        public final ItemStackRenderState catalyst = new ItemStackRenderState();
        public int rotation;
        public int input1Light;
        public int input2Light;
        public float yOffset;
    }
}
