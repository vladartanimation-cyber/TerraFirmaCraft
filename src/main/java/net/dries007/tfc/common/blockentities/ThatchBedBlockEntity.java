/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.blockentities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.dries007.tfc.common.capabilities.InventoryItemHandler;

import net.dries007.tfc.util.Helpers;

import static net.dries007.tfc.TerraFirmaCraft.*;

public class ThatchBedBlockEntity extends InventoryBlockEntity<InventoryItemHandler>
{
    private BlockState headState;
    private BlockState footState;

    public ThatchBedBlockEntity(BlockPos pos, BlockState state)
    {
        super(TFCBlockEntities.THATCH_BED.get(), pos, state, defaultInventory(1));
        headState = footState = Blocks.AIR.defaultBlockState();
    }

    public void setBed(BlockState head, BlockState foot, ItemStack top)
    {
        assert level != null;
        headState = head;
        footState = foot;
        inventory.setStackInSlot(0, top);
    }

    public void destroyBed()
    {
        ejectInventory();
        if (level instanceof ServerLevel serverLevel)
        {
            Helpers.dropWithContext(serverLevel, headState, worldPosition, ctx -> {}, true);
            Helpers.dropWithContext(serverLevel, footState, worldPosition, ctx -> {}, true);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        output.store("HeadBlockState", BlockState.CODEC, headState);
        output.store("FootBlockState", BlockState.CODEC, footState);
        super.saveAdditional(output);
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        headState = input.read("HeadBlockState", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
        footState = input.read("FootBlockState", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
        super.loadAdditional(input);
    }
}
