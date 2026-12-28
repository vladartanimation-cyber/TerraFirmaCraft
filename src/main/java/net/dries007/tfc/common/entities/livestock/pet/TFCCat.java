/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.livestock.pet;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.feline.CatVariant;
import net.minecraft.world.entity.animal.feline.CatVariants;
import net.minecraft.world.entity.animal.feline.CatSoundVariants;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.ServerLevelAccessor;

import net.dries007.tfc.client.TFCSounds;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.entities.EntityHelpers;
import net.dries007.tfc.common.entities.livestock.MammalProperties;
import net.dries007.tfc.common.entities.livestock.TFCAnimalProperties;
import net.dries007.tfc.config.TFCConfig;
import net.dries007.tfc.util.Helpers;

public class TFCCat extends TamableMammal
{
    public static final EntityDataAccessor<Holder<CatVariant>> DATA_VARIANT = SynchedEntityData.defineId(TFCCat.class, EntityDataSerializers.CAT_VARIANT);

    private static final List<ResourceKey<CatVariant>> LEGACY_CAT_VARIANTS = List.of(CatVariants.TABBY, CatVariants.BLACK, CatVariants.RED, CatVariants.SIAMESE, CatVariants.BRITISH_SHORTHAIR, CatVariants.CALICO, CatVariants.PERSIAN, CatVariants.RAGDOLL, CatVariants.WHITE, CatVariants.JELLIE, CatVariants.ALL_BLACK);

    public TFCCat(EntityType<? extends TamableMammal> type, Level level)
    {
        super(type, level, TFCSounds.CAT, TFCConfig.SERVER.catConfig);
    }

    @Override
    public boolean willListenTo(Command command, boolean isClientSide)
    {
        if (!isClientSide && command == Command.SIT && getRandom().nextFloat() < 0.1f)
        {
            return false;
        }
        return super.willListenTo(command, isClientSide);
    }

    @Override
    public void createGenes(CompoundTag tag, TFCAnimalProperties male)
    {
        super.createGenes(tag, male);
        if (male instanceof TFCCat maleCat)
        {
            final Identifier variant = catVariantRegistry().getKey(random.nextBoolean() ? maleCat.getVariant() : getVariant());
            if (variant != null)
                tag.putString("variant", variant.toString());
        }
    }

    @Override
    public void applyGenes(CompoundTag tag, MammalProperties baby)
    {
        super.applyGenes(tag, baby);
        if (baby instanceof TFCCat cat)
        {
            final Identifier variant = Identifier.tryParse(EntityHelpers.getStringOrDefault(tag, "variant", CatVariants.BLACK.toString()));
            if (variant != null)
                catVariantRegistry().get(variant).ifPresent(cat::setVariant);
        }
    }

    @Override
    public void initCommonAnimalData(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason)
    {
        super.initCommonAnimalData(level, difficulty, reason);

        final ServerLevel serverLevel = level.getLevel();
        final boolean fullMoon = serverLevel.getMoonBrightness(blockPosition()) > 0.9F;
        final List<ResourceKey<CatVariant>> variants = fullMoon
            ? LEGACY_CAT_VARIANTS
            : LEGACY_CAT_VARIANTS.subList(0, LEGACY_CAT_VARIANTS.size() - 1);

        BuiltInRegistries.CAT_VARIANT.getHolder(variants.get(random.nextInt(variants.size())))
            .ifPresent(this::setVariant);

        if (serverLevel.structureManager().getStructureWithPieceAt(blockPosition(), StructureTags.CATS_SPAWN_AS_BLACK) != null)
        {
            this.setVariant(catVariantRegistry().getOrThrow(CatVariants.ALL_BLACK));
            this.setPersistenceRequired();
        }
    }

    @Override
    public boolean canAttack(LivingEntity entity)
    {
        return super.canAttack(entity) && Helpers.isEntity(entity, TFCTags.Entities.HUNTED_BY_CATS);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, BuiltInRegistries.CAT_VARIANT.getHolderOrThrow(CatVariants.BLACK));
    }

    private Registry<CatVariant> catVariantRegistry()
    {
        return level().registryAccess().lookupOrThrow(Registries.CAT_VARIANT);
    }

    public CatVariant getVariant()
    {
        return this.entityData.get(DATA_VARIANT).value();
    }

    public void setVariant(Holder<CatVariant> type)
    {
        this.entityData.set(DATA_VARIANT, type);
    }

    public Identifier getTextureLocation()
    {
        return getVariant().adultAssetInfo().texturePath();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output)
    {
        super.addAdditionalSaveData(output);
        Identifier key = BuiltInRegistries.CAT_VARIANT.getKey(this.getVariant());
        if (key != null)
        {
            output.putString("variant", key.toString());
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input)
    {
        super.readAdditionalSaveData(input);
        Optional.ofNullable(Identifier.tryParse(input.getStringOr("variant", "")))
            .flatMap(catVariantRegistry()::get)
            .ifPresent(this::setVariant);
    }

    @Override
    public TagKey<Item> getFoodTag()
    {
        return TFCTags.Items.CAT_FOOD;
    }

    @Override
    public void receiveCommand(ServerPlayer player, Command command)
    {
        if (getOwner() != null && getOwner().equals(player))
        {
            final var soundSet = SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC);
            (isBaby() ? soundSet.babySounds() : soundSet.adultSounds()).purreowSound()
                .ifPresent(sound -> playSound(sound, getSoundVolume(), getVoicePitch()));
        }
        super.receiveCommand(player, command);
    }
}
