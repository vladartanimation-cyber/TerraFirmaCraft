/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.RandomSource;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

public class SleepParticle extends SingleQuadParticle
{
    public SleepParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite texture)
    {
        super(level, x, y, z, texture);
        quadSize *= 0.75f;
        lifetime = 60 + level.getRandom().nextInt(12);
    }

    @Override
    protected SingleQuadParticle.Layer getLayer()
    {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    public record Provider(SpriteSet sprite) implements ParticleProvider<SimpleParticleType>
    {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random)
        {
            SleepParticle particle = new SleepParticle(level, x, y, z, sprite.get(random));
            particle.xd = xSpeed; particle.yd = ySpeed; particle.zd = zSpeed;
            return particle;
        }
    }
}
