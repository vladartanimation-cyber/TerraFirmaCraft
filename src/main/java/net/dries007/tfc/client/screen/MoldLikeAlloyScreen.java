/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.dries007.tfc.common.capabilities.TFCFluidHandlerItem;
import net.dries007.tfc.common.fluids.FluidHelpers;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.component.mold.IMold;
import net.dries007.tfc.common.container.MoldLikeAlloyContainer;
import net.dries007.tfc.config.TFCConfig;
import net.dries007.tfc.util.data.FluidHeat;
import net.dries007.tfc.util.tooltip.Tooltips;

import static net.dries007.tfc.client.screen.TFCContainerScreen.TextAlignment.*;

public class MoldLikeAlloyScreen extends TFCContainerScreen<MoldLikeAlloyContainer>
{
    public MoldLikeAlloyScreen(MoldLikeAlloyContainer container, Inventory playerInventory, Component name)
    {
        super(container, playerInventory, name, INVENTORY_1x1);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics)
    {
        super.extractLabels(graphics);

        // Metal and contents tooltip
        final IMold mold = IMold.get(menu.getTargetStack());
        if (mold != null)
        {
            final FluidStack fluid = mold.getFluidInTank(0);
            final FluidHeat metal = FluidHeat.get(fluid.getFluid());
            if (metal != null)
            {
                drawLine(graphics, fluid.getHoverName(), CENTER, 14);
                drawLine(graphics, Tooltips.fluidUnits(fluid.getAmount()), CENTER, 23);

                final float temperature = mold.getTemperature();
                final MutableComponent tooltip = TFCConfig.CLIENT.heatTooltipStyle.get().format(temperature);
                if (tooltip != null)
                {
                    drawLine(graphics, tooltip, CENTER, 56);
                }

                final ItemStack outputStack = this.menu.getInventory().getStackInSlot(0);
                final @Nullable ResourceHandler<FluidResource> outputFluidHandler = outputStack.isEmpty()
                    ? null
                    : ItemAccess.forStack(outputStack).getCapability(Capabilities.Fluid.ITEM);

                if (outputFluidHandler != null && !outputFluidHandler.isValid(0, FluidResource.of(fluid)))
                {
                    drawLine(graphics, Component.translatable("tfc.tooltip.mold.fluid_incompatible"), CENTER, 65);
                }
            }
        }
    }
}
