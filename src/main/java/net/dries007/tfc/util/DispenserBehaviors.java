/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.util;

import java.util.List;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
import net.minecraft.core.dispenser.IgniteDispenseBehavior;
import net.minecraft.core.dispenser.PlaceBoatDispenseBehavior;
import net.minecraft.core.dispenser.PlaceMinecartDispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.dries007.tfc.TerraFirmaCraft;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blockentities.QuernBlockEntity;
import net.dries007.tfc.common.blocks.devices.QuernBlock;
import net.dries007.tfc.common.fluids.FluidHelpers;
import net.dries007.tfc.common.items.FluidContainerItem;
import net.dries007.tfc.config.TFCConfig;
import net.dries007.tfc.util.events.StartFireEvent;

/**
 * TFC's custom dispenser actions.
 *
 * Minecraft 26.4 stores dispenser behavior on the item through the
 * DISPENSE_BEHAVIOR data component. Custom behavior types are registered as
 * codecs and attached to items as inline behavior lists.
 */
public final class DispenserBehaviors
{
    public static final FluidContainerBehavior FLUID_CONTAINER = FluidContainerBehavior.INSTANCE;
    public static final ChestBehavior CHEST = ChestBehavior.INSTANCE;
    public static final HandstoneBehavior HANDSTONE = HandstoneBehavior.INSTANCE;
    public static final FlintAndSteelBehavior FLINT_AND_STEEL = FlintAndSteelBehavior.INSTANCE;

    private static final DeferredRegister<MapCodec<? extends DispenseBehavior>> BEHAVIORS =
        DeferredRegister.create(Registries.DISPENSE_BEHAVIOR_TYPE, TerraFirmaCraft.MOD_ID);

    static
    {
        BEHAVIORS.register("fluid_container", () -> FluidContainerBehavior.CODEC);
        BEHAVIORS.register("chest", () -> ChestBehavior.CODEC);
        BEHAVIORS.register("handstone", () -> HandstoneBehavior.CODEC);
        BEHAVIORS.register("flint_and_steel", () -> FlintAndSteelBehavior.CODEC);
    }

    private DispenserBehaviors() {}

    /**
     * Registers custom dispenser behavior codecs through NeoForge's mod event bus,
     * before the built-in behavior-type registry is frozen.
     */
    public static void register(IEventBus modEventBus)
    {
        BEHAVIORS.register(modEventBus);
    }

    /**
     * Adds an inline sequence of dispenser behaviors to an item's default components.
     */
    public static Item.Properties withBehaviors(Item.Properties properties, DispenseBehavior... behaviors)
    {
        return properties.component(DataComponents.DISPENSE_BEHAVIOR, Holder.direct(List.of(behaviors)));
    }

    public static final class FluidContainerBehavior implements DispenseBehavior
    {
        private static final FluidContainerBehavior INSTANCE = new FluidContainerBehavior();
        private static final MapCodec<FluidContainerBehavior> CODEC = MapCodec.unit(INSTANCE);

        private FluidContainerBehavior() {}

        @Override
        public MapCodec<FluidContainerBehavior> codec()
        {
            return CODEC;
        }

        @Override
        public DispenseResult execute(BlockSource source, ItemStack dispensed)
        {
            if (!(dispensed.getItem() instanceof FluidContainerItem item))
            {
                return DispenseResult.stoppingFailure();
            }

            final Direction facing = source.state().getValue(DispenserBlock.FACING);
            final BlockPos pos = source.pos().relative(facing);
            final ItemStack[] result = {dispensed};

            final boolean transferred = FluidHelpers.transferBetweenWorldAndItem(
                dispensed,
                source.level(),
                pos,
                null,
                (newOriginalStack, newContainerStack) -> {
                    result[0] = newOriginalStack;
                    if (!newContainerStack.isEmpty())
                    {
                        final ItemStack leftover = source.blockEntity().insertItem(newContainerStack);
                        if (!leftover.isEmpty())
                        {
                            DropItemDispenseBehavior.spawnItem(source, leftover);
                        }
                    }
                },
                item.canPlaceLiquidsInWorld(),
                item.canPlaceSourceBlocks(),
                false
            );

            return transferred ? DispenseResult.success(result[0]) : DispenseResult.stoppingFailure();
        }
    }

    public static final class ChestBehavior implements DispenseBehavior
    {
        private static final ChestBehavior INSTANCE = new ChestBehavior();
        private static final MapCodec<ChestBehavior> CODEC = MapCodec.unit(INSTANCE);

        private ChestBehavior() {}

        @Override
        public MapCodec<ChestBehavior> codec()
        {
            return CODEC;
        }

        @Override
        public DispenseResult execute(BlockSource source, ItemStack dispensed)
        {
            final BlockPos targetPos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
            for (AbstractChestedHorse horse : source.level().getEntitiesOfClass(AbstractChestedHorse.class, new AABB(targetPos), entity -> entity.isAlive() && !entity.hasChest()))
            {
                if (horse.isTamed() && horse.getSlot(499).set(dispensed))
                {
                    dispensed.shrink(1);
                    return DispenseResult.success(dispensed);
                }
            }
            return DispenseResult.stoppingFailure();
        }
    }

    public static final class HandstoneBehavior implements DispenseBehavior
    {
        private static final HandstoneBehavior INSTANCE = new HandstoneBehavior();
        private static final MapCodec<HandstoneBehavior> CODEC = MapCodec.unit(INSTANCE);

        private HandstoneBehavior() {}

        @Override
        public MapCodec<HandstoneBehavior> codec()
        {
            return CODEC;
        }

        @Override
        public DispenseResult execute(BlockSource source, ItemStack dispensed)
        {
            if (Helpers.isItem(dispensed, TFCTags.Items.QUERN_HANDSTONES))
            {
                final BlockPos targetPos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                if (source.level().getBlockState(targetPos).getBlock() instanceof QuernBlock && source.level().getBlockEntity(targetPos) instanceof QuernBlockEntity quern && !quern.hasHandstone())
                {
                    final ItemStack remainder = quern.getInventory().insertItem(QuernBlockEntity.SLOT_HANDSTONE, dispensed, false);
                    if (remainder.getCount() < dispensed.getCount())
                    {
                        return DispenseResult.success(remainder);
                    }
                }
            }
            return DispenseResult.stoppingFailure();
        }
    }

    public static final class FlintAndSteelBehavior implements DispenseBehavior
    {
        private static final FlintAndSteelBehavior INSTANCE = new FlintAndSteelBehavior();
        private static final MapCodec<FlintAndSteelBehavior> CODEC = MapCodec.unit(INSTANCE);

        private FlintAndSteelBehavior() {}

        @Override
        public MapCodec<FlintAndSteelBehavior> codec()
        {
            return CODEC;
        }

        @Override
        public DispenseResult execute(BlockSource source, ItemStack dispensed)
        {
            final ServerLevel level = source.level();
            final Direction facing = source.state().getValue(DispenserBlock.FACING);
            final BlockPos pos = source.pos().relative(facing);
            final var state = level.getBlockState(pos);
            if (TFCConfig.SERVER.dispenserEnableLighting.get() && StartFireEvent.startFire(level, pos, state, facing.getOpposite(), null, dispensed, StartFireEvent.FireStrength.STRONG, 1))
            {
                dispensed.hurtAndBreak(1, level, null, item -> {});
                return DispenseResult.success(dispensed);
            }
            return DispenseResult.failure();
        }
    }

    /**
     * Behavior used after TFC's custom flint-and-steel logic fails.
     */
    public static DispenseBehavior vanillaIgniteFallback()
    {
        return IgniteDispenseBehavior.INSTANCE;
    }

    /**
     * The TFC boat item carries its entity through the entity_data component,
     * so Minecraft's built-in boat behavior can place the wood-specific variant.
     */
    public static DispenseBehavior boatBehavior()
    {
        return PlaceBoatDispenseBehavior.INSTANCE;
    }

    /**
     * The TFC minecart item carries its entity through the entity_data component,
     * so Minecraft's built-in minecart behavior can place all TFC cart variants.
     */
    public static DispenseBehavior minecartBehavior()
    {
        return PlaceMinecartDispenseBehavior.INSTANCE;
    }
}
