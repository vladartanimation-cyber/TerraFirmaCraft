/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;

import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;

import net.dries007.tfc.client.RenderHelpers;

/** Builds immutable 26.4 block-state model parts from custom TFC geometry. */
public final class BlockEntityModelBaker
{
    private final QuadCollection.Builder quads = new QuadCollection.Builder();
    private final PoseStack poseStack = new PoseStack();
    private final BakingConsumer buffer = new BakingConsumer();

    public PoseStack poseStack()
    {
        return poseStack;
    }

    public VertexConsumer buffer()
    {
        return buffer;
    }

    public void setSprite(TextureAtlasSprite sprite)
    {
        buffer.setMaterial(new Material.Baked(sprite, false));
    }

    public BlockStateModelPart finish(TextureAtlasSprite particleSprite)
    {
        buffer.finish();
        final TextureAtlasSprite particle = particleSprite != null ? particleSprite : RenderHelpers.missingTexture();
        return new SimpleModelWrapper(quads.build(), true, new Material.Baked(particle, false));
    }

    private final class BakingConsumer extends QuadBakingVertexConsumer
    {
        private int vertexCount;
        private Material.Baked material;

        private void setMaterial(Material.Baked material)
        {
            this.material = material;
            super.setSprite(material);
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z)
        {
            if (vertexCount == 4)
            {
                quads.addUnculledFace(bakeQuad());
                vertexCount = 0;
            }
            // bakeQuad() clears the consumer's material; restore it for each new face.
            if (vertexCount == 0 && material != null)
            {
                super.setSprite(material);
            }
            vertexCount++;
            return super.addVertex(x, y, z);
        }

        private void finish()
        {
            if (vertexCount > 0)
            {
                quads.addUnculledFace(bakeQuad());
                vertexCount = 0;
            }
        }
    }
}
