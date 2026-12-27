/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FallingLeavesParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.TFCColors;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.plant.fruit.FruitTreeLeavesBlock;
import net.dries007.tfc.common.blocks.wood.TFCLeavesBlock;
import net.dries007.tfc.util.Helpers;

/**
 * TFC's falling-leaf providers use the vanilla falling-leaves simulation, with
 * the block's seasonal foliage color applied when available.
 */
public final class FallingLeafParticle
{
    private FallingLeafParticle() {}

    private static Particle create(ClientLevel level, double x, double y, double z, SpriteSet sprites, boolean tinted, @Nullable BlockState state, RandomSource random)
    {
        final Particle particle = new FallingLeavesParticle.CherryProvider(sprites).createParticle(
            TFCParticles.LEAF.get(), level, x, y, z, 0, 0, 0, random
        );

        if (state != null)
        {
            final BlockPos pos = BlockPos.containing(x, y, z);
            int color = -1;
            final Block block = state.getBlock();

            if (block instanceof FruitTreeLeavesBlock fruit)
            {
                color = fruit.getFlowerColor();
            }
            else if (block instanceof TFCLeavesBlock leaves && Helpers.isBlock(state, TFCTags.Blocks.SEASONAL_LEAVES))
            {
                color = TFCColors.getSeasonalFoliageColor(pos, 0, leaves.getAutumnIndex());
            }
            else if (tinted)
            {
                color = TFCColors.getFoliageColor(pos, 0);
            }
            if (color != -1 && particle instanceof SingleQuadParticle quad)
            {
                quad.setColor(((color >> 16) & 0xFF) / 255F, ((color >> 8) & 0xFF) / 255F, (color & 0xFF) / 255F);
            }
        }
        return particle;
    }

    public record Provider(SpriteSet set, boolean tinted) implements ParticleProvider<BlockParticleOption>
    {
        @Override
        public Particle createParticle(BlockParticleOption type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random)
        {
            return create(level, x, y, z, set, tinted, type.getState(), random);
        }
    }

    public record SimpleProvider(SpriteSet set) implements ParticleProvider<SimpleParticleType>
    {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random)
        {
            return create(level, x, y, z, set, false, null, random);
        }
    }
}
