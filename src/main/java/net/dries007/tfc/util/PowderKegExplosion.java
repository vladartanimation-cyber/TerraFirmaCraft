/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerExplosion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.config.TFCConfig;

/**
 * Creates a powder keg explosion using the 26.4 server explosion pipeline,
 * while preserving TFC's block protection rules.
 */
public final class PowderKegExplosion
{
    private final ServerExplosion explosion;

    public PowderKegExplosion(ServerLevel level, @Nullable Entity source, double x, double y, double z, float size)
    {
        final boolean onlyBreakNaturalBlocks = TFCConfig.SERVER.powderKegOnlyBreaksNaturalBlocks.get();
        final ExplosionDamageCalculator damageCalculator = new ExplosionDamageCalculator()
        {
            @Override
            public boolean shouldBlockExplode(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state, float power)
            {
                return super.shouldBlockExplode(explosion, level, pos, state, power)
                    && (onlyBreakNaturalBlocks
                        ? Helpers.isBlock(state, TFCTags.Blocks.POWDERKEG_CAN_BREAK)
                        : !Helpers.isBlock(state, TFCTags.Blocks.POWDERKEG_CANNOT_BREAK));
            }
        };

        this.explosion = new ServerExplosion(
            level,
            source,
            Explosion.getDefaultDamageSource(level, source),
            damageCalculator,
            new Vec3(x, y, z),
            size,
            false,
            Explosion.BlockInteraction.DESTROY
        );
    }

    public void explode()
    {
        explosion.explode();
    }
}
