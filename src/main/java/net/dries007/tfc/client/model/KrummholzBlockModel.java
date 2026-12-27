/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model;

import java.util.List;
import java.util.Calendar;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

import net.dries007.tfc.client.ClientHelpers;
import net.dries007.tfc.config.TFCConfig;
import net.dries007.tfc.util.calendar.Calendars;

/**
 * Selects the seasonal or Christmas model for Krummholz.
 */
public record KrummholzBlockModel(BlockStateModelPart krummholz, BlockStateModelPart xmasTree) implements DynamicBlockStateModel
{
    private BlockStateModelPart getModel()
    {
        if (!ClientHelpers.useFancyGraphics() || TFCConfig.CLIENT.inGameDateForXmas.get() == -2)
        {
            return krummholz;
        }

        final Calendar calendar = Calendar.getInstance();
        final boolean inGameXmas = TFCConfig.CLIENT.inGameDateForXmas.get() >= 0
            && Calendars.CLIENT.getAbsoluteCalendarMonthOfYear().ordinal() == 11
            && Calendars.CLIENT.getCalendarDayOfMonth() == TFCConfig.CLIENT.inGameDateForXmas.get();
        final boolean realLifeXmas = calendar.get(Calendar.MONTH) + 1 == 12
            && calendar.get(Calendar.DAY_OF_MONTH) >= 24
            && calendar.get(Calendar.DAY_OF_MONTH) <= 26;

        return inGameXmas || realLifeXmas ? xmasTree : krummholz;
    }

    @Override
    public Material.Baked particleMaterial()
    {
        return krummholz.particleMaterial();
    }

    @Override
    public int materialFlags()
    {
        return krummholz.materialFlags();
    }

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, net.minecraft.util.RandomSource random)
    {
        return getModel();
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, net.minecraft.util.RandomSource random, List<BlockStateModelPart> parts)
    {
        parts.add(getModel());
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        return getModel().particleMaterial();
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        return getModel().materialFlags();
    }

    public record Unbaked(Variant krummholz, Variant xmasTree) implements CustomUnbakedBlockStateModel
    {
        public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Variant.MAP_CODEC.fieldOf("krummholz").forGetter(Unbaked::krummholz),
            Variant.MAP_CODEC.fieldOf("xmas_tree").forGetter(Unbaked::xmasTree)
        ).apply(instance, Unbaked::new));

        @Override
        public void resolveDependencies(Resolver resolver)
        {
            krummholz.resolveDependencies(resolver);
            xmasTree.resolveDependencies(resolver);
        }

        @Override
        public net.minecraft.client.renderer.block.dispatch.BlockStateModel bake(ModelBaker baker)
        {
            return new KrummholzBlockModel(krummholz.bake(baker), xmasTree.bake(baker));
        }

        @Override
        public MapCodec<? extends CustomUnbakedBlockStateModel> codec()
        {
            return CODEC;
        }
    }
}
