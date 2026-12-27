/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model;

import java.util.List;
import java.util.function.Function;

import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blocks.devices.IngotPileBlock;
import net.dries007.tfc.util.MetalItem;

public final class IngotPileBlockModel
{
    private IngotPileBlockModel() {}

    @Nullable
    public static BlockStateModelPart createPart(BlockState state, List<MetalItem> metals)
    {
        final int ingots = state.getValue(IngotPileBlock.COUNT);
        if (ingots <= 0 || metals.isEmpty()) return null;

        final Function<Identifier, TextureAtlasSprite> textureAtlas = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS);
        final BlockEntityModelBaker baker = new BlockEntityModelBaker();
        TextureAtlasSprite sprite = null;
        for (int i = 0; i < Math.min(ingots, metals.size()); i++)
        {
            final MetalItem metal = metals.get(i);
            sprite = textureAtlas.apply(metal.softTextureId());
            baker.setSprite(sprite);

            final int layer = (i + 8) / 8;
            final boolean oddLayer = (layer % 2) == 1;
            final float x = (i % 4) * 0.25f;
            final float y = (layer - 1) * 0.125f;
            final float z = i % 8 >= 4 ? 0.5f : 0f;

            baker.poseStack().pushPose();
            if (oddLayer)
            {
                baker.poseStack().translate(0.5f, 0f, 0.5f);
                baker.poseStack().mulPose(Axis.YP.rotationDegrees(90f));
                baker.poseStack().translate(-0.5f, 0f, -0.5f);
            }
            baker.poseStack().translate(x, y, z);

            final float scale = 0.0625f / 2f;
            final float minX = scale * 0.5f;
            final float minY = 0f;
            final float minZ = scale * 0.5f;
            final float maxX = scale * (minX + 7);
            final float maxY = scale * (minY + 4);
            final float maxZ = scale * (minZ + 15);

            RenderHelpers.renderTexturedTrapezoidalCuboid(
                baker.poseStack(), baker.buffer(), sprite, 0, 0,
                minX, maxX, minZ, maxZ,
                minX + scale, maxX - scale, minZ + scale, maxZ - scale,
                minY, maxY, 7, 4, 15, oddLayer
            );
            baker.poseStack().popPose();
        }
        return baker.finish(sprite);
    }
}
