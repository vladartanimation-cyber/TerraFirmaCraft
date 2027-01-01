/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.fluids;

import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry.InteractionInformation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.Metal;

import static net.dries007.tfc.TerraFirmaCraft.MOD_ID;


@SuppressWarnings("unused")
public final class TFCFluids
{
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, MOD_ID);

    public static final int ALPHA_MASK = 0xFF000000;

    public static final Map<Metal, FluidHolder<MoltenFluid>> METALS = Helpers.mapOf(Metal.class, metal -> register(
        "metal/" + metal.getSerializedName(),
        () -> TFCBlocks.METAL_FLUIDS.get(metal).get(),
        () -> TFCItems.FLUID_BUCKETS.get(FluidId.asType(metal)).holder().unwrapKey().orElseThrow(),
        properties -> lavaLike(properties, "fluid.tfc.metal." + metal.getSerializedName(), metal.rarity()),
        (properties, block) -> new MoltenFluid(properties, block)
    ));

    public static final FluidHolder<MixingFluid> SALT_WATER = register(
        "salt_water",
        () -> TFCBlocks.SALT_WATER.get(),
        () -> TFCItems.FLUID_BUCKETS.get(FluidId.SALT_WATER).holder().unwrapKey().orElseThrow(),
        properties -> waterLike(properties, "fluid.tfc.salt_water"),
        (properties, block) -> new MixingFluid(properties, block, true)
    );

    public static final FluidHolder<MixingFluid> SPRING_WATER = register(
        "spring_water",
        () -> TFCBlocks.SPRING_WATER.get(),
        () -> TFCItems.FLUID_BUCKETS.get(FluidId.SPRING_WATER).holder().unwrapKey().orElseThrow(),
        properties -> waterLike(properties, "fluid.tfc.spring_water"),
        (properties, block) -> new MixingFluid(properties, block, true)
    );

    public static final DeferredHolder<Fluid, RiverWaterFluid> RIVER_WATER = FLUIDS.register("river_water", () ->
        new RiverWaterFluid(Fluid.Properties.of()
            .bucketItem(BuiltInRegistries.ITEM.getResourceKey(Items.WATER_BUCKET).orElseThrow())
            .soundEvent(SoundEvents.BUCKET_FILL)
            .dripParticle(ParticleTypes.DRIPPING_WATER)
            .applyExtendedWaterProperties()
            .adjacentPathType(PathType.WATER)
            .supportsBoating(true)
            .descriptionId("fluid.tfc.river_water"))
    );

    public static final Map<SimpleFluid, FluidHolder<MixingFluid>> SIMPLE_FLUIDS = Helpers.mapOf(SimpleFluid.class, fluid -> register(
        fluid.getId(),
        () -> TFCBlocks.SIMPLE_FLUIDS.get(fluid).get(),
        () -> TFCItems.FLUID_BUCKETS.get(FluidId.asType(fluid)).holder().unwrapKey().orElseThrow(),
        properties -> waterLike(properties, "fluid.tfc." + fluid.getId()),
        (properties, block) -> new MixingFluid(properties, block, false)
    ));

    public static final Map<DyeColor, FluidHolder<MixingFluid>> COLORED_FLUIDS = Helpers.mapOf(DyeColor.class, color -> register(
        color.getName() + "_dye",
        () -> TFCBlocks.COLORED_FLUIDS.get(color).get(),
        () -> TFCItems.FLUID_BUCKETS.get(FluidId.asType(color)).holder().unwrapKey().orElseThrow(),
        properties -> waterLike(properties, "fluid.tfc." + color.getName() + "_dye"),
        (properties, block) -> new MixingFluid(properties, block, false)
    ));

    private static void lavaLike(Fluid.Properties properties, String descriptionId, Rarity rarity)
    {
        properties.applyExtendedLavaProperties()
            .dripParticle(ParticleTypes.DRIPPING_LAVA)
            .explosionResistance(100f)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)
            .lightEmission(15)
            .pathType(PathType.LAVA)
            .adjacentPathType(PathType.LAVA)
            .descriptionId(descriptionId)
            .rarity(rarity)
            .fallDistanceMultiplier(0f)
            .randomTicking();
    }

    private static void waterLike(Fluid.Properties properties, String descriptionId)
    {
        properties.applyExtendedWaterProperties()
            .dripParticle(ParticleTypes.DRIPPING_WATER)
            .explosionResistance(100f)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
            .adjacentPathType(PathType.WATER)
            .descriptionId(descriptionId)
            .fallDistanceMultiplier(0f);
    }

    private static <F extends FlowingFluid> FluidHolder<F> register(
        String name,
        Supplier<? extends LiquidBlock> block,
        Supplier<ResourceKey<Item>> bucket,
        Consumer<Fluid.Properties> configure,
        BiFunction<Fluid.Properties, Supplier<? extends LiquidBlock>, F> factory
    )
    {
        final DeferredHolder<Fluid, F> fluid = FLUIDS.register(name, () -> {
            final Fluid.Properties properties = Fluid.Properties.of()
                .bucketItem(bucket.get())
                .soundEvent(SoundEvents.BUCKET_FILL);
            configure.accept(properties);
            return factory.apply(properties, block);
        });
        return new FluidHolder<>(fluid);
    }

    public static void registerFluidInteractions()
    {
        // TFC water types still produce vanilla blocks; ForgeEventHandler replaces them with TFC rock.
        FluidInteractionRegistry.addInteraction(Fluids.LAVA, new InteractionInformation(
            SALT_WATER.getSource(),
            state -> state.isSource() ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState()));
        FluidInteractionRegistry.addInteraction(Fluids.LAVA, new InteractionInformation(
            SPRING_WATER.getSource(),
            state -> state.isSource() ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState()));
    }
}
