/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.item;

import java.util.function.Consumer;

import com.mojang.serialization.MapCodec;

import net.minecraft.client.model.object.projectile.TridentModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;


import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.client.render.entity.ThrownJavelinRenderer;

/**
 * Submits the TFC javelin mesh through the 26.4 item feature pipeline.
 * The texture is selected from the actual javelin item, matching thrown projectiles.
 */
public final class JavelinSpecialRenderer implements SpecialModelRenderer<ItemStack>
{
    private final TridentModel model;

    private JavelinSpecialRenderer(TridentModel model)
    {
        this.model = model;
    }

    @Override
    public ItemStack extractArgument(ItemStack stack)
    {
        return stack;
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output)
    {
        output.accept(new Vector3f(-0.5f, -0.5f, -0.5f));
        output.accept(new Vector3f(0.5f, 0.5f, 0.5f));
    }

    @Override
    public void submit(@Nullable ItemStack stack, com.mojang.blaze3d.vertex.PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor)
    {
        if (stack == null)
        {
            return;
        }

        final Identifier texture = ThrownJavelinRenderer.JAVELIN_TEXTURES.getOrDefault(stack.getItem(), ThrownJavelinRenderer.DEFAULT_TEXTURE);

        poseStack.pushPose();
        poseStack.scale(1f, -1f, -1f);
        final var renderType = hasFoil ? RenderTypes.itemCutoutGlint(texture) : model.renderType(texture);
        collector.submitModel(model, Unit.INSTANCE, poseStack, renderType, lightCoords, overlayCoords, -1, null, outlineColor);
        poseStack.popPose();
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<ItemStack>
    {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<ItemStack> bake(SpecialModelRenderer.BakingContext context)
        {
            return new JavelinSpecialRenderer(new TridentModel(context.entityModelSet().bakeLayer(RenderHelpers.layerId("javelin"))));
        }

        @Override
        public MapCodec<? extends SpecialModelRenderer.Unbaked<ItemStack>> type()
        {
            return MAP_CODEC;
        }
    }
}
