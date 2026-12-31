/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.item;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.mojang.serialization.MapCodec;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import net.dries007.tfc.common.component.TFCComponents;
import net.dries007.tfc.common.component.item.ItemComponent;
import net.dries007.tfc.common.items.PanItem;
import net.dries007.tfc.util.data.Deposit;

/**
 * Pan model renderer backed by pre-baked standalone stage models.
 * Keeps the original deposit-dependent stage sequence and first-person progress animation.
 */
public final class PanSpecialRenderer implements SpecialModelRenderer<Identifier>
{
    private static final Map<Identifier, StandaloneModelKey<BlockStateModelPart>> MODELS = new HashMap<>();

    private PanSpecialRenderer() {}

    public static void registerModel(ModelEvent.RegisterStandalone event, Identifier id)
    {
        final StandaloneModelKey<BlockStateModelPart> key = new StandaloneModelKey<>(id::toString);
        MODELS.put(id, key);
        event.register(key, SimpleUnbakedStandaloneModel.simpleModelWrapper(id));
    }

    @Override
    public @Nullable Identifier extractArgument(ItemStack stack)
    {
        final Deposit deposit = Deposit.get(stack.getOrDefault(TFCComponents.DEPOSIT, ItemComponent.EMPTY).stack());
        if (deposit == null)
        {
            return null;
        }

        final List<Identifier> stages = deposit.modelStages();
        if (stages.isEmpty())
        {
            return null;
        }

        int index = 0;
        final var player = Minecraft.getInstance().player;
        if (player != null && player.isUsingItem() && player.getUseItem().getItem() == stack.getItem())
        {
            final int useTicks = player.getTicksUsingItem();
            index = Math.clamp(Math.round((float) useTicks / PanItem.USE_TIME * stages.size()), 0, stages.size() - 1);
        }
        return stages.get(index);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output)
    {
        output.accept(new Vector3f(-0.5f, -0.5f, -0.5f));
        output.accept(new Vector3f(0.5f, 0.5f, 0.5f));
    }

    @Override
    public void submit(@Nullable Identifier modelId, com.mojang.blaze3d.vertex.PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor)
    {
        if (modelId == null)
        {
            return;
        }

        final StandaloneModelKey<BlockStateModelPart> key = MODELS.get(modelId);
        if (key == null)
        {
            return;
        }

        final BlockStateModelPart part = Minecraft.getInstance().getModelManager().getStandaloneModel(key);
        collector.submitBlockModel(poseStack, RenderTypes.solidMovingBlock(), List.of(part), BlockModelRenderState.EMPTY_TINTS, lightCoords, overlayCoords, outlineColor);
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<Identifier>
    {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<Identifier> bake(SpecialModelRenderer.BakingContext context)
        {
            return new PanSpecialRenderer();
        }

        @Override
        public MapCodec<? extends SpecialModelRenderer.Unbaked<Identifier>> type()
        {
            return MAP_CODEC;
        }
    }
}
