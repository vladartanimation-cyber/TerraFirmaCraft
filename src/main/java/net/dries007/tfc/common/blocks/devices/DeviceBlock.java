/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.blocks.devices;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ProblemReporter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.dries007.tfc.common.blockentities.InventoryBlockEntity;
import net.dries007.tfc.common.blocks.EntityBlockExtension;
import net.dries007.tfc.common.blocks.ExtendedBlock;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.IForgeBlockExtension;
import net.dries007.tfc.common.component.size.IItemSize;
import net.dries007.tfc.util.Helpers;

/**
 * Base class for blocks which:
 * <ul>
 *     <li>Have a block entity, of the {@link InventoryBlockEntity} variety.</li>
 *     <li>Use both {@link ExtendedProperties} and {@link EntityBlockExtension}.</li>
 * </ul>
 * In addition, this class integrates with vanilla's block entity tag system for saving block entities, if desired.
 */
public class DeviceBlock extends ExtendedBlock implements IForgeBlockExtension, EntityBlockExtension
{
    private final InventoryRemoveBehavior removeBehavior;

    public DeviceBlock(ExtendedProperties properties, InventoryRemoveBehavior removeBehavior)
    {
        super(properties);

        this.removeBehavior = removeBehavior;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston)
    {
        final BlockEntity entity = level.getBlockEntity(pos);
        if (entity instanceof InventoryBlockEntity<?> inventory)
        {
            beforeRemove(inventory);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, Player player)
    {
        final ItemStack stack = super.getCloneItemStack(level, pos, state, includeData, player);
        if (removeBehavior == InventoryRemoveBehavior.SAVE)
        {
            final BlockEntity entity = level.getBlockEntity(pos);
            if (entity instanceof InventoryBlockEntity<?> inv)
            {
                if (includeData)
                {
                    final TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
                    inv.saveCustomOnly(output);
                    BlockItem.setBlockEntityData(stack, inv.getType(), output);
                }
                if (this instanceof IItemSize size)
                {
                    size.modifyWeight(stack);
                }
            }
        }
        return stack;
    }

    protected void beforeRemove(InventoryBlockEntity<?> entity)
    {
        if (removeBehavior == InventoryRemoveBehavior.DROP)
        {
            entity.ejectInventory();
        }
    }

    protected enum InventoryRemoveBehavior
    {
        NOOP, DROP, SAVE
    }
}
