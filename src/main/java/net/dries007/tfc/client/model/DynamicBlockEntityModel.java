/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model;

import java.util.List;

import com.mojang.serialization.MapCodec;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.IngotPileBlockEntity;
import net.dries007.tfc.common.blockentities.ScrapingBlockEntity;
import net.dries007.tfc.common.blocks.devices.DoubleIngotPileBlock;
import net.dries007.tfc.common.blocks.devices.IngotPileBlock;
import net.dries007.tfc.common.blocks.devices.ScrapingBlock;
import net.dries007.tfc.util.MetalItem;

/** Dispatches TFC's dynamic block-entity models using immutable model data. */
public enum DynamicBlockEntityModel implements DynamicBlockStateModel
{
    INSTANCE;

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random)
    {
        if (state.getBlock() instanceof DoubleIngotPileBlock || state.getBlock() instanceof IngotPileBlock)
        {
            final List<MetalItem> metals = level.getModelData(pos).get(IngotPileBlockEntity.MODEL_DATA);
            return metals == null ? state : new IngotGeometryKey(state, metals);
        }
        if (state.getBlock() instanceof ScrapingBlock)
        {
            final ScrapingBlockEntity.ModelRenderData data = level.getModelData(pos).get(ScrapingBlockEntity.MODEL_DATA);
            return data == null ? state : new ScrapingGeometryKey(state, data);
        }
        return state;
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts)
    {
        final BlockStateModelPart part = getPart(level, pos, state);
        if (part != null)
        {
            parts.add(part);
        }
    }

    @Nullable
    private BlockStateModelPart getPart(BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        if (state.getBlock() instanceof DoubleIngotPileBlock)
        {
            final List<MetalItem> metals = level.getModelData(pos).get(IngotPileBlockEntity.MODEL_DATA);
            return metals == null ? null : DoubleIngotPileBlockModel.createPart(state, metals);
        }
        if (state.getBlock() instanceof IngotPileBlock)
        {
            final List<MetalItem> metals = level.getModelData(pos).get(IngotPileBlockEntity.MODEL_DATA);
            return metals == null ? null : IngotPileBlockModel.createPart(state, metals);
        }
        if (state.getBlock() instanceof ScrapingBlock)
        {
            final ScrapingBlockEntity.ModelRenderData data = level.getModelData(pos).get(ScrapingBlockEntity.MODEL_DATA);
            return data == null ? null : ScrapingBlockModel.createPart(data);
        }
        return null;
    }

    @Override
    public Material.Baked particleMaterial()
    {
        return new Material.Baked(RenderHelpers.missingTexture(), false);
    }

    @Override
    public int materialFlags()
    {
        return 0;
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        final BlockStateModelPart part = getPart(level, pos, state);
        return part != null ? part.particleMaterial() : particleMaterial();
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        final BlockStateModelPart part = getPart(level, pos, state);
        return part != null ? part.materialFlags() : materialFlags();
    }

    private record IngotGeometryKey(BlockState state, List<MetalItem> metals) {}
    private record ScrapingGeometryKey(BlockState state, ScrapingBlockEntity.ModelRenderData data) {}

    public record Unbaked() implements CustomUnbakedBlockStateModel
    {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public void resolveDependencies(Resolver resolver) {}

        @Override
        public BlockStateModel bake(ModelBaker baker)
        {
            return INSTANCE;
        }

        @Override
        public MapCodec<? extends CustomUnbakedBlockStateModel> codec()
        {
            return CODEC;
        }
    }
}
