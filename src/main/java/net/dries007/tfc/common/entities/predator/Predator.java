/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.predator;

import java.util.function.Supplier;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.TFCSounds;
import net.dries007.tfc.client.particle.TFCParticles;
import net.dries007.tfc.common.entities.ai.predator.PredatorAi;
import net.dries007.tfc.common.entities.prey.WildAnimal;

public class Predator extends WildAnimal
{
    public static AttributeSupplier.Builder createAttributes()
    {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.3F).add(Attributes.ATTACK_KNOCKBACK, 1).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.STEP_HEIGHT, 1.0F);
    }

    public static AttributeSupplier.Builder createBearAttributes()
    {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.3F).add(Attributes.ATTACK_KNOCKBACK, 1).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.STEP_HEIGHT, 1.0F);
    }

    public static final EntityDataAccessor<Boolean> DATA_SLEEPING = SynchedEntityData.defineId(Predator.class, EntityDataSerializers.BOOLEAN);

    public final AnimationState sleepingAnimation = new AnimationState();
    public final AnimationState attackingAnimation = new AnimationState();

    private final Supplier<SoundEvent> attack;
    private final Supplier<SoundEvent> sleeping;

    public final boolean diurnal;

    public static Predator createBear(EntityType<? extends Predator> type, Level level)
    {
        return new Predator(type, level, true, TFCSounds.BEAR);
    }

    public Predator(EntityType<? extends Predator> type, Level level, boolean diurnal, TFCSounds.EntityId sounds)
    {
        super(type, level, sounds);
        this.diurnal = diurnal;
        this.attack = sounds.attack().orElseThrow();
        this.sleeping = sounds.sleep().orElseThrow();
    }

    public boolean isDiurnal()
    {
        return diurnal;
    }

    @Override
    protected Brain<Predator> makeBrain(Brain.Packed packedBrain)
    {
        return PredatorAi.makeBrain(this, packedBrain);
    }

    @Override
    protected void customServerAiStep(ServerLevel level)
    {
        getBrain().tick(level, this);
        PredatorAi.updateActivity(this);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Brain<Predator> getBrain()
    {
        return (Brain<Predator>) super.getBrain();
    }

    @Override
    public void tick()
    {
        if (level().isClientSide())
        {
            tickAnimationStates();
        }
        super.tick();
    }

    public void tickAnimationStates()
    {
        if (isSleeping())
        {
            if (getRandom().nextInt(10) == 0)
            {
                level().addParticle(TFCParticles.SLEEP.get(), getX(), getY() + getEyeHeight(), getZ(), 0.01, 0.05, 0.01);
            }
            sleepingAnimation.startIfStopped(tickCount);
        }
        else
        {
            sleepingAnimation.stop();
        }

    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount)
    {
        boolean hurt = super.hurtServer(level, source, amount);
        if (isBaby())
        {
            // Babies are pacified by design; clear any target previously propagated by pack AI.
            brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
        }
        else if (!level().isClientSide()
            && hurt
            && source.getEntity() instanceof LivingEntity livingEntity
            && isAlive()
            && livingEntity.getType() != getType()
            && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(livingEntity)
            && canAttack(livingEntity))
        {
            // Use the owning attacker for projectiles as well as direct melee hits.
            // Never retaliate against the same entity type or an otherwise allied target.
            brain.setMemory(MemoryModuleType.ATTACK_TARGET, livingEntity);
        }
        if (!level().isClientSide() && hurt && isAlive())
        {
            brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            brain.eraseMemory(MemoryModuleType.HUNTED_RECENTLY);
            brain.eraseMemory(MemoryModuleType.PACIFIED);
            brain.setActiveActivityIfPossible(Activity.FIGHT);
            setSleeping(false);
        }
        return hurt;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target)
    {
        boolean hurt = super.doHurtTarget(level, target);
        level.broadcastEntityEvent(this, (byte) 4);
        playSound(getAttackSound(), 1.0f, getVoicePitch());
        return hurt;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag)
    {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("sleeping", isSleeping());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag)
    {
        super.readAdditionalSaveData(tag);
        setSleeping(tag.getBooleanOr("sleeping", false));
    }

    @Override
    public void handleEntityEvent(byte id)
    {
        if (id == 4)
        {
            attackingAnimation.start(tickCount);
            playSound(getAttackSound(), 1.0F, getVoicePitch());
        }
        super.handleEntityEvent(id);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnData)
    {
        spawnData = super.finalizeSpawn(level, difficulty, spawnType, spawnData);
        getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(level.getLevel().dimension(), blockPosition()));
        return spawnData;
    }

    @Override
    public void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(DATA_SLEEPING, false);
    }

    @Override
    public boolean isSleeping()
    {
        return entityData.get(DATA_SLEEPING);
    }

    public void setSleeping(boolean asleep)
    {
        entityData.set(DATA_SLEEPING, asleep);
    }

    public SoundEvent getAttackSound()
    {
        return attack.get();
    }

    @Override
    protected SoundEvent getAmbientSound()
    {
        return isSleeping() ? sleeping.get() : super.getAmbientSound();
    }

    @Override
    protected void onOffspringSpawnedFromEgg(Player player, Mob offspring)
    {
        super.onOffspringSpawnedFromEgg(player, offspring);
        if (offspring instanceof Predator predator)
        {
            predator.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(level().dimension(), PredatorAi.getHomePos(this)));
        }
    }
}
