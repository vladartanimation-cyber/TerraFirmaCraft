/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.blockentities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.GroundcoverBlockType;
import net.dries007.tfc.common.blocks.ISpecialPile;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.util.Helpers;

public class PileBlockEntity extends TFCBlockEntity
{
    private BlockState internalState;
    @Nullable private BlockState aboveState;

    public PileBlockEntity(BlockPos pos, BlockState state)
    {
        super(TFCBlockEntities.PILE.get(), pos, state);

        internalState = Blocks.AIR.defaultBlockState();
        aboveState = null;
    }

    public void setHiddenStates(BlockState internalState, @Nullable BlockState aboveState, boolean byPlayer)
    {
        if (Helpers.isBlock(internalState, TFCTags.Blocks.CONVERTS_TO_HUMUS) && !byPlayer)
        {
            this.internalState = TFCBlocks.GROUNDCOVER.get(GroundcoverBlockType.HUMUS).get().defaultBlockState();
        }
        else if (internalState.getBlock() instanceof ISpecialPile special)
        {
            this.internalState = special.getHiddenState(internalState, byPlayer);
        }
        else
        {
            this.internalState = internalState;
        }

        if (aboveState != null && aboveState.getBlock() instanceof ISpecialPile special)
        {
            this.aboveState = special.getHiddenStateAbove(aboveState, byPlayer);
        }
        else
        {
            this.aboveState = aboveState;
        }
    }

    public BlockState getInternalState()
    {
        return internalState;
    }

    @Nullable
    public BlockState getAboveState()
    {
        return aboveState;
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        internalState = input.read("internalState", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
        aboveState = input.read("aboveState", BlockState.CODEC).orElse(null);
        super.loadAdditional(input);
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        output.store("internalState", BlockState.CODEC, internalState);
        if (aboveState != null)
        {
            output.store("aboveState", BlockState.CODEC, aboveState);
        }
        super.saveAdditional(output);
    }
}
