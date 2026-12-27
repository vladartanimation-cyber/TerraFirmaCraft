/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.placement;

import java.util.stream.Stream;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.PlacementContext;

import net.dries007.tfc.common.TFCAttachments;
import net.dries007.tfc.util.Helpers;

/**
 * Places features only at positions recorded in the chunk's world-generation carving mask,
 * with optional vertical bounds.
 */
public class BoundedCarvingMaskPlacement extends StreamPlacementModifier
{
    public static final MapCodec<BoundedCarvingMaskPlacement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        VerticalAnchor.CODEC.optionalFieldOf("min_y", VerticalAnchor.bottom()).forGetter(c -> c.minY),
        VerticalAnchor.CODEC.optionalFieldOf("max_y", VerticalAnchor.top()).forGetter(c -> c.maxY)
    ).apply(instance, BoundedCarvingMaskPlacement::new));

    private final VerticalAnchor minY;
    private final VerticalAnchor maxY;

    public BoundedCarvingMaskPlacement(VerticalAnchor minY, VerticalAnchor maxY)
    {
        this.minY = minY;
        this.maxY = maxY;
    }

    @Override
    public MapCodec<BoundedCarvingMaskPlacement> codec()
    {
        return CODEC;
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos)
    {
        final ChunkPos chunkPos = Helpers.chunkPos(pos);
        final ChunkAccess chunk = context.level().getChunk(chunkPos.x(), chunkPos.z());
        final CarvingMask carvingMask = chunk.getExistingDataOrNull(TFCAttachments.CARVING_MASK.get());
        if (carvingMask == null)
        {
            return Stream.empty();
        }

        final int minY = Math.max(this.minY.resolveY(context.verticalAnchorContext()), carvingMask.minY());
        final int maxY = Math.min(this.maxY.resolveY(context.verticalAnchorContext()), carvingMask.maxY() - 1);
        if (minY > maxY)
        {
            return Stream.empty();
        }

        final int minX = chunkPos.getMinBlockX();
        final int minZ = chunkPos.getMinBlockZ();
        final Stream.Builder<BlockPos> positions = Stream.builder();
        for (int x = 0; x < 16; x++)
        {
            for (int z = 0; z < 16; z++)
            {
                final CarvingMask.Column column = carvingMask.getColumn(minX + x, minZ + z);
                for (int y = minY; y <= maxY; y++)
                {
                    if (column.isCarved(y))
                    {
                        positions.add(new BlockPos(minX + x, y, minZ + z));
                    }
                }
            }
        }
        return positions.build();
    }
}
