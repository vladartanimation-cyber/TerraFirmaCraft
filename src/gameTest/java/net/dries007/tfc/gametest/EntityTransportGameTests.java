/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.gametest.framework.GameTest;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;
import net.neoforged.testframework.gametest.ExtendedGameTestHelper;

import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.common.entities.TFCEntities;
import net.dries007.tfc.common.entities.misc.TFCBoat;
import net.dries007.tfc.common.entities.misc.TFCChestBoat;

public final class EntityTransportGameTests
{
    private EntityTransportGameTests() {}

    @GameTest(timeoutTicks = 40, batch = "entities")
    @EmptyTemplate(value = "10x6x10", floor = true)
    @TestHolder(description = "Converting a TFC boat to a chest boat consumes one chest item and preserves the boat")
    static void chestItemConvertsBoatOnce(ExtendedGameTestHelper helper)
    {
        final Player player = helper.makeTickingMockServerPlayerInLevel(GameType.SURVIVAL).moveToCentre();
        final var chestBlock = TFCBlocks.WOODS.get(Wood.OAK).get(Wood.BlockType.CHEST).get();
        final ItemStack chestStack = new ItemStack(chestBlock.asItem(), 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, chestStack);

        final TFCBoat boat = TFCEntities.BOATS.get(Wood.OAK).get().create(helper.getLevel(), EntitySpawnReason.COMMAND);
        if (boat == null)
        {
            throw new IllegalStateException("Could not create TFC boat for entity transport GameTest.");
        }

        final BlockPos boatPos = helper.absolutePos(new BlockPos(4, 2, 4));
        boat.moveTo(boatPos, 35.0F, 5.0F);
        boat.setDeltaMovement(new Vec3(0.1D, 0.0D, -0.2D));
        helper.getLevel().addFreshEntity(boat);

        helper.startSequence()
            .thenExecute(() -> {
                final InteractionResult result = boat.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
                helper.assertTrue(result == InteractionResult.SUCCESS_SERVER, "Server-side chest conversion should consume the interaction.");
                helper.assertTrue(boat.isRemoved(), "The original boat must be removed after conversion.");
                helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty(), "Exactly one chest item should be consumed.");

                final var converted = helper.getLevel().getEntitiesOfClass(TFCChestBoat.class, boat.getBoundingBox().inflate(2.0D));
                helper.assertTrue(converted.size() == 1, "Exactly one chest boat should replace the original boat.");
                final TFCChestBoat chestBoat = converted.getFirst();
                helper.assertTrue(chestBoat.getChestItem().is(chestBlock.asItem()), "The chest boat must retain the chest item.");
                helper.assertTrue(chestBoat.getYRot() == 35.0F && chestBoat.getXRot() == 5.0F, "The converted boat must preserve its rotation.");
                helper.assertTrue(chestBoat.getDeltaMovement().equals(new Vec3(0.1D, 0.0D, -0.2D)), "The converted boat must preserve its velocity.");
            })
            .thenSucceed();
    }
}
