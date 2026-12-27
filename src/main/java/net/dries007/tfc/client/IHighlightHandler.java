/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Supplies a custom block outline shape for blocks with multiple interactive regions.
 *
 * The shape is extracted while the level is available; rendering is submitted later through
 * NeoForge's render-state pipeline.
 */
public interface IHighlightHandler
{
    /**
     * @return the local-space shape to highlight, or {@code null} to keep vanilla's outline.
     */
    @Nullable
    VoxelShape getHighlightShape(Level level, BlockPos pos, Player player, BlockHitResult hitResult);
}
