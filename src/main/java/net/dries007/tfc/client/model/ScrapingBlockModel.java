/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;

import org.joml.Matrix4f;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.ScrapingBlockEntity;

public final class ScrapingBlockModel
{
    private ScrapingBlockModel() {}

    public static BlockStateModelPart createPart(ScrapingBlockEntity.ModelRenderData data)
    {
        final BlockEntityModelBaker baker = new BlockEntityModelBaker();
        final Identifier input = data.inputTexture();
        final Identifier output = data.outputTexture();
        if (input != null && output != null)
        {
            drawTiles(baker, input, data.positions(), 0, data.color1());
            drawTiles(baker, output, data.positions(), 1, data.color2());
        }
        final TextureAtlasSprite particle = output != null
            ? Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(output)
            : RenderHelpers.missingTexture();
        return baker.finish(particle);
    }

    private static void drawTiles(BlockEntityModelBaker baker, Identifier texture, short positions, int condition, int color)
    {
        final Matrix4f mat = baker.poseStack().last().pose();
        final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(texture);
        baker.setSprite(sprite);
        for (int xOffset = 0; xOffset < 4; xOffset++)
        {
            for (int zOffset = 0; zOffset < 4; zOffset++)
            {
                if (ScrapingBlockEntity.checkPosition(positions, xOffset, zOffset, condition))
                {
                    baker.buffer().addVertex(mat, xOffset / 4.0F, 0.01F, zOffset / 4.0F)
                        .setColor(color).setUv(sprite.getU(xOffset * 4f / 16f), sprite.getV(zOffset * 4f / 16f)).setNormal(0, 0, 1);
                    baker.buffer().addVertex(mat, xOffset / 4.0F, 0.01F, zOffset / 4.0F + 0.25F)
                        .setColor(color).setUv(sprite.getU(xOffset * 4f / 16f), sprite.getV((zOffset * 4f + 4f) / 16f)).setNormal(0, 0, 1);
                    baker.buffer().addVertex(mat, xOffset / 4.0F + 0.25F, 0.01F, zOffset / 4.0F + 0.25F)
                        .setColor(color).setUv(sprite.getU((xOffset * 4f + 4f) / 16f), sprite.getV((zOffset * 4f + 4f) / 16f)).setNormal(0, 0, 1);
                    baker.buffer().addVertex(mat, xOffset / 4.0F + 0.25F, 0.01F, zOffset / 4.0F)
                        .setColor(color).setUv(sprite.getU((xOffset * 4f + 4f) / 16f), sprite.getV(zOffset * 4f / 16f)).setNormal(0, 0, 1);
                }
            }
        }
    }
}
