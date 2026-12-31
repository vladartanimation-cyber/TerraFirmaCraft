/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.fluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.WaterFluid;
import net.minecraft.world.phys.Vec3;

import net.dries007.tfc.common.blocks.TFCBlockStateProperties;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.world.river.Flow;

public class RiverWaterFluid extends WaterFluid implements FlowingFluidExtension
{
    public RiverWaterFluid(Fluid.Properties properties)
    {
        super(properties);
    }

    public static final EnumProperty<Flow> FLOW = TFCBlockStateProperties.FLOW;

    private boolean isSameAbove(BlockGetter level, BlockPos pos)
    {
        return isSameFluid(level.getFluidState(pos.above()).getType());
    }

    public boolean isSameFluid(Fluid fluid)
    {
        return fluid == this || fluid == TFCFluids.SALT_WATER.getSource()
            || fluid == Fluids.WATER;
    }

    /**
     * Check {@link #isSameFluid(Fluid)} for the above block, including salt water and vanilla water.
     */
    @Override
    public float getHeight(FluidState fluid, BlockGetter level, BlockPos pos)
    {
        return isSameAbove(level, pos) ? 1f : getOwnHeight(fluid);
    }

    @Override
    public BlockState createLegacyBlock(FluidState state)
    {
        return TFCBlocks.RIVER_WATER.get().defaultBlockState().setValue(FLOW, state.getValue(FLOW));
    }

    @Override
    public FluidState getSource(LevelReader level, BlockPos pos, boolean falling)
    {
        // Average contribution from four corners
        final Flow flow = Flow.lerp(
            getFlowFromDirection(level, pos, Direction.NORTH),
            getFlowFromDirection(level, pos, Direction.EAST),
            getFlowFromDirection(level, pos, Direction.WEST),
            getFlowFromDirection(level, pos, Direction.SOUTH),
            0.5f, 0.5f
        );
        final FluidState state = falling ? getFlowing(8) : getSource();
        return state.setValue(FLOW, flow);
    }

    @Override
    protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder)
    {
        super.createFluidStateDefinition(builder.add(FLOW));
    }

    /**
     * Override to return a flow value based on the state.
     */
    @Override
    public Vec3 getFlow(BlockGetter level, BlockPos pos, FluidState fluid)
    {
        final Flow flow = fluid.getValue(FLOW);

        Vec3 vector = flow.getVector();
        if (fluid.isFalling())
        {
            final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (Direction direction : Direction.Plane.HORIZONTAL)
            {
                cursor.setWithOffset(pos, direction);
                if (isSolidFace(level, cursor, direction) || isSolidFace(level, cursor.above(), direction))
                {
                    vector = vector.normalize().add(0.0D, -6.0D, 0.0D);
                    break;
                }
            }
        }
        return vector.normalize();
    }

    private Flow getFlowFromDirection(LevelReader level, BlockPos pos, Direction direction)
    {
        final FluidState adjacentFluid = level.getFluidState(pos.relative(direction));
        if (adjacentFluid.hasProperty(TFCBlockStateProperties.FLOW))
        {
            return adjacentFluid.getValue(TFCBlockStateProperties.FLOW);
        }
        return Flow.NONE;
    }
}
