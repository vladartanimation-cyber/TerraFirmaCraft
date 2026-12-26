/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.fluids;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.LavaFluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import org.jetbrains.annotations.Nullable;

public class MoltenFluid extends BaseFlowingFluid
{
    private final LavaFluid lava;

    public MoltenFluid(Fluid.Properties properties, Supplier<? extends LiquidBlock> block)
    {
        super(properties, block);
        this.lava = (LavaFluid) Fluids.LAVA;
    }

    @Override
    protected boolean canConvertToSource(ServerLevel level)
    {
        return false;
    }

    @Override
    protected void animateTick(Level level, BlockPos pos, FluidState state, RandomSource random)
    {
        lava.animateTick(level, pos, state, random);
    }

    @Override
    protected void randomTick(Level level, BlockPos pos, FluidState state, RandomSource random)
    {
        lava.randomTick(level, pos, state, random);
    }

    @Nullable
    @Override
    protected ParticleOptions getDripParticle()
    {
        return lava.getDripParticle();
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state)
    {
        level.levelEvent(1501, pos, 0);
    }

    @Override
    protected int getSlopeFindDistance(LevelReader level)
    {
        return lava.getSlopeFindDistance(level);
    }

    @Override
    protected int getDropOff(LevelReader level)
    {
        return lava.getDropOff(level);
    }

    @Override
    public int getTickDelay(LevelReader level)
    {
        return lava.getTickDelay(level);
    }

    @Override
    protected int getSpreadDelay(Level level, BlockPos pos, FluidState oldState, FluidState newState)
    {
        return lava.getSpreadDelay(level, pos, oldState, newState);
    }
}
