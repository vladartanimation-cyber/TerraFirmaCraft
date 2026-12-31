/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.misc;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.dries007.tfc.common.items.ChestBlockItem;


public class TFCBoat extends Boat
{
    private final Supplier<EntityType<TFCChestBoat>> boatChest;

    public TFCBoat(EntityType<? extends Boat> type, Level level, Supplier<EntityType<TFCChestBoat>> boatChest, Supplier<? extends Item> drop)
    {
        super(type, level, () -> drop.get());
        this.boatChest = boatChest;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location)
    {
        final ItemStack item = player.getItemInHand(hand);
        if (item.getItem() instanceof ChestBlockItem)
        {
            // Interactions are evaluated on both sides, but inventory and entity changes are server-authoritative.
            if (level().isClientSide())
            {
                return InteractionResult.SUCCESS;
            }

            final TFCChestBoat boat = boatChest.get().create(player.level(), EntitySpawnReason.SPAWN_ITEM_USE);
            if (boat != null)
            {
                boat.setPos(position());
                boat.setYRot(getYRot());
                boat.setXRot(getXRot());
                boat.setDeltaMovement(getDeltaMovement());
                if (hasCustomName())
                {
                    boat.setCustomName(getCustomName());
                }
                boat.setChestItem(item.copyWithCount(1));
                if (!level().addFreshEntity(boat))
                {
                    return InteractionResult.FAIL;
                }

                for (Entity passenger : List.copyOf(getPassengers()))
                {
                    passenger.startRiding(boat);
                }

                if (!player.getAbilities().instabuild)
                {
                    item.shrink(1);
                }
                discard();
                return InteractionResult.SUCCESS_SERVER;
            }
        }
        return super.interact(player, hand, location);
    }


}
