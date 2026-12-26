/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.placement;

import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

/**
 * Compatibility base for TFC placement modifiers that naturally produce a stream of candidate positions.
 * The 26.4 API consumes positions and requires an explicit X/Z domain.
 */
public abstract class StreamPlacementModifier implements PlacementModifier
{
    public abstract Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos);

    @Override
    public final void modify(PlacementContext context, RandomSource random, BlockPos pos, Consumer<BlockPos> output)
    {
        getPositions(context, random, pos).forEach(output);
    }

    @Override
    public InclusiveRange<Integer> modifyXzDomain(InclusiveRange<Integer> inputDomain)
    {
        return inputDomain;
    }
}
