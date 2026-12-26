/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.fluids;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.util.Helpers;

public class MixingFluid extends BaseFlowingFluid
{
    private final boolean canConvertToSource;

    public MixingFluid(Fluid.Properties properties, Supplier<? extends LiquidBlock> block, boolean canConvertToSource)
    {
        super(properties, block);
        this.canConvertToSource = canConvertToSource;
    }

    @Override
    protected boolean canConvertToSource(ServerLevel level)
    {
        return canConvertToSource;
    }

    /**
     * @param level The world
     * @param pos A position
     * @return The number of adjacent source blocks of this fluid
     */
    public int sourceNeighborCount(LevelReader level, BlockPos pos)
    {
        int adjacentSources = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL)
        {
            final BlockPos adjacentPos = pos.relative(direction);
            final FluidState adjacentFluid = level.getFluidState(adjacentPos);
            if (isSourceBlockOfThisType(adjacentFluid))
            {
                adjacentSources++;
            }
        }
        return adjacentSources;
    }

    public boolean isSourceBlockOfThisType(FluidState state)
    {
        return state.getType().isSame(this) && state.isSource();
    }

    @Override
    public boolean isSame(Fluid fluid)
    {
        return super.isSame(fluid) || Helpers.isFluid(fluid, TFCTags.Fluids.ANY_INFINITE_WATER);
    }

    @Override
    protected FluidState getNewLiquid(ServerLevel level, BlockPos pos, BlockState state)
    {
        return FluidHelpers.getNewFluidWithMixing(this, level, pos, state, getDropOff(level));
    }

    @Override
    protected void animateTick(Level level, BlockPos pos, FluidState state, RandomSource random)
    {
        if (!state.isSource() && !state.getValue(FALLING))
        {
            if (random.nextInt(64) == 0)
            {
                level.playLocalSound(
                    pos.getX() + 0.5,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5,
                    SoundEvents.WATER_AMBIENT,
                    SoundSource.BLOCKS,
                    random.nextFloat() * 0.25F + 0.75F,
                    random.nextFloat() + 0.5F,
                    false
                );
            }
        }
        else if (random.nextInt(10) == 0)
        {
            level.addParticle(
                ParticleTypes.UNDERWATER,
                pos.getX() + random.nextDouble(),
                pos.getY() + random.nextDouble(),
                pos.getZ() + random.nextDouble(),
                0.0,
                0.0,
                0.0
            );
        }
    }

    @Nullable
    @Override
    protected ParticleOptions getDripParticle()
    {
        return ParticleTypes.DRIPPING_WATER;
    }
}
