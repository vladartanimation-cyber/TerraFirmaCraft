/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.data;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.PaintingVariantTags;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.WorldPresetTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

import net.dries007.tfc.common.TFCDamageTypes;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.data.providers.BuiltinBiomeTags;
import net.dries007.tfc.data.providers.BuiltinBlockTags;
import net.dries007.tfc.data.providers.BuiltinClimateRanges;
import net.dries007.tfc.data.providers.BuiltinDamageTypes;
import net.dries007.tfc.data.providers.BuiltinDataMaps;
import net.dries007.tfc.data.providers.BuiltinDensityFunctions;
import net.dries007.tfc.data.providers.BuiltinDeposits;
import net.dries007.tfc.data.providers.BuiltinDrinkables;
import net.dries007.tfc.data.providers.BuiltinEntityDamageResist;
import net.dries007.tfc.data.providers.BuiltinEntityLoot;
import net.dries007.tfc.data.providers.BuiltinEntityTags;
import net.dries007.tfc.data.providers.BuiltinFauna;
import net.dries007.tfc.data.providers.BuiltinFertilizers;
import net.dries007.tfc.data.providers.BuiltinFieldGuideConfig;
import net.dries007.tfc.data.providers.BuiltinFluidHeat;
import net.dries007.tfc.data.providers.BuiltinFluidTags;
import net.dries007.tfc.data.providers.BuiltinFoods;
import net.dries007.tfc.data.providers.BuiltinFuels;
import net.dries007.tfc.data.providers.BuiltinItemDamageResist;
import net.dries007.tfc.data.providers.BuiltinItemHeat;
import net.dries007.tfc.data.providers.BuiltinItemSizes;
import net.dries007.tfc.data.providers.BuiltinItemTags;
import net.dries007.tfc.data.providers.BuiltinKnappingTypes;
import net.dries007.tfc.data.providers.BuiltinLampFuels;
import net.dries007.tfc.data.providers.BuiltinPaintings;
import net.dries007.tfc.data.providers.BuiltinRecipes;
import net.dries007.tfc.data.providers.BuiltinRockSettings;
import net.dries007.tfc.data.providers.BuiltinSupports;
import net.dries007.tfc.data.providers.BuiltinWorldPreset;
import net.dries007.tfc.util.PhysicalDamageType;

import static net.dries007.tfc.TerraFirmaCraft.*;

@EventBusSubscriber(modid = MOD_ID)
public final class DataEntryPoint
{
    @SubscribeEvent
    public static void gatherRegistries(GatherDataRegistryEntriesEvent event)
    {
        event.add(Registries.DENSITY_FUNCTION, BuiltinDensityFunctions::load)
            .add(net.dries007.tfc.world.settings.RockSettings.KEY, BuiltinRockSettings::new)
            .add(Registries.WORLD_PRESET, BuiltinWorldPreset::load)
            .add(Registries.PAINTING_VARIANT, BuiltinPaintings::new)
            .add(Registries.DAMAGE_TYPE, BuiltinDamageTypes::new);
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Server event)
    {
        final CompletableFuture<HolderLookup.Provider> lookup = event.registries();
        final PackOutput output = event.getGenerator().getPackOutput();

        final var fluidHeat = event.addProvider((packOutput, registries) -> new BuiltinFluidHeat(packOutput, registries)).output();
        final var itemHeat = event.addProvider((packOutput, registries) -> new BuiltinItemHeat(packOutput, registries, fluidHeat));

        final var drinkables = event.addProvider((packOutput, registries) -> new BuiltinDrinkables(packOutput, registries)).output();
        final var knappingTypes = event.addProvider((packOutput, registries) -> new BuiltinKnappingTypes(packOutput, registries)).output();

        event.addProvider((packOutput, registries) ->
            new BuiltinRecipes(packOutput, registries, CompletableFuture.allOf(fluidHeat, knappingTypes), itemHeat));

        final var blockTags = event.addProvider((packOutput, registries) -> new BuiltinBlockTags(packOutput, registries)).contentsGetter();

        event.addProvider((packOutput, registries) -> new BuiltinItemTags(packOutput, registries, blockTags));
        event.addProvider((packOutput, registries) -> new BuiltinFluidTags(packOutput, registries, drinkables));
        event.addProvider((packOutput, registries) -> new BuiltinEntityTags(packOutput, registries));
        event.addProvider((packOutput, registries) -> new BuiltinBiomeTags(packOutput, registries));

        tags(event, Registries.PAINTING_VARIANT, (provider, tags) -> tags.tag(PaintingVariantTags.PLACEABLE).add(
            BuiltinPaintings.GOLDEN_FIELD,
            BuiltinPaintings.HOT_SPRING,
            BuiltinPaintings.LAKE,
            BuiltinPaintings.SUPPORTS,
            BuiltinPaintings.VOLCANO
        ));
        tags(event, Registries.DAMAGE_TYPE, (provider, tags) -> {
            tags.tag(DamageTypeTags.NO_KNOCKBACK).add(
                TFCDamageTypes.DEHYDRATION,
                TFCDamageTypes.GRILL,
                TFCDamageTypes.PLUCK,
                TFCDamageTypes.POT,
                TFCDamageTypes.LOBSTER_TRAP
            );
            tags.tag(TFCTags.DamageTypes.COUNTS_AS_PLAYER_KILL).add(TFCDamageTypes.LOBSTER_TRAP);
            tags.tag(PhysicalDamageType.IS_CRUSHING).add(
                DamageTypes.IN_WALL,
                DamageTypes.CRAMMING,
                DamageTypes.FALL,
                DamageTypes.FLY_INTO_WALL,
                DamageTypes.FALLING_BLOCK,
                DamageTypes.FALLING_ANVIL
            );
            tags.tag(PhysicalDamageType.IS_PIERCING).add(
                DamageTypes.CACTUS,
                DamageTypes.SWEET_BERRY_BUSH,
                DamageTypes.STALAGMITE,
                DamageTypes.FALLING_STALACTITE,
                DamageTypes.STING,
                DamageTypes.ARROW,
                DamageTypes.TRIDENT
            );
            tags.tag(PhysicalDamageType.IS_SLASHING);
        });
        tags(event, Registries.WORLD_PRESET, (provider, tags) -> tags.tag(WorldPresetTags.NORMAL).add(PRESET));

        event.addProvider((packOutput, registries) -> new BuiltinDeposits(packOutput, registries));
        event.addProvider((packOutput, registries) -> new BuiltinEntityDamageResist(packOutput, registries));
        event.addProvider((packOutput, registries) -> new BuiltinFertilizers(packOutput, registries));
        event.addProvider((packOutput, registries) -> new BuiltinFoods(packOutput, registries));
        event.addProvider((packOutput, registries) -> new BuiltinFuels(packOutput, registries));
        event.addProvider((packOutput, registries) -> new BuiltinItemDamageResist(packOutput, registries));
        event.addProvider((packOutput, registries) -> new BuiltinItemSizes(packOutput, registries));
        event.addProvider((packOutput, registries) -> new BuiltinLampFuels(packOutput, registries));
        event.addProvider((packOutput, registries) -> new BuiltinSupports(packOutput, registries));
        event.addProvider((packOutput, registries) -> new BuiltinClimateRanges(packOutput, registries));
        event.addProvider((packOutput, registries) -> new BuiltinFauna(packOutput, registries));
        event.addProvider((packOutput, registries) -> new BuiltinFieldGuideConfig(packOutput));

        event.addProvider((packOutput, registries) -> new BuiltinDataMaps(packOutput, registries));
        event.addProvider((packOutput, registries) ->
            new LootTableProvider(
                packOutput,
                Collections.emptySet(),
                List.of(new LootTableProvider.SubProviderEntry(BuiltinEntityLoot::new, LootContextParamSets.ENTITY)),
                registries
            ));
    }

    private static <T> void tags(
        GatherDataEvent.Server event,
        ResourceKey<Registry<T>> registry,
        BiConsumer<HolderLookup.Provider, TagLookup<T>> callback
    )
    {
        event.addProvider((output, lookup) -> new TagsProvider<T>(output, registry, lookup)
        {
            @Override
            protected void addTags(HolderLookup.Provider provider)
            {
                callback.accept(provider, this::tag);
            }
        });
    }

    @FunctionalInterface
    interface TagLookup<T>
    {
        TagAppender<T> tag(TagKey<T> tag);
    }
}
