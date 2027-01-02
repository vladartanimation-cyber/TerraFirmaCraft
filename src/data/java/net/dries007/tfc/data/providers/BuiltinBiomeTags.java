/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.data.providers;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.neoforged.neoforge.common.Tags;

import net.dries007.tfc.TerraFirmaCraft;
import net.dries007.tfc.data.Accessors;
import net.dries007.tfc.world.biome.TFCBiomes;

import static net.dries007.tfc.common.TFCTags.Biomes.*;

public class BuiltinBiomeTags extends BiomeTagsProvider implements Accessors
{
    public BuiltinBiomeTags(
        PackOutput output,
        CompletableFuture<HolderLookup.Provider> lookup
    )
    {
        super(output, lookup);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider)
    {

        //======Common Tags======//

        tag(Tags.Biomes.IS_AQUATIC)
            .addTag(commonTagOf(Registries.BIOME, "is_lake"));

        tag(Tags.Biomes.IS_AQUATIC_ICY)
            .addOptional(TFCBiomes.MELTWATER_LAKE.key())
            .addOptional(TFCBiomes.SUBGLACIAL_LAKE.key());

        tag(Tags.Biomes.IS_BEACH).addOptional(TFCBiomes.COASTAL_DUNES.key())
            .addOptional(TFCBiomes.EMBAYMENTS.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHORE.key())
            .addOptional(TFCBiomes.OLD_SHIELD_VOLCANO_SHORE.key())
            .addOptional(TFCBiomes.ROCKY_SHORES.key())
            .addOptional(TFCBiomes.SEA_STACKS.key())
            .addOptional(TFCBiomes.SETBACK_CLIFFS.key())
            .addOptional(TFCBiomes.SHIELD_VOLCANO_SHORE.key())
            .addOptional(TFCBiomes.SHORE.key())
            .addOptional(TFCBiomes.TERRACE_LOWER.key())
            .addOptional(TFCBiomes.TERRACE_UPPER.key())
            .addOptional(TFCBiomes.TIDAL_FLATS.key());

        tag(Tags.Biomes.IS_BADLANDS).addOptional(TFCBiomes.BADLANDS.key())
            .addOptional(TFCBiomes.BURREN_BADLANDS.key())
            .addOptional(TFCBiomes.BURREN_BADLANDS_TALL.key())
            .addOptional(TFCBiomes.BUTTES.key())
            .addOptional(TFCBiomes.HOODOOS.key())
            .addOptional(TFCBiomes.MESAS.key())
            .addOptional(TFCBiomes.STAIR_STEP_CANYONS.key())
            .addOptional(TFCBiomes.WHORLED_CANYONS.key());

        tag(Tags.Biomes.IS_COLD_OVERWORLD).addOptional(TFCBiomes.DRUMLINS.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET.key())
            .addOptional(TFCBiomes.ICE_SHEET_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHORE.key())
            .addOptional(TFCBiomes.ICE_SHEET_TUYAS.key())
            .addOptional(TFCBiomes.ICE_SHEET_TUYAS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.INVERTED_PATTERNED_GROUND.key())
            .addOptional(TFCBiomes.KNOB_AND_KETTLE.key())
            .addOptional(TFCBiomes.PATTERNED_GROUND.key())
            .addOptional(TFCBiomes.STONE_CIRCLES.key())
            .addOptional(TFCBiomes.TUYAS.key()).addOptional(TFCBiomes.MELTWATER_LAKE.key())
         .addOptional(TFCBiomes.SUBGLACIAL_LAKE.key());

        tag(Tags.Biomes.IS_DEEP_OCEAN).addOptional(TFCBiomes.DEEP_OCEAN.key())
            .addOptional(TFCBiomes.DEEP_OCEAN_ATOLLS.key())
            .addOptional(TFCBiomes.DEEP_OCEAN_TRENCH.key())
            .addOptional(TFCBiomes.OCEAN_RIDGE.key());

        tag(Tags.Biomes.IS_DRY).addOptional(TFCBiomes.BUTTES.key())
            .addOptional(TFCBiomes.DUNE_SEA.key())
            .addOptional(TFCBiomes.GRASSY_DUNES.key())
            .addOptional(TFCBiomes.HOODOOS.key())
            .addOptional(TFCBiomes.MESAS.key())
            .addOptional(TFCBiomes.ROCKY_PLATEAU.key())
            .addOptional(TFCBiomes.SALT_FLATS.key())
            .addOptional(TFCBiomes.STAIR_STEP_CANYONS.key())
            .addOptional(TFCBiomes.WHORLED_CANYONS.key());

        tag(Tags.Biomes.IS_HILL).addOptional(TFCBiomes.CANYONS.key())
            .addOptional(TFCBiomes.CENOTE_HIGHLANDS.key())
            .addOptional(TFCBiomes.CENOTE_HILLS.key())
            .addOptional(TFCBiomes.CENOTE_ROLLING_HILLS.key())
            .addOptional(TFCBiomes.DOLINE_HIGHLANDS.key())
            .addOptional(TFCBiomes.DOLINE_HILLS.key())
            .addOptional(TFCBiomes.DOLINE_ROLLING_HILLS.key())
            .addOptional(TFCBiomes.DRUMLINS.key())
            .addOptional(TFCBiomes.HIGHLANDS.key())
            .addOptional(TFCBiomes.HILLS.key())
            .addOptional(TFCBiomes.KNOB_AND_KETTLE.key())
            .addOptional(TFCBiomes.LOW_CANYONS.key())
            .addOptional(TFCBiomes.ROLLING_HILLS.key())
            .addOptional(TFCBiomes.SHILIN_CANYONS.key())
            .addOptional(TFCBiomes.SHILIN_HIGHLANDS.key())
            .addOptional(TFCBiomes.SHILIN_HILLS.key())
            .addOptional(TFCBiomes.TOWER_KARST_HIGHLANDS.key())
            .addOptional(TFCBiomes.TOWER_KARST_HILLS.key());

        tag(Tags.Biomes.IS_HOT_OVERWORLD).addOptional(TFCBiomes.BUTTES.key())
            .addOptional(TFCBiomes.HOODOOS.key())
            .addOptional(TFCBiomes.MESAS.key())
            .addOptional(TFCBiomes.STAIR_STEP_CANYONS.key())
            .addOptional(TFCBiomes.WHORLED_CANYONS.key());

        tag(Tags.Biomes.IS_ICY).addOptional(TFCBiomes.ICE_SHEET.key())
            .addOptional(TFCBiomes.ICE_SHEET_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHORE.key())
            .addOptional(TFCBiomes.ICE_SHEET_TUYAS.key())
            .addOptional(TFCBiomes.ICE_SHEET_TUYAS_EDGE.key());

        tag(commonTagOf(Registries.BIOME, "is_lake")).addOptional(TFCBiomes.LAKE.key())
            .addOptional(TFCBiomes.MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.OCEANIC_MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.OLD_MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.PLATEAU_LAKE.key())
            .addOptional(TFCBiomes.RIFT_LAKE.key())
            .addOptional(TFCBiomes.TOWER_KARST_LAKE.key())
            .addOptional(TFCBiomes.VOLCANIC_MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.VOLCANIC_OCEANIC_MOUNTAIN_LAKE.key()).addOptional(TFCBiomes.MELTWATER_LAKE.key())
         .addOptional(TFCBiomes.SUBGLACIAL_LAKE.key());

        tag(Tags.Biomes.IS_MOUNTAIN).addOptional(TFCBiomes.COLLISIONAL_MOUNTAINS.key())
            .addOptional(TFCBiomes.EXTREME_DOLINE_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.MOUNTAINS.key())
            .addOptional(TFCBiomes.OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.OLD_MOUNTAINS.key())
            .addOptional(TFCBiomes.VOLCANIC_MOUNTAIN_ISLANDS.key());

        tag(Tags.Biomes.IS_OCEAN).addOptional(TFCBiomes.DEEP_OCEAN.key())
            .addOptional(TFCBiomes.DEEP_OCEAN_ATOLLS.key())
            .addOptional(TFCBiomes.DEEP_OCEAN_TRENCH.key())
            .addOptional(TFCBiomes.OCEAN.key())
            .addOptional(TFCBiomes.OCEAN_ATOLLS.key())
            .addOptional(TFCBiomes.OCEAN_REEF.key())
            .addOptional(TFCBiomes.OCEAN_RIDGE.key());

        tag(Tags.Biomes.IS_PLAINS).addOptional(TFCBiomes.BURREN_PLAINS.key())
            .addOptional(TFCBiomes.CENOTE_PLAINS.key())
            .addOptional(TFCBiomes.DOLINE_PLAINS.key())
            .addOptional(TFCBiomes.MUD_FLATS.key())
            .addOptional(TFCBiomes.PLAINS.key())
            .addOptional(TFCBiomes.SALT_FLATS.key())
            .addOptional(TFCBiomes.SHILIN_PLAINS.key())
            .addOptional(TFCBiomes.TOWER_KARST_PLAINS.key());

        tag(Tags.Biomes.IS_PLATEAU).addOptional(TFCBiomes.BURREN_PLATEAU.key())
            .addOptional(TFCBiomes.CENOTE_PLATEAU.key())
            .addOptional(TFCBiomes.DOLINE_PLATEAU.key())
            .addOptional(TFCBiomes.EXTREME_DOLINE_PLATEAU.key())
            .addOptional(TFCBiomes.PLATEAU.key())
            .addOptional(TFCBiomes.PLATEAU_LAKE.key())
            .addOptional(TFCBiomes.PLATEAU_WIDE.key())
            .addOptional(TFCBiomes.ROCKY_PLATEAU.key())
            .addOptional(TFCBiomes.SHILIN_PLATEAU.key());

        tag(Tags.Biomes.IS_RIVER).addTag(IS_RIVER);

        tag(Tags.Biomes.IS_SANDY).addOptional(TFCBiomes.BADLANDS.key())
            .addOptional(TFCBiomes.BURREN_BADLANDS.key())
            .addOptional(TFCBiomes.BURREN_BADLANDS_TALL.key())
            .addOptional(TFCBiomes.BUTTES.key())
            .addOptional(TFCBiomes.COASTAL_DUNES.key())
            .addOptional(TFCBiomes.DUNE_SEA.key())
            .addOptional(TFCBiomes.EMBAYMENTS.key())
            .addOptional(TFCBiomes.GRASSY_DUNES.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHORE.key())
            .addOptional(TFCBiomes.OLD_SHIELD_VOLCANO_SHORE.key())
            .addOptional(TFCBiomes.SALT_FLATS.key())
            .addOptional(TFCBiomes.SEA_STACKS.key())
            .addOptional(TFCBiomes.SETBACK_CLIFFS.key())
            .addOptional(TFCBiomes.SHIELD_VOLCANO_SHORE.key())
            .addOptional(TFCBiomes.SHORE.key())
            .addOptional(TFCBiomes.TERRACE_LOWER.key())
            .addOptional(TFCBiomes.TERRACE_UPPER.key())
            .addOptional(TFCBiomes.TIDAL_FLATS.key());

        tag(Tags.Biomes.IS_SHALLOW_OCEAN).addOptional(TFCBiomes.OCEAN.key())
            .addOptional(TFCBiomes.OCEAN_ATOLLS.key())
            .addOptional(TFCBiomes.OCEAN_REEF.key());

        tag(Tags.Biomes.IS_SNOWY).addOptional(TFCBiomes.DRUMLINS.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET.key())
            .addOptional(TFCBiomes.ICE_SHEET_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHORE.key())
            .addOptional(TFCBiomes.ICE_SHEET_TUYAS.key())
            .addOptional(TFCBiomes.ICE_SHEET_TUYAS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.INVERTED_PATTERNED_GROUND.key())
            .addOptional(TFCBiomes.KNOB_AND_KETTLE.key())
            .addOptional(TFCBiomes.PATTERNED_GROUND.key())
            .addOptional(TFCBiomes.STONE_CIRCLES.key())
            .addOptional(TFCBiomes.TUYAS.key()).addOptional(TFCBiomes.MELTWATER_LAKE.key())
         .addOptional(TFCBiomes.SUBGLACIAL_LAKE.key());

        tag(Tags.Biomes.IS_SNOWY_PLAINS).addOptional(TFCBiomes.ICE_SHEET.key())
            .addOptional(TFCBiomes.ICE_SHEET_EDGE.key())
            .addOptional(TFCBiomes.INVERTED_PATTERNED_GROUND.key())
            .addOptional(TFCBiomes.PATTERNED_GROUND.key())
            .addOptional(TFCBiomes.STONE_CIRCLES.key());

        tag(Tags.Biomes.IS_SPARSE_VEGETATION_OVERWORLD)
            .addTag(IS_BURREN)
            .addOptional(TFCBiomes.DRUMLINS.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET.key())
            .addOptional(TFCBiomes.ICE_SHEET_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHORE.key())
            .addOptional(TFCBiomes.ICE_SHEET_TUYAS.key())
            .addOptional(TFCBiomes.ICE_SHEET_TUYAS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.INVERTED_PATTERNED_GROUND.key())
            .addOptional(TFCBiomes.KNOB_AND_KETTLE.key())
            .addOptional(TFCBiomes.PATTERNED_GROUND.key())
            .addOptional(TFCBiomes.SALT_FLATS.key())
            .addOptional(TFCBiomes.STONE_CIRCLES.key())
            .addOptional(TFCBiomes.TUYAS.key())
            .addOptional(TFCBiomes.WHORLED_CANYONS.key());

        tag(Tags.Biomes.IS_STONY_SHORES)
            .addOptional(TFCBiomes.ROCKY_SHORES.key());

        tag(Tags.Biomes.IS_SWAMP).addOptional(TFCBiomes.INVERTED_PATTERNED_GROUND.key())
            .addOptional(TFCBiomes.LOWLANDS.key())
            .addOptional(TFCBiomes.PATTERNED_GROUND.key())
            .addOptional(TFCBiomes.SALT_MARSH.key())
            .addOptional(TFCBiomes.TIDAL_FLATS.key());

        //tag(Tags.Biomes.IS_TEMPERATE_OVERWORLD) Should anything be here??

        tag(Tags.Biomes.IS_WET_OVERWORLD).addOptional(TFCBiomes.LOWLANDS.key())
            .addOptional(TFCBiomes.SALT_MARSH.key())
            .addOptional(TFCBiomes.TIDAL_FLATS.key())
            .addTag(IS_KARST);

        tag(Tags.Biomes.IS_WINDSWEPT).addOptional(TFCBiomes.COASTAL_DUNES.key())
            .addOptional(TFCBiomes.DUNE_SEA.key())
            .addOptional(TFCBiomes.GRASSY_DUNES.key())
            .addOptional(TFCBiomes.SEA_STACKS.key())
            .addOptional(TFCBiomes.SETBACK_CLIFFS.key())
            .addOptional(TFCBiomes.WHORLED_CANYONS.key());

        tag(commonTagOf(Registries.BIOME, "is_volcanic"))
            .addTag(HAS_CINDER_CONES)
            .addTag(HAS_STRATOVOLCANOES)
            .addTag(HAS_TUYAS)
            .addTag(HAS_TUFF_CONES)
            .addTag(IS_SHIELD_VOLCANO);

        //=====TFC Tags=====//

        tag(tfcTagOf(Registries.BIOME, "is_coastal_cliffs")).addOptional(TFCBiomes.EMBAYMENTS.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHORE.key())
            .addOptional(TFCBiomes.ROCKY_SHORES.key())
            .addOptional(TFCBiomes.SEA_STACKS.key())
            .addOptional(TFCBiomes.SETBACK_CLIFFS.key())
            .addOptional(TFCBiomes.SHIELD_VOLCANO_SHORE.key())
            .addOptional(TFCBiomes.TERRACE_LOWER.key())
            .addOptional(TFCBiomes.TERRACE_UPPER.key())
            .addOptional(TFCBiomes.GUANO_ISLAND.key());

        tag(tfcTagOf(Registries.BIOME, "is_isolated_island")).addOptional(TFCBiomes.GUANO_ISLAND.key())
            .addOptional(TFCBiomes.SUNKEN_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.VOLCANIC_MOUNTAIN_ISLANDS.key())
            .addOptional(TFCBiomes.DEEP_OCEAN_ATOLLS.key())
            .addOptional(TFCBiomes.OCEAN_ATOLLS.key());

        tag(tfcTagOf(Registries.BIOME, "is_oceanic_mountains")).addOptional(TFCBiomes.GLACIALLY_CARVED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.OCEANIC_MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.VOLCANIC_OCEANIC_MOUNTAIN_LAKE.key());

        tag(tfcTagOf(Registries.BIOME, "is_continental_mountains")).addOptional(TFCBiomes.GLACIALLY_CARVED_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.MOUNTAINS.key())
            .addOptional(TFCBiomes.MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.VOLCANIC_MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.OLD_MOUNTAINS.key())
            .addOptional(TFCBiomes.OLD_MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.EXTREME_DOLINE_MOUNTAINS.key());

        tag(tfcTagOf(Registries.BIOME, "is_volcanic_mountains")).addOptional(TFCBiomes.GLACIALLY_CARVED_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.VOLCANIC_MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.VOLCANIC_OCEANIC_MOUNTAIN_LAKE.key());

        tag(tfcTagOf(Registries.BIOME, "is_nonvolcanic_mountains")).addOptional(TFCBiomes.GLACIALLY_CARVED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.OCEANIC_MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.OLD_MOUNTAINS.key())
            .addOptional(TFCBiomes.OLD_MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.EXTREME_DOLINE_MOUNTAINS.key());

        tag(tfcTagOf(Registries.BIOME, "is_salt_marsh")).addOptional(TFCBiomes.SALT_MARSH.key());

        tag(commonTagOf(Registries.BIOME, "is_surface_lake")).addOptional(TFCBiomes.LAKE.key())
            .addOptional(TFCBiomes.RIFT_LAKE.key())
            .addOptional(TFCBiomes.TOWER_KARST_LAKE.key()).addOptional(TFCBiomes.MELTWATER_LAKE.key());

        tag(commonTagOf(Registries.BIOME, "is_cave_lake")).addOptional(TFCBiomes.MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.OCEANIC_MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.OLD_MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.PLATEAU_LAKE.key())
            .addOptional(TFCBiomes.VOLCANIC_MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.VOLCANIC_OCEANIC_MOUNTAIN_LAKE.key()).addOptional(TFCBiomes.SUBGLACIAL_LAKE.key());

        tag(HAS_ATOLLS).addOptional(TFCBiomes.DEEP_OCEAN_ATOLLS.key())
            .addOptional(TFCBiomes.OCEAN_ATOLLS.key());

        tag(HAS_CINDER_CONES).addOptional(TFCBiomes.ACTIVE_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.CANYONS.key())
            .addOptional(TFCBiomes.DOLINE_CANYONS.key())
            .addOptional(TFCBiomes.RIFT_VALLEY.key())
            .addOptional(TFCBiomes.VOLCANIC_MOUNTAIN_ISLANDS.key());

        tag(HAS_PREDICTABLE_WINDS)
            .addTag(IS_OCEAN);

        tag(HAS_STRATOVOLCANOES).addOptional(TFCBiomes.GLACIALLY_CARVED_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIALLY_CARVED_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.OCEANIC_VOLCANIC_ARC.key())
            .addOptional(TFCBiomes.VOLCANIC_ISLAND.key())
            .addOptional(TFCBiomes.VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.VOLCANIC_MOUNTAIN_LAKE.key())
            .addOptional(TFCBiomes.VOLCANIC_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.VOLCANIC_OCEANIC_MOUNTAIN_LAKE.key());

        tag(HAS_TUFF_CONES).addOptional(TFCBiomes.ANCIENT_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.DORMANT_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.EXTINCT_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.GLACIATED_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.OLD_SHIELD_VOLCANO_SHORE.key())
            .addOptional(TFCBiomes.SHIELD_VOLCANO_SHORE.key())
            .addOptional(TFCBiomes.SUNKEN_SHIELD_VOLCANO.key());

        tag(HAS_TUYAS).addOptional(TFCBiomes.ICE_SHEET_TUYAS.key())
            .addOptional(TFCBiomes.ICE_SHEET_TUYAS_EDGE.key())
            .addOptional(TFCBiomes.TUYAS.key());

        tag(IS_BURREN).addOptional(TFCBiomes.BURREN_BADLANDS.key())
            .addOptional(TFCBiomes.BURREN_BADLANDS_TALL.key())
            .addOptional(TFCBiomes.BURREN_PLAINS.key())
            .addOptional(TFCBiomes.BURREN_PLATEAU.key())
            .addOptional(TFCBiomes.BURREN_ROCHE_MOUTONEE.key());

        tag(IS_CENOTE).addOptional(TFCBiomes.CENOTE_CANYONS.key())
            .addOptional(TFCBiomes.CENOTE_HIGHLANDS.key())
            .addOptional(TFCBiomes.CENOTE_HILLS.key())
            .addOptional(TFCBiomes.CENOTE_PLAINS.key())
            .addOptional(TFCBiomes.CENOTE_PLATEAU.key())
            .addOptional(TFCBiomes.CENOTE_ROLLING_HILLS.key());

        tag(IS_DOLINES).addOptional(TFCBiomes.DOLINE_CANYONS.key())
            .addOptional(TFCBiomes.DOLINE_HIGHLANDS.key())
            .addOptional(TFCBiomes.DOLINE_HILLS.key())
            .addOptional(TFCBiomes.DOLINE_PLAINS.key())
            .addOptional(TFCBiomes.DOLINE_PLATEAU.key())
            .addOptional(TFCBiomes.DOLINE_ROLLING_HILLS.key());

        tag(IS_EXTREME_DOLINES).addOptional(TFCBiomes.EXTREME_DOLINE_MOUNTAINS.key())
            .addOptional(TFCBiomes.EXTREME_DOLINE_PLATEAU.key());

        tag(IS_GLACIATED).addOptional(TFCBiomes.GLACIATED_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.GLACIATED_VOLCANIC_OCEANIC_MOUNTAINS.key());

        tag(IS_ICE_SHEET).addOptional(TFCBiomes.ICE_SHEET.key())
            .addOptional(TFCBiomes.ICE_SHEET_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC_MOUNTAINS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHORE.key())
            .addOptional(TFCBiomes.ICE_SHEET_TUYAS.key())
            .addOptional(TFCBiomes.ICE_SHEET_TUYAS_EDGE.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_MOUNTAINS.key())
            .addOptional(TFCBiomes.ICE_SHEET_VOLCANIC_OCEANIC_MOUNTAINS.key()).addOptional(TFCBiomes.SUBGLACIAL_LAKE.key());

        tag(IS_KARST)
            .addTag(IS_BURREN)
            .addTag(IS_CENOTE)
            .addTag(IS_DOLINES)
            .addTag(IS_SHILIN)
            .addTag(IS_TOWER_KARST);

        tag(IS_OCEAN).addOptional(TFCBiomes.COASTAL_DUNES.key())
            .addOptional(TFCBiomes.DEEP_OCEAN.key())
            .addOptional(TFCBiomes.DEEP_OCEAN_ATOLLS.key())
            .addOptional(TFCBiomes.DEEP_OCEAN_TRENCH.key())
            .addOptional(TFCBiomes.EMBAYMENTS.key())
            .addOptional(TFCBiomes.ICE_SHEET_OCEANIC.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHORE.key())
            .addOptional(TFCBiomes.OCEAN.key())
            .addOptional(TFCBiomes.OCEANIC_VOLCANIC_ARC.key())
            .addOptional(TFCBiomes.OCEAN_ATOLLS.key())
            .addOptional(TFCBiomes.OCEAN_REEF.key())
            .addOptional(TFCBiomes.OCEAN_RIDGE.key())
            .addOptional(TFCBiomes.OLD_SHIELD_VOLCANO_SHORE.key())
            .addOptional(TFCBiomes.ROCKY_SHORES.key())
            .addOptional(TFCBiomes.SEA_STACKS.key())
            .addOptional(TFCBiomes.SETBACK_CLIFFS.key())
            .addOptional(TFCBiomes.SHIELD_VOLCANO_SHORE.key())
            .addOptional(TFCBiomes.SHORE.key())
            .addOptional(TFCBiomes.TERRACE_LOWER.key())
            .addOptional(TFCBiomes.TERRACE_UPPER.key())
            .addOptional(TFCBiomes.TIDAL_FLATS.key());

        tag(IS_RIFT).addOptional(TFCBiomes.RIFT_LAKE.key())
            .addOptional(TFCBiomes.RIFT_VALLEY.key());

        tag(IS_RIVER).addOptional(TFCBiomes.RIVER.key())
            .addOptional(TFCBiomes.RIVER_VALLEY.key());

        tag(IS_SHIELD_VOLCANO).addOptional(TFCBiomes.ACTIVE_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.ANCIENT_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.DORMANT_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.EXTINCT_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.GLACIATED_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.ICE_SHEET_SHIELD_VOLCANO.key())
            .addOptional(TFCBiomes.OLD_SHIELD_VOLCANO_SHORE.key())
            .addOptional(TFCBiomes.SHIELD_VOLCANO_SHORE.key())
            .addOptional(TFCBiomes.SUNKEN_SHIELD_VOLCANO.key());

        tag(IS_SHILIN).addOptional(TFCBiomes.SHILIN_CANYONS.key())
            .addOptional(TFCBiomes.SHILIN_HIGHLANDS.key())
            .addOptional(TFCBiomes.SHILIN_HILLS.key())
            .addOptional(TFCBiomes.SHILIN_PLAINS.key())
            .addOptional(TFCBiomes.SHILIN_PLATEAU.key());

        tag(IS_TOWER_KARST).addOptional(TFCBiomes.TOWER_KARST_BAY.key())
            .addOptional(TFCBiomes.TOWER_KARST_CANYONS.key())
            .addOptional(TFCBiomes.TOWER_KARST_HIGHLANDS.key())
            .addOptional(TFCBiomes.TOWER_KARST_HILLS.key())
            .addOptional(TFCBiomes.TOWER_KARST_LAKE.key())
            .addOptional(TFCBiomes.TOWER_KARST_PLAINS.key());


    }
}
