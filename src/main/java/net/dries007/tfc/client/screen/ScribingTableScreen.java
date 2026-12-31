/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.screen;

import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.container.ScribingTableContainer;
import net.dries007.tfc.network.ScribingTablePacket;
import net.dries007.tfc.util.Helpers;

public class ScribingTableScreen extends ItemCombinerScreen<ScribingTableContainer>
{
    private static final Identifier TEXTURE = Helpers.identifier("textures/gui/scribing_table.png");
    // Time in ticks
    private static final float ITEM_ROTATE_TIME = 50f;

    private EditBox name;
    private List<Item> valid;
    private int currentIndex = 0;
    private float currentTime = 0f;

    public ScribingTableScreen(ScribingTableContainer container, Inventory playerInv, Component name)
    {
        super(container, playerInv, name, TEXTURE);
        this.titleLabelX = 60;
        valid = List.of();
    }

    @Override
    protected void subInit()
    {
        name = new EditBox(font, leftPos + 62, topPos + 24, 103, 12, Component.translatable("container.repair"));
        name.setCanLoseFocus(false);
        name.setTextColor(-1);
        name.setTextColorUneditable(-1);
        name.setBordered(false);
        name.setMaxLength(50);
        name.setResponder(this::onNameChanged);
        name.setValue("");
        addWidget(name);
        setInitialFocus(name);
        name.setEditable(false);
        // Should this be done here?
        valid = Stream.concat(Helpers.allItems(TFCTags.Items.SCRIBING_INK), Helpers.allFluids(TFCTags.Fluids.USABLE_IN_SCRIBING_TABLE).map(fluid -> BuiltInRegistries.ITEM.getValue(fluid.getBucket()))).toList();
    }

    @Override
    public void resize(int width, int height)
    {
        String text = name.getValue();
        super.resize(width, height);
        name.setValue(text);
        if (menu.getSlot(0).hasItem())
        {
            setFocused(name);
            name.setEditable(true);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event)
    {
        if (event.isEscape())
        {
            minecraft.player.closeContainer();
        }
        return name.keyPressed(event) || name.canConsumeInput() || super.keyPressed(event);
    }

    private void onNameChanged(String text)
    {
        if (!text.isEmpty())
        {
            Slot slot = menu.getSlot(AnvilMenu.INPUT_SLOT);
            if (slot.hasItem() && !slot.getItem().has(DataComponents.CUSTOM_NAME) && text.equals(slot.getItem().getHoverName().getString()))
            {
                text = "";
            }

            menu.setItemName(text);
            ClientPacketDistributor.sendToServer(new ScribingTablePacket(text));
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics)
    {
        super.extractLabels(graphics);
        if (menu.getSlot(0).hasItem())
        {
            Component component = null;
            if (!menu.getSlot(1).hasItem())
            {
                component = Component.translatable("tfc.tooltip.scribing_table.missing_ink");
            }
            else if (!ScribingTableContainer.isInkInput(menu.getSlot(1).getItem()))
            {
                component = Component.translatable("tfc.tooltip.scribing_table.invalid_ink");
            }
            if (component != null)
            {
                int k = this.imageWidth - 8 - this.font.width(component) - 2;
                graphics.fill(k - 2, 67, this.imageWidth - 8, 79, 1325400064);
                graphics.text(font, component, k, 69, 0xFFFF0060, false);
            }
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics)
    {
        super.extractBackground(graphics);
        this.currentTime += graphics.partialTicks();
        if (this.currentTime > ITEM_ROTATE_TIME)
        {
            this.currentTime = this.currentTime % ITEM_ROTATE_TIME;
            this.currentIndex = (this.currentIndex + 1) % valid.size();
        }

        Slot itemSlot = menu.getSlot(0);
        Slot inkSlot = menu.getSlot(1);
        if (itemSlot.hasItem())
        {
            //graphics.blitSprite(TEXT_FIELD_SPRITE, this.leftPos + 59, this.topPos + 20, 110, 16);
            graphics.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos + 59, this.topPos + 20, 0f, 166f, 110, 16, 256, 256);
            if (!ScribingTableContainer.isInkInput(inkSlot.getItem()))
            {
                extractErrorIcon(graphics, leftPos, topPos);
            }
        }
        else
        {
            graphics.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos + 59, this.topPos + 20, 0f, 182f, 110, 16, 256, 256);
        }

        if (!inkSlot.hasItem())
        {
            graphics.item(valid.get(this.currentIndex).getDefaultInstance(), this.leftPos + 76, this.topPos + 47);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics)
    {
        super.extractRenderState(graphics);
        name.extractRenderState(graphics);

        final Slot hoveredSlot = getRawHoveredSlot();
        if (hoveredSlot != null && hoveredSlot.index == 1 && !hoveredSlot.hasItem())
        {
            final ItemStack hintItem = valid.get(this.currentIndex).getDefaultInstance();
            graphics.setTooltipForNextFrame(this.font,
                hintItem.getTooltipLines(Item.TooltipContext.EMPTY, null, TooltipFlag.NORMAL),
                hintItem.getTooltipImage(), hintItem, graphics.mouseX(), graphics.mouseY(), null, 0);
        }
    }

    @Override
    public void slotChanged(AbstractContainerMenu menu, int slot, ItemStack stack)
    {
        if (slot == 0)
        {
            name.setValue(stack.isEmpty() ? "" : stack.getHoverName().getString());
            name.setEditable(!stack.isEmpty());
            setFocused(name);
        }
    }

    @Override
    protected void extractErrorIcon(GuiGraphicsExtractor graphics, int xo, int yo)
    {
        if ((this.menu.getSlot(0).hasItem() || this.menu.getSlot(1).hasItem()) && !this.menu.getSlot(this.menu.getResultSlot()).hasItem())
        {
            // copied from anvil... we may not have the texture?
            graphics.blit(GuiPipeline.TEXTURED, TEXTURE, xo + 99, yo + 45, (float) this.imageWidth, 0f, 28, 21, 256, 256);
        }
    }
}
