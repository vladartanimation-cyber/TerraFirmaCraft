/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.ai.predator;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.TFCSounds;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.component.food.FoodCapability;
import net.dries007.tfc.common.entities.EntityHelpers;
import net.dries007.tfc.common.entities.TFCEntities;
import net.dries007.tfc.common.entities.Temptable;
import net.dries007.tfc.common.entities.livestock.Gender;
import net.dries007.tfc.common.entities.livestock.pet.Dog;
import net.dries007.tfc.common.entities.predator.Predator;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.calendar.Calendars;
import net.dries007.tfc.util.calendar.ICalendar;

public class PackPredator extends Predator implements Temptable
{
    public static PackPredator createWolf(EntityType<? extends Predator> type, Level level)
    {
        return new PackPredator(type, level, false, TFCSounds.TFC_WOLF, true, true);
    }
    public static PackPredator createHyena(EntityType<? extends Predator> type, Level level)
    {
        return new PackPredator(type, level, false, TFCSounds.HYENA, false, false);
    }
    public static PackPredator createDirewolf(EntityType<? extends Predator> type, Level level)
    {
        return new PackPredator(type, level, false, TFCSounds.DOG, false, true);
    }

    public static final EntityDataAccessor<Integer> DATA_RESPECT = SynchedEntityData.defineId(PackPredator.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Float> DATA_FAMILIARITY = SynchedEntityData.defineId(PackPredator.class, EntityDataSerializers.FLOAT);

    private boolean howled;
    private boolean isHowlingWolf;
    private long nextFeedTime = Long.MIN_VALUE;

    private final boolean tamable;

    public PackPredator(EntityType<? extends Predator> type, Level level, boolean diurnal, TFCSounds.EntityId sounds, boolean tamable, boolean isHowlingWolf)
    {
        super(type, level, diurnal, sounds);
        this.tamable = tamable;
        this.isHowlingWolf = isHowlingWolf;
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnData)
    {
        spawnData = super.finalizeSpawn(level, difficulty, spawnType, spawnData);
        setRespect(random.nextInt(10));
        return spawnData;
    }

    public int getRespect()
    {
        return entityData.get(DATA_RESPECT);
    }

    public void setRespect(int amount)
    {
        entityData.set(DATA_RESPECT, amount);
    }

    public void addRespect(int amount)
    {
        setRespect(getRespect() + amount);
    }

    public float getFamiliarity()
    {
        return entityData.get(DATA_FAMILIARITY);
    }

    public void setFamiliarity(float amount)
    {
        entityData.set(DATA_FAMILIARITY, Math.clamp(amount, 0f, 1f));
    }

    public void addFamiliarity(float amount)
    {
        setFamiliarity(getFamiliarity() + amount);
    }

    @Override
    public void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(DATA_RESPECT, 0);
        builder.define(DATA_FAMILIARITY, 0f);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag)
    {
        super.addAdditionalSaveData(tag);
        tag.putInt("respect", getRespect());
        tag.putFloat("familiarity", getFamiliarity());
        tag.putLong("nextFeed", nextFeedTime);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag)
    {
        super.readAdditionalSaveData(tag);
        setRespect(tag.getIntOr("respect", 0));
        setFamiliarity(tag.getFloatOr("familiarity", 0f));
        nextFeedTime = tag.getLongOr("nextFeed", Long.MIN_VALUE);
    }

    @Override
    protected Brain<Predator> makeBrain(Brain.Packed packedBrain)
    {
        return PackPredatorAi.makeBrain(this, packedBrain);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target)
    {
        if (super.doHurtTarget(level, target))
        {
            if (!target.isAlive())
            {
                addRespect(getRandom().nextInt(3));
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount)
    {
        final boolean wasSleeping = isSleeping();
        final boolean hurt = super.hurtServer(level, source, amount);
        // Do not broadcast false alarms for blocked or otherwise rejected damage.
        if (hurt
            && source.getEntity() instanceof LivingEntity livingEntity
            && livingEntity.getType() != getType()
            && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(livingEntity)
            && canAttack(livingEntity))
        {
            PackPredatorAi.alertOthers(this, livingEntity);
        }
        else if (PackPredatorRules.shouldWakePackWithoutValidLivingAttacker(
            hurt,
            wasSleeping,
            source.getEntity() instanceof LivingEntity))
        {
            PackPredatorAi.alertOthers(this, null);
        }
        return hurt;
    }

    @Override
    public void tick()
    {
        super.tick();
        final long time = level().getDefaultClockTime() % 24000;
        if (!howled && isHowlingWolf && time > 18000 && time < 19000 && getRandom().nextInt(10) == 0)
        {
            final var howlSound = getAmbientSound();
            if (howlSound != null)
            {
                playSound(howlSound, getSoundVolume() * 1.2f, getVoicePitch());
            }
            howled = true;
        }
        if (time > 19000)
        {
            howled = false;
        }
    }

    public boolean isTamable()
    {
        return tamable;
    }

    @Override
    public boolean isFood(ItemStack stack)
    {
        return !FoodCapability.isRotten(stack)
            && isTamable()
            && Helpers.isItem(stack, TFCTags.Items.DOG_FOOD);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand)
    {
        final ItemStack held = player.getItemInHand(hand);
        if (isFood(held))
        {
            if (!level().isClientSide())
            {
                final long ticks = Calendars.SERVER.getTicks();
                if (ticks > nextFeedTime)
                {
                    addFamiliarity(0.1f);
                    nextFeedTime = ticks + ICalendar.TICKS_IN_DAY;
                    if (!player.isCreative()) held.shrink(1);
                    playSound(SoundEvents.GENERIC_EAT, getSoundVolume(), getVoicePitch());
                    if (getFamiliarity() > 0.99f)
                    {
                        final boolean wasBaby = isBaby();
                        final Dog dog = convertTo(TFCEntities.DOG.get(), ConversionParams.single(this, false, false), EntitySpawnReason.CONVERSION, null);
                        if (dog != null && level() instanceof ServerLevelAccessor server)
                        {
                            dog.finalizeSpawn(server, server.getCurrentDifficultyAt(blockPosition()), EntitySpawnReason.CONVERSION, null);
                            dog.setGender(isMale() ? Gender.MALE : Gender.FEMALE);
                            if (!wasBaby)
                            {
                                dog.setBirthTickToALongTimeAgo();
                            }
                        }
                    }
                }
            }
            return level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
        }
        return super.mobInteract(player, hand);
    }
}
