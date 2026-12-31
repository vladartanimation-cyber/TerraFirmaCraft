/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.capabilities;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** Fluid handler view for an item-backed TFC container. */
public interface TFCFluidHandlerItem extends TFCFluidHandler
{
    ItemStack getContainer();

    /**
     * Adapts a fluid capability queried from an ItemAccess while retaining the mutated stack
     * for the post-transfer callback used by TFC items.
     */
    static TFCFluidHandlerItem wrap(ResourceHandler<FluidResource> handler, ItemStack container)
    {
        if (handler instanceof TFCFluidHandlerItem tfc)
        {
            return tfc;
        }
        final TFCFluidHandler delegate = TFCFluidHandler.wrap(handler);
        return new TFCFluidHandlerItem()
        {
            @Override
            public ItemStack getContainer()
            {
                return container;
            }

            @Override
            public int size()
            {
                return delegate.size();
            }

            @Override
            public FluidResource getResource(int index)
            {
                return delegate.getResource(index);
            }

            @Override
            public long getAmountAsLong(int index)
            {
                return delegate.getAmountAsLong(index);
            }

            @Override
            public long getCapacityAsLong(int index, FluidResource resource)
            {
                return delegate.getCapacityAsLong(index, resource);
            }

            @Override
            public boolean isValid(int index, FluidResource resource)
            {
                return delegate.isValid(index, resource);
            }

            @Override
            public int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
            {
                return delegate.insert(index, resource, amount, transaction);
            }

            @Override
            public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
            {
                return delegate.extract(index, resource, amount, transaction);
            }

            @Override
            public ResourceHandler<FluidResource> getFluidResourceHandler()
            {
                return delegate.getFluidResourceHandler();
            }
        };
    }
}
