/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.capabilities;

import java.util.Arrays;
import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.transfer.ItemAccessResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.dries007.tfc.common.capabilities.TFCFluidHandlerItem;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.common.component.TFCComponents;
import net.dries007.tfc.common.component.block.Barrel;
import net.dries007.tfc.common.component.fluid.FluidContainerHandler;
import net.dries007.tfc.common.component.heat.HeatCapability;
import net.dries007.tfc.common.component.heat.HeatComponent;
import net.dries007.tfc.common.component.heat.HeatDefinition;
import net.dries007.tfc.common.component.heat.IHeat;
import net.dries007.tfc.common.component.food.FoodCapability;
import net.dries007.tfc.common.component.food.FoodTraits;
import net.dries007.tfc.common.component.mold.IMold;
import net.dries007.tfc.common.component.mold.Mold;
import net.dries007.tfc.common.component.mold.Vessel;
import net.dries007.tfc.common.items.FluidContainerItem;
import net.dries007.tfc.common.items.LampBlockItem;
import net.dries007.tfc.common.items.MoldItem;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.common.items.VesselItem;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.Metal;

public final class ItemCapabilities
{
    /**
     * This is a capability provided by items that have custom heating behavior. It is not necessary to provide for the majority
     * of items that have a capability attached via {@link HeatDefinition}, and users <strong>should not query</strong> this capability
     * directly, rather, use {@link HeatCapability#get(ItemStack)} which handles fallback providers.
     * <p>
     * Any item providing this capability <strong>must</strong> also expose a {@link HeatComponent} via {@link TFCComponents#HEAT}, typically
     * via a default item value.
     *
     * @see HeatCapability#get(ItemStack)
     */
    public static final ItemCapability<IHeat, @Nullable Void> HEAT = ItemCapability.createVoid(Helpers.identifier("heat"), IHeat.class);

    /**
     * This is a capability provided by molds and mold-like containers that wish to expose a joint heat and fluid handler capability. It
     * is mostly provided for convenience for the implementation of mold and vessel interoperability.
     */
    public static final ItemCapability<IMold, @Nullable Void> MOLD = ItemCapability.createVoid(Helpers.identifier("mold"), IMold.class);

    /** TFC's internal convenience view for mold-like and component-backed containers. */
    public static final ItemCapability<TFCFluidHandlerItem, @Nullable Void> FLUID =
        ItemCapability.createVoid(Helpers.identifier("fluid"), TFCFluidHandlerItem.class);

    /** Standard NeoForge transfer capability used by automation and other mods. */
    public static final ItemCapability<ResourceHandler<FluidResource>, ItemAccess> FLUID_ITEM = Capabilities.Fluid.ITEM;
    public static final ItemCapability<ResourceHandler<ItemResource>, ItemAccess> ITEM = Capabilities.Item.ITEM;


    public static void register(RegisterCapabilitiesEvent event)
    {
        final ItemLike[] molds = Stream.concat(
            TFCItems.MOLDS.values().stream(),
            Stream.of(
                TFCItems.BELL_MOLD,
                TFCItems.FIRE_INGOT_MOLD
            )
        ).toArray(ItemLike[]::new);

        event.registerItem(MOLD, ItemCapabilities::forMold, molds);
        event.registerItem(HEAT, ItemCapabilities::forMold, molds);
        event.registerItem(FLUID, ItemCapabilities::forMold, molds);
        event.registerItem(FLUID_ITEM, (stack, access) -> ItemCapabilities.forMold(stack, null), molds);

        final ItemLike[] vessels = Stream.concat(
            TFCItems.GLAZED_VESSELS.values().stream(),
            Stream.of(TFCItems.VESSEL)
        ).toArray(ItemLike[]::new);

        event.registerItem(MOLD, ItemCapabilities::forVessel, vessels);
        event.registerItem(HEAT, ItemCapabilities::forVessel, vessels);
        event.registerItem(FLUID, ItemCapabilities::forVessel, vessels);
        event.registerItem(FLUID_ITEM, (stack, access) -> ItemCapabilities.forVessel(stack, null), vessels);
        event.registerItem(ITEM, ItemCapabilities::forVesselItems, vessels);

        final ItemLike[] barrels = TFCBlocks.WOODS.values()
            .stream()
            .map(m -> m.get(Wood.BlockType.BARREL).asItem())
            .toArray(ItemLike[]::new);

        event.registerItem(FLUID, (stack, context) -> new Barrel(stack), barrels);
        event.registerItem(FLUID_ITEM, (stack, access) -> new Barrel(stack), barrels);

        final ItemLike[] lamps = Arrays.stream(Metal.values())
            .filter(m -> Metal.BlockType.LAMP.has(m))
            .map(m -> TFCBlocks.METALS.get(m).get(Metal.BlockType.LAMP))
            .toArray(ItemLike[]::new);

        event.registerItem(FLUID, ItemCapabilities::forLamp, lamps);
        event.registerItem(FLUID_ITEM, (stack, access) -> ItemCapabilities.forLamp(stack, null), lamps);

        event.registerItem(FLUID, ItemCapabilities::forBucket,
            TFCItems.JUG,
            TFCItems.WOODEN_BUCKET,
            TFCItems.RED_STEEL_BUCKET,
            TFCItems.BLUE_STEEL_BUCKET,
            TFCItems.HEMATITIC_GLASS_BOTTLE,
            TFCItems.OLIVINE_GLASS_BOTTLE,
            TFCItems.SILICA_GLASS_BOTTLE,
            TFCItems.VOLCANIC_GLASS_BOTTLE);
        event.registerItem(FLUID_ITEM, (stack, access) -> ItemCapabilities.forBucket(stack, null),
            TFCItems.JUG,
            TFCItems.WOODEN_BUCKET,
            TFCItems.RED_STEEL_BUCKET,
            TFCItems.BLUE_STEEL_BUCKET,
            TFCItems.HEMATITIC_GLASS_BOTTLE,
            TFCItems.OLIVINE_GLASS_BOTTLE,
            TFCItems.SILICA_GLASS_BOTTLE,
            TFCItems.VOLCANIC_GLASS_BOTTLE);
    }

    public static @Nullable IMold forMold(ItemStack stack, @Nullable Void context)
    {
        return stack.getItem() instanceof MoldItem item ? new Mold(stack, item.containerInfo()) : null;
    }

    public static @Nullable Vessel forVessel(ItemStack stack, @Nullable Void context)
    {
        return stack.getItem() instanceof VesselItem item ? new Vessel(stack, item.containerInfo()) : null;
    }

    private static @Nullable ResourceHandler<ItemResource> forVesselItems(ItemStack stack, ItemAccess access)
    {
        return stack.getItem() instanceof VesselItem ? new VesselItemResourceHandler(access) : null;
    }

    /**
     * ResourceHandler view over a vessel's item slots. ItemAccessResourceHandler applies updates transactionally
     * to the component-bearing vessel stack, while this adapter preserves TFC's hidden preserved-food trait.
     */
    private static final class VesselItemResourceHandler extends ItemAccessResourceHandler<ItemResource>
    {
        private VesselItemResourceHandler(ItemAccess access)
        {
            super(access, net.dries007.tfc.common.component.mold.VesselComponent.SLOTS);
        }

        private @Nullable Vessel vessel(ItemResource container)
        {
            return ItemCapabilities.forVessel(container.toStack(1), null);
        }

        @Override
        protected ItemResource getResourceFrom(ItemResource accessResource, int index)
        {
            final Vessel vessel = vessel(accessResource);
            if (vessel == null || !vessel.isInventory()) return ItemResource.EMPTY;
            final ItemStack content = FoodCapability.removeTrait(vessel.getStackInSlot(index).copy(), FoodTraits.PRESERVED);
            return ItemResource.of(content);
        }

        @Override
        protected int getAmountFrom(ItemResource accessResource, int index)
        {
            final Vessel vessel = vessel(accessResource);
            return vessel == null || !vessel.isInventory() ? 0 : vessel.getStackInSlot(index).getCount();
        }

        @Override
        protected ItemResource update(ItemResource accessResource, int index, ItemResource newResource, int newAmount)
        {
            final ItemStack container = accessResource.toStack(1);
            final Vessel vessel = ItemCapabilities.forVessel(container, null);
            if (vessel == null || !vessel.isInventory()) return ItemResource.EMPTY;
            vessel.setStackInSlot(index, newResource.toStack(newAmount));
            return ItemResource.of(container);
        }

        @Override
        protected int getCapacity(int index, ItemResource resource)
        {
            final Vessel vessel = vessel(itemAccess.getResource());
            if (vessel == null || !vessel.isInventory()) return 0;
            final int capacity = vessel.containerInfo().slotCapacity();
            return resource.isEmpty() ? capacity : Math.min(capacity, resource.getMaxStackSize());
        }

        @Override
        public boolean isValid(int index, ItemResource resource)
        {
            final Vessel vessel = vessel(itemAccess.getResource());
            return vessel != null && vessel.isInventory()
                && (resource.isEmpty() || vessel.containerInfo().canContainItem(resource.toStack()));
        }
    }

    public static @Nullable FluidContainerHandler forLamp(ItemStack stack, @Nullable Void context)
    {
        // Lamps need their own case since LampBlockItem isn't and can't be a FluidContainerItem
        return stack.getItem() instanceof LampBlockItem item ? new FluidContainerHandler(stack, item.containerInfo()) : null;
    }

    public static @Nullable FluidContainerHandler forBucket(ItemStack stack, @Nullable Void context)
    {
        return stack.getItem() instanceof FluidContainerItem item ? new FluidContainerHandler(stack, item.containerInfo()) : null;
    }
}
