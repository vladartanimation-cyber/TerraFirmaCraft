/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

import net.dries007.tfc.util.Helpers;

import static net.dries007.tfc.client.screen.TFCContainerScreen.TextAlignment.*;

public class TFCContainerScreen<C extends AbstractContainerMenu> extends AbstractContainerScreen<C>
{
    public static final Identifier INVENTORY_1x1 = Helpers.identifier("textures/gui/single_inventory.png");
    public static final Identifier INVENTORY_2x2 = Helpers.identifier("textures/gui/small_inventory.png");

    protected final Identifier texture;
    protected final Inventory playerInventory;

    public enum TextAlignment
    {
        LEFT,
        CENTER,
        RIGHT
    }

    public TFCContainerScreen(C container, Inventory playerInventory, Component name, Identifier texture)
    {
        this(container, playerInventory, name, texture, 176, 166);
    }

    public TFCContainerScreen(C container, Inventory playerInventory, Component name, Identifier texture, int imageHeight)
    {
        this(container, playerInventory, name, texture, 176, imageHeight);
    }

    public TFCContainerScreen(C container, Inventory playerInventory, Component name, Identifier texture, int imageWidth, int imageHeight)
    {
        super(container, playerInventory, name, imageWidth, imageHeight);
        this.texture = texture;
        this.playerInventory = playerInventory;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics)
    {
        super.extractBackground(graphics);
        drawDefaultBackground(graphics);
    }

    protected void drawDefaultBackground(GuiGraphicsExtractor graphics)
    {
        graphics.blit(GuiPipeline.TEXTURED, texture, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
    }


    /**
     * Use to draw a line with a particular text alignment and a y offset
     */

    protected void drawLine(GuiGraphicsExtractor graphics, Component text, TextAlignment alignment, int y)
    {
        drawLine(graphics, text, alignment, 0x404040, y);
    }

    /**
     * Use to draw a line with a particular text alignment with a color and y offset
     */
    protected void drawLine(GuiGraphicsExtractor graphics, Component text, TextAlignment alignment, int color, int y)
    {
        drawLine(graphics, text, alignment, color, 0, y);
    }

    /**
     * Use to draw a line with a particular text alignment with a color and x and y offsets
     * x is counted from the right with right alignment
     * color will be ignored if -1
     */
    protected void drawLine(GuiGraphicsExtractor graphics, Component text, TextAlignment alignment, int color, int x, int y)
    {
        if (alignment == RIGHT)
        {
            x *= -1;
        }
        if (color == -1)
        {
            color = 0x404040;
        }
        switch (alignment)
        {
            case LEFT -> x += 8;
            case CENTER -> x += (imageWidth - font.width(text)) / 2;
            default -> x += imageWidth - font.width(text) - 8;
        }
        graphics.text(font, text, x, y, 0xFF000000 | color, false);
    }

    public Inventory getPlayerInventory()
    {
        return playerInventory;
    }
}