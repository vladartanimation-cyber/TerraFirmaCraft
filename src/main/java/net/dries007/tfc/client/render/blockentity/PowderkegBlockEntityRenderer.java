/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.PowderkegBlockEntity;
import net.dries007.tfc.common.blocks.devices.PowderkegBlock;
import net.dries007.tfc.util.Helpers;

public class PowderkegBlockEntityRenderer implements BlockEntityRenderer<PowderkegBlockEntity, PowderkegBlockEntityRenderer.RenderState>
{
    private static final Identifier GUNPOWDER_TEXTURE = Helpers.identifier("block/powder/gunpowder");

    public PowderkegBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(PowderkegBlockEntity powderkeg, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(powderkeg, state, partialTick, cameraPosition, breakProgress);

        state.visible = !powderkeg.getBlockState().getValue(PowderkegBlock.SEALED);
        state.fillHeight = 0f;
        if (!state.visible)
        {
            return;
        }

        final var inventory = powderkeg.getInventory();
        int count = 0;
        int maxCount = 0;
        for (int slot = 0; slot < inventory.getSlots(); slot++)
        {
            final ItemStack stack = inventory.getStackInSlot(slot);
            count += stack.getCount();
            maxCount += stack.isEmpty() ? 64 : stack.getMaxStackSize();
        }

        if (count > 0)
        {
            state.fillHeight = Mth.clampedMap(count, 0, maxCount, 2f / 16f, 14f / 16f);
        }
        else
        {
            state.visible = false;
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, net.minecraft.client.renderer.state.level.CameraRenderState camera)
    {
        if (!state.visible)
        {
            return;
        }

        final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(GUNPOWDER_TEXTURE);
        collector.submitCustomGeometry(poseStack, RenderType.solid(), (pose, buffer) ->
            renderPowderFace(pose, buffer, sprite, state.lightCoords, state.fillHeight)
        );
    }

    private static void renderPowderFace(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int light, float height)
    {
        final float min = 2f / 16f;
        final float max = 14f / 16f;
        buffer.addVertex(pose, min, height, min).setColor(0xFFFFFFFF).setUv(sprite.getU(0f), sprite.getV(0f)).setOverlay(0).setLight(light).setNormal(pose, 0, 1, 0);
        buffer.addVertex(pose, min, height, max).setColor(0xFFFFFFFF).setUv(sprite.getU(0f), sprite.getV(1f)).setOverlay(0).setLight(light).setNormal(pose, 0, 1, 0);
        buffer.addVertex(pose, max, height, max).setColor(0xFFFFFFFF).setUv(sprite.getU(1f), sprite.getV(1f)).setOverlay(0).setLight(light).setNormal(pose, 0, 1, 0);
        buffer.addVertex(pose, max, height, min).setColor(0xFFFFFFFF).setUv(sprite.getU(1f), sprite.getV(0f)).setOverlay(0).setLight(light).setNormal(pose, 0, 1, 0);
    }

    public static class RenderState extends BlockEntityRenderState
    {
        public boolean visible;
        public float fillHeight;
    }
}
