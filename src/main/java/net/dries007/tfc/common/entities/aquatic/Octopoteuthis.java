/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.aquatic;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.effect.TFCEffects;
import net.dries007.tfc.common.entities.IGlow;

public class Octopoteuthis extends TFCSquid implements IGlow
{
    private static final EntityDataAccessor<Integer> DATA_DARK_TICKS_REMAINING = SynchedEntityData.defineId(Octopoteuthis.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> DATA_LIGHT_POS = SynchedEntityData.defineId(Octopoteuthis.class, EntityDataSerializers.BLOCK_POS);

    public Octopoteuthis(EntityType<? extends Octopoteuthis> type, Level level)
    {
        super(type, level);
    }

    @Override
    protected ParticleOptions getInkParticle()
    {
        return ParticleTypes.GLOW_SQUID_INK;
    }

    @Override
    public void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(DATA_DARK_TICKS_REMAINING, 0);
        builder.define(DATA_LIGHT_POS, BlockPos.ZERO);
    }

    @Override
    public SoundEvent getSquirtSound()
    {
        return SoundEvents.GLOW_SQUID_SQUIRT;
    }

    @Override
    public SoundEvent getAmbientSound()
    {
        return SoundEvents.GLOW_SQUID_AMBIENT;
    }

    @Override
    public SoundEvent getHurtSound(DamageSource source)
    {
        return SoundEvents.GLOW_SQUID_HURT;
    }

    @Override
    public SoundEvent getDeathSound()
    {
        return SoundEvents.GLOW_SQUID_DEATH;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output)
    {
        super.addAdditionalSaveData(output);
        output.putInt("DarkTicksRemaining", this.getDarkTicksRemaining());
        saveLight(output);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input)
    {
        super.readAdditionalSaveData(input);
        this.setDarkTicks(input.getIntOr("DarkTicksRemaining", 0));
        readLight(input);
    }

    @Override
    public void tick()
    {
        super.tick();
        tickGlow();
    }

    @Override
    public int getLightLevel()
    {
        return Math.clamp((int) (getSize() * 0.234375F), 1, 15);
    }

    @Override
    public void aiStep()
    {
        super.aiStep();
        final int ticks = getDarkTicksRemaining();
        if (ticks > 0)
        {
            setDarkTicks(ticks - 1);
        }
        level().addParticle(ParticleTypes.GLOW, getRandomX(0.6D), getRandomY(), getRandomZ(0.6D), 0.0D, 0.0D, 0.0D);
    }

    @Override
    public void remove(Entity.RemovalReason reason)
    {
        tryRemoveLight();
        super.remove(reason);
    }

    @Nullable
    @Override
    public Entity teleport(TeleportTransition transition)
    {
        tryRemoveLight();
        return super.teleport(transition);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount)
    {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt) setDarkTicks(100);
        return hurt;
    }

    @Override
    public Holder<MobEffect> getInkEffect()
    {
        return TFCEffects.GLOW_INK.holder();
    }

    @Override
    public Pair<Integer, Integer> getSizeRangeForSpawning()
    {
        return Pair.of(22, 100);
    }

    private void setDarkTicks(int ticks)
    {
        entityData.set(DATA_DARK_TICKS_REMAINING, ticks);
    }

    public int getDarkTicksRemaining()
    {
        return entityData.get(DATA_DARK_TICKS_REMAINING);
    }

    @Override
    public void setLightPos(BlockPos pos)
    {
        entityData.set(DATA_LIGHT_POS, pos);
    }

    @Override
    public BlockPos getLightPos()
    {
        return entityData.get(DATA_LIGHT_POS);
    }
}
