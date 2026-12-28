/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.blockentities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.dries007.tfc.util.calendar.Calendars;

public class TickingPlantBlockEntity extends TickCounterBlockEntity
{
    public static void reset(Level level, BlockPos pos)
    {
        level.getBlockEntity(pos, TFCBlockEntities.TICK_COUNTING_PLANT.get()).ifPresent(TickCounterBlockEntity::resetCounter);
    }

    public static void addTicks(Level level, BlockPos pos, long ticks)
    {
        level.getBlockEntity(pos, TFCBlockEntities.TICK_COUNTING_PLANT.get()).ifPresent(entity -> entity.increaseCounter(ticks));
    }

    public static void setStemPos(Level level, BlockPos pos, BlockPos stemPos)
    {
        level.getBlockEntity(pos, TFCBlockEntities.TICK_COUNTING_PLANT.get()).ifPresent(entity -> entity.setStemPos(stemPos));
    }

    protected BlockPos stemPos;
    protected long lastPickedTick = Integer.MIN_VALUE;

    public TickingPlantBlockEntity(BlockPos pos, BlockState state)
    {
        this(TFCBlockEntities.TICK_COUNTING_PLANT.get(), pos, state);
    }

    public TickingPlantBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
        stemPos = pos;
        resetLastPickedCounter();
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        stemPos = BlockPos.of(input.getLongOr("stemPos", worldPosition.asLong()));
        lastPickedTick = input.getLongOr("lastPickedTick", Integer.MIN_VALUE);
        super.loadAdditional(input);
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        output.putLong("stemPos", stemPos.asLong());
        output.putLong("lastPickedTick", lastPickedTick);
        super.saveAdditional(output);
    }

    public void setStemPos(BlockPos stemPos)
    {
        this.stemPos = stemPos;
        setChanged();
    }

    public BlockPos getStemPos()
    {
        return stemPos;
    }

    public void setLastPickedTick(long tick)
    {
        lastPickedTick = tick;
        setChanged();
    }

    public long getLastPickedTick()
    {
        return lastPickedTick;
    }

    public void resetLastPickedCounter()
    {
        lastPickedTick = Calendars.SERVER.getTicks();
        setChanged();
    }
}
