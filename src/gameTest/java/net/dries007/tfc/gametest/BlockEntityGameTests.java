/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.testframework.gametest.GameTest;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;
import net.neoforged.testframework.gametest.ExtendedGameTestHelper;

import net.dries007.tfc.common.blockentities.TFCBlockEntities;
import net.dries007.tfc.common.blocks.TFCBlocks;

public final class BlockEntityGameTests
{
    private BlockEntityGameTests() {}

    @GameTest(timeoutTicks = 20, batch = "block_entities")
    @EmptyTemplate(value = "12x6x8", floor = true)
    @TestHolder(description = "Registered device blocks create their expected block entity types when placed")
    static void deviceBlockEntityFactories(ExtendedGameTestHelper helper)
    {
        helper.startSequence()
            .thenExecute(() -> {
                assertPlacedBlockEntity(helper, new BlockPos(2, 1, 2), TFCBlocks.FIREPIT.get(), TFCBlockEntities.FIREPIT.get());
                assertPlacedBlockEntity(helper, new BlockPos(4, 1, 2), TFCBlocks.COMPOSTER.get(), TFCBlockEntities.COMPOSTER.get());
                assertPlacedBlockEntity(helper, new BlockPos(6, 1, 2), TFCBlocks.POWER_LOOM.get(), TFCBlockEntities.POWER_LOOM.get());
                assertPlacedBlockEntity(helper, new BlockPos(8, 1, 2), TFCBlocks.INGOT_PILE.get(), TFCBlockEntities.INGOT_PILE.get());
            })
            .thenSucceed();
    }

    private static void assertPlacedBlockEntity(
        ExtendedGameTestHelper helper,
        BlockPos relativePos,
        Block block,
        BlockEntityType<?> expectedType
    )
    {
        final BlockPos pos = helper.absolutePos(relativePos);
        helper.getLevel().setBlockAndUpdate(pos, block.defaultBlockState());

        final BlockEntity blockEntity = helper.getLevel().getBlockEntity(pos);
        helper.assertTrue(blockEntity != null, "Block " + block + " did not create a block entity at " + pos);
        if (blockEntity != null)
        {
            helper.assertTrue(
                blockEntity.getType() == expectedType,
                "Block " + block + " created " + blockEntity.getType() + " instead of " + expectedType
            );
        }

        helper.getLevel().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        helper.assertTrue(
            helper.getLevel().getBlockEntity(pos) == null,
            "Replacing block " + block + " did not remove its block entity at " + pos
        );
    }
}
