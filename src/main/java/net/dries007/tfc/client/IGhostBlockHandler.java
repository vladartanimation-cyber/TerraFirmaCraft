/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;
import org.jetbrains.annotations.Nullable;

/**
 * Supplies a block state to be rendered as a translucent placement preview.
 *
 * The state is extracted while the client level and player are available. The render-state
 * callback only retains immutable model data and never accesses the live level.
 */
public interface IGhostBlockHandler
{
    /**
     * Controls whether the model should be grown slightly to avoid clipping issues.
     */
    default boolean shouldGrowSlightly()
    {
        return true;
    }

    /**
     * The transparency of the ghost block.
     */
    default float alpha()
    {
        return 0.66F;
    }

    /**
     * @param level The client level.
     * @param player The player.
     * @param lookState The block currently targeted by the player.
     * @param direction The direction of the ray trace.
     * @param pos The position of the targeted block.
     * @param x Relative hit position on the X axis, in [0, 1].
     * @param y Relative hit position on the Y axis, in [0, 1].
     * @param z Relative hit position on the Z axis, in [0, 1].
     * @param item The item held in the main hand.
     * @return The block state to preview, or {@code null} if no preview is needed.
     */
    @Nullable
    BlockState getStateToDraw(Level level, Player player, BlockState lookState, Direction direction, BlockPos pos, double x, double y, double z, ItemStack item);

    /**
     * Vertex pipeline element which multiplies the model's existing alpha by the preview alpha.
     */
    final class ForcedAlphaVertexConsumer extends VertexConsumerWrapper
    {
        private final int alpha;

        public ForcedAlphaVertexConsumer(VertexConsumer wrapped, int alpha)
        {
            super(wrapped);
            this.alpha = alpha;
        }

        @Override
        public VertexConsumer setColor(int packedColor)
        {
            final int sourceAlpha = packedColor >>> 24;
            final int forcedAlpha = sourceAlpha * alpha / 0xFF;
            return parent.setColor((packedColor & 0x00FFFFFF) | (forcedAlpha << 24));
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a)
        {
            return parent.setColor(r, g, b, a * alpha / 0xFF);
        }
    }
}
