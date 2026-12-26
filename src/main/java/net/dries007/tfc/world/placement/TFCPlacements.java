/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.placement;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.dries007.tfc.util.registry.RegistryHolder;

import static net.dries007.tfc.TerraFirmaCraft.*;


@SuppressWarnings("unused")
public final class TFCPlacements
{
    public static final DeferredRegister<MapCodec<? extends PlacementModifier>> PLACEMENT_MODIFIERS = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, MOD_ID);

    public static final Id<FlatEnoughPlacement> FLAT_ENOUGH = register("flat_enough", FlatEnoughPlacement.CODEC);
    public static final Id<UndergroundPlacement> UNDERGROUND = register("underground", UndergroundPlacement.CODEC);
    public static final Id<BoundedCarvingMaskPlacement> CARVING_MASK = register("carving_mask", BoundedCarvingMaskPlacement.CODEC);
    public static final Id<ClimatePlacement> CLIMATE = register("climate", ClimatePlacement.CODEC);
    public static final Id<IntertidalPlacement> INTERTIDAL = register("intertidal", IntertidalPlacement.CODEC);
    public static final Id<CinderConePlacement> VOLCANO = register("volcano", CinderConePlacement.CODEC);
    public static final Id<TuffRingPlacement> TUFF_RING = register("tuff_cone", TuffRingPlacement.CODEC);
    public static final Id<TuyaPlacement> TUYA = register("tuya", TuyaPlacement.CODEC);
    public static final Id<StratovolcanoPlacement> STRATOVOLCANO = register("stratovolcano", StratovolcanoPlacement.CODEC);
    public static final Id<AtollPlacement> ATOLL = register("atoll", AtollPlacement.CODEC);
    public static final Id<NearFluidPlacement> NEAR_FLUID = register("near_fluid", NearFluidPlacement.CODEC);
    public static final Id<ShallowWaterPlacement> SHALLOW_WATER = register("shallow_water", ShallowWaterPlacement.CODEC);
    public static final Id<OnTopPlacement> ON_TOP = register("on_top", OnTopPlacement.CODEC);
    public static final Id<NoSolidNeighborsPlacement> NO_SOLID_NEIGHBORS = register("no_solid_neighbors", NoSolidNeighborsPlacement.CODEC);
    public static final Id<OceanRidgePlacement> OCEAN_RIDGE = register("ocean_ridge", OceanRidgePlacement.CODEC);

    private static <C extends PlacementModifier> Id<C> register(String name, MapCodec<C> codec)
    {
        return new Id<>(PLACEMENT_MODIFIERS.register(name, () -> codec));
    }

    public record Id<T extends PlacementModifier>(DeferredHolder<MapCodec<? extends PlacementModifier>, MapCodec<T>> holder)
        implements RegistryHolder<MapCodec<? extends PlacementModifier>, MapCodec<T>> {}
}
