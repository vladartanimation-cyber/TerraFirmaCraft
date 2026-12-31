/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.testframework.gametest.GameTest;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;
import net.neoforged.testframework.gametest.ExtendedGameTestHelper;

import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.common.entities.TFCEntities;
import net.dries007.tfc.common.entities.misc.RopeKnot;
import net.dries007.tfc.common.entities.misc.Seat;
import net.dries007.tfc.common.entities.misc.TFCBoat;
import net.dries007.tfc.common.entities.misc.TFCChestBoat;
import net.dries007.tfc.common.entities.misc.TFCMinecartChest;
import net.dries007.tfc.common.items.RopeItem;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.common.items.TFCMinecartItem;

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
        final ItemStack boatItem = new ItemStack(TFCItems.BOATS.get(Wood.OAK).get());
        helper.assertTrue(boatItem.has(DataComponents.ENTITY_DATA), "A TFC boat item must declare its wood-specific entity type.");
        helper.assertTrue(boatItem.has(DataComponents.DISPENSE_BEHAVIOR), "A TFC boat item must carry the boat dispenser behavior.");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(chestBlock.asItem(), 2));

        helper.startSequence()
            .thenExecute(() -> {
                final TFCBoat boat = TFCEntities.BOATS.get(Wood.OAK).get().create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                if (boat == null)
                {
                    throw new IllegalStateException("Could not create TFC boat for entity transport GameTest.");
                }

                final BlockPos boatPos = helper.absolutePos(new BlockPos(4, 2, 4));
                boat.snapTo(boatPos, 35.0F, 5.0F);
                boat.setDeltaMovement(new Vec3(0.1D, 0.0D, -0.2D));
                helper.getLevel().addFreshEntity(boat);

                final InteractionResult result = boat.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
                helper.assertTrue(result == InteractionResult.SUCCESS_SERVER, "Server-side chest conversion should consume the interaction.");
                helper.assertTrue(boat.isRemoved(), "The original boat must be removed after conversion.");
                helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).getCount() == 1, "Exactly one chest item should be consumed from the stack.");

                final var converted = helper.getLevel().getEntitiesOfClass(TFCChestBoat.class, boat.getBoundingBox().inflate(2.0D));
                helper.assertTrue(converted.size() == 1, "Exactly one chest boat should replace the original boat.");
                final TFCChestBoat chestBoat = converted.getFirst();
                helper.assertTrue(chestBoat.getChestItem().is(chestBlock.asItem()), "The chest boat must retain the chest item.");
                helper.assertTrue(chestBoat.getYRot() == 35.0F && chestBoat.getXRot() == 5.0F, "The converted boat must preserve its rotation.");
                helper.assertTrue(chestBoat.getDeltaMovement().equals(new Vec3(0.1D, 0.0D, -0.2D)), "The converted boat must preserve its velocity.");
            })
            .thenSucceed();
    }


    @GameTest(timeoutTicks = 40, batch = "entities")
    @EmptyTemplate(value = "10x6x10", floor = true)
    @TestHolder(description = "Converting a TFC boat to a chest boat in creative mode preserves the player's chest stack")
    static void creativeChestBoatConversionDoesNotConsumeChest(ExtendedGameTestHelper helper)
    {
        final Player player = helper.makeTickingMockServerPlayerInLevel(GameType.CREATIVE).moveToCentre();
        final var chestBlock = TFCBlocks.WOODS.get(Wood.OAK).get(Wood.BlockType.CHEST).get();
        final ItemStack chestStack = new ItemStack(chestBlock.asItem(), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, chestStack);

        helper.startSequence()
            .thenExecute(() -> {
                final TFCBoat boat = TFCEntities.BOATS.get(Wood.OAK).get().create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                if (boat == null)
                {
                    throw new IllegalStateException("Could not create TFC boat for creative transport GameTest.");
                }

                boat.snapTo(helper.absolutePos(new BlockPos(4, 2, 4)), 0.0F, 0.0F);
                helper.getLevel().addFreshEntity(boat);
                helper.assertTrue(player.startRiding(boat), "The test player should be able to board the original boat.");

                final InteractionResult result = boat.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
                helper.assertTrue(result == InteractionResult.SUCCESS_SERVER, "Creative chest conversion should succeed on the server.");
                helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).getCount() == 2, "Creative players must keep their full chest stack.");

                final var converted = helper.getLevel().getEntitiesOfClass(TFCChestBoat.class, boat.getBoundingBox().inflate(2.0D));
                helper.assertTrue(converted.size() == 1, "Exactly one chest boat should replace the original boat.");
                helper.assertTrue(converted.getFirst().getChestItem().getCount() == 1, "The chest boat must receive exactly one chest item.");
                helper.assertTrue(player.getVehicle() == converted.getFirst(), "The player must remain aboard after the boat conversion.");
            })
            .thenSucceed();
    }

    @GameTest(timeoutTicks = 40, batch = "entities")
    @EmptyTemplate(value = "10x6x10", floor = true)
    @TestHolder(description = "A wood-specific TFC chest minecart is placed on rails with both identifying items retained")
    static void chestMinecartItemCreatesCartAndContents(ExtendedGameTestHelper helper)
    {
        final Player player = helper.makeTickingMockServerPlayerInLevel(GameType.SURVIVAL).moveToCentre();
        final var minecart = TFCItems.CHEST_MINECARTS.get(Wood.OAK).get();
        final var chestBlock = TFCBlocks.WOODS.get(Wood.OAK).get(Wood.BlockType.CHEST).get();
        final ItemStack minecartStack = new ItemStack(minecart);
        helper.assertTrue(minecartStack.has(DataComponents.ENTITY_DATA), "A TFC minecart item must declare its chest minecart entity type.");
        helper.assertTrue(minecartStack.has(DataComponents.DISPENSE_BEHAVIOR), "A TFC minecart item must carry the minecart dispenser behavior.");
        player.setItemInHand(InteractionHand.MAIN_HAND, minecartStack);

        helper.startSequence()
            .thenExecute(() -> {
                final BlockPos railPos = helper.absolutePos(new BlockPos(4, 1, 4));
                helper.getLevel().setBlockAndUpdate(railPos, Blocks.RAIL.defaultBlockState());
                final BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(railPos), Direction.UP, railPos, false);
                final TFCMinecartItem item = (TFCMinecartItem) minecart;
                final InteractionResult result = item.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));

                helper.assertTrue(result == InteractionResult.SUCCESS_SERVER, "Placing a chest minecart on a rail should succeed on the server.");
                helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty(), "The placed minecart item should be consumed exactly once.");

                final var carts = helper.getLevel().getEntitiesOfClass(TFCMinecartChest.class, new AABB(railPos).inflate(2.0D));
                helper.assertTrue(carts.size() == 1, "Exactly one TFC chest minecart should be created.");
                final TFCMinecartChest cart = carts.getFirst();
                helper.assertTrue(cart.getPickResult().is(minecart), "The minecart should remember its wood-specific item.");
                helper.assertTrue(cart.getChestItem().is(chestBlock.asItem()), "The minecart should retain its matching chest item.");
                helper.assertTrue(cart.getContainerSize() == 18, "The TFC minecart should expose its intended 9x2 inventory.");
            })
            .thenSucceed();
    }

    @GameTest(timeoutTicks = 40, batch = "entities")
    @EmptyTemplate(value = "10x6x10", floor = true)
    @TestHolder(description = "A temporary seat entity is removed after its passenger dismounts")
    static void seatCleansUpAfterDismount(ExtendedGameTestHelper helper)
    {
        final Player player = helper.makeTickingMockServerPlayerInLevel(GameType.SURVIVAL).moveToCentre();
        final BlockPos seatPos = helper.absolutePos(new BlockPos(3, 1, 3));

        helper.startSequence()
            .thenExecute(() -> {
                Seat.sit(helper.getLevel(), seatPos, player);
                helper.assertTrue(player.getVehicle() instanceof Seat, "Sitting should create and mount a temporary seat entity.");
                helper.assertTrue(Seat.getSittingEntity(helper.getLevel(), seatPos) == player, "The seat lookup should return its passenger.");
                player.stopRiding();
            })
            .thenIdle(1)
            .thenExecute(() -> {
                helper.assertTrue(player.getVehicle() == null, "The player should no longer have a vehicle after dismounting.");
                helper.assertTrue(helper.getLevel().getEntitiesOfClass(Seat.class, new AABB(seatPos).inflate(1.0D)).isEmpty(),
                    "An unoccupied temporary seat should discard itself.");
            })
            .thenSucceed();
    }

    @GameTest(timeoutTicks = 40, batch = "entities")
    @EmptyTemplate(value = "10x6x10", floor = true)
    @TestHolder(description = "Seat lookup finds an occupied seat even when an empty seat exists at the same position")
    static void seatLookupSkipsUnoccupiedSeats(ExtendedGameTestHelper helper)
    {
        final Player player = helper.makeTickingMockServerPlayerInLevel(GameType.SURVIVAL).moveToCentre();
        final BlockPos seatPos = helper.absolutePos(new BlockPos(3, 1, 3));

        helper.startSequence()
            .thenExecute(() -> {
                final Seat emptySeat = TFCEntities.SEAT.get().create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
                final Seat occupiedSeat = TFCEntities.SEAT.get().create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
                if (emptySeat == null || occupiedSeat == null)
                {
                    throw new IllegalStateException("Could not create both seat entities for the lookup GameTest.");
                }
                emptySeat.snapTo(seatPos, 0.0F, 0.0F);
                occupiedSeat.snapTo(seatPos, 0.0F, 0.0F);
                helper.getLevel().addFreshEntity(emptySeat);
                helper.getLevel().addFreshEntity(occupiedSeat);
                helper.assertTrue(player.startRiding(occupiedSeat), "The player should be able to mount the second seat.");
                helper.assertTrue(Seat.getSittingEntity(helper.getLevel(), seatPos) == player,
                    "Seat lookup should skip unoccupied seats and find the passenger.");
            })
            .thenSucceed();
    }

    @GameTest(timeoutTicks = 40, batch = "entities")
    @EmptyTemplate(value = "10x6x10", floor = true)
    @TestHolder(description = "A steel rope anchor creates only one live rope knot for its position")
    static void ropeAnchorCreatesOnlyOneKnot(ExtendedGameTestHelper helper)
    {
        final Player player = helper.makeTickingMockServerPlayerInLevel(GameType.SURVIVAL).moveToCentre();
        final BlockPos anchorPos = helper.absolutePos(new BlockPos(3, 1, 3));
        helper.getLevel().setBlockAndUpdate(anchorPos, TFCBlocks.STEEL_ROPE_ANCHOR.get().defaultBlockState());

        helper.startSequence()
            .thenExecute(() -> {
                RopeItem.bindToAnchor(player, helper.getLevel(), anchorPos);
                RopeItem.bindToAnchor(player, helper.getLevel(), anchorPos);

                final var knots = helper.getLevel().getEntitiesOfClass(RopeKnot.class, new AABB(anchorPos).inflate(1.0D));
                helper.assertTrue(knots.size() == 1, "Repeated binding must not create duplicate rope knots.");
                helper.assertTrue(knots.getFirst().getLeashHolder() == player, "The created rope knot must be leashed to the player.");
                helper.assertTrue(RopeItem.getKnotAt(helper.getLevel(), player.blockPosition(), player) == knots.getFirst(),
                    "The player must be able to retrieve the live rope knot.");
            })
            .thenSucceed();
    }

}
