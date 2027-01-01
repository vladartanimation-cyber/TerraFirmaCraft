/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.blocks.plant.coral;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import java.util.Optional;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.items.TFCItems;

public enum Coral
{
    TUBE(MapColor.COLOR_BLUE),
    BRAIN(MapColor.COLOR_PINK),
    BUBBLE(MapColor.COLOR_PURPLE),
    FIRE(MapColor.COLOR_RED),
    HORN(MapColor.COLOR_YELLOW);

    private final MapColor color;

    Coral(MapColor color)
    {
        this.color = color;
    }

    public enum BlockType
    {
        DEAD_CORAL((color, type) -> new TFCCoralPlantBlock(TFCCoralPlantBlock.BIG_SHAPE, TFCBlocks.withCurrentBlockId(BlockBehaviour.Properties.of()).mapColor(MapColor.COLOR_GRAY).requiresCorrectToolForDrops().noCollision().instabreak())),
        CORAL((color, type) -> new LivingCoralPlantBlock(TFCCoralPlantBlock.BIG_SHAPE, TFCBlocks.CORAL.get(color).get(DEAD_CORAL).holder(), TFCBlocks.withCurrentBlockId(BlockBehaviour.Properties.of()).mapColor(color.color).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS))),
        DEAD_CORAL_FAN((color, type) -> new TFCCoralPlantBlock(TFCCoralPlantBlock.SMALL_SHAPE, TFCBlocks.withCurrentBlockId(BlockBehaviour.Properties.of()).mapColor(MapColor.COLOR_GRAY).requiresCorrectToolForDrops().noCollision().instabreak())),
        CORAL_FAN((color, type) -> new LivingCoralPlantBlock(TFCCoralPlantBlock.SMALL_SHAPE, TFCBlocks.CORAL.get(color).get(DEAD_CORAL_FAN).holder(), TFCBlocks.withCurrentBlockId(BlockBehaviour.Properties.of()).mapColor(color.color).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS))),
        DEAD_CORAL_WALL_FAN((color, type) -> new CoralWallFanBlock(TFCBlocks.withCurrentBlockId(BlockBehaviour.Properties.of()).mapColor(MapColor.COLOR_GRAY).requiresCorrectToolForDrops().noCollision().instabreak().overrideLootTable(Optional.of(ResourceKey.create(Registries.LOOT_TABLE, BuiltInRegistries.BLOCK.getKey(TFCBlocks.CORAL.get(color).get(DEAD_CORAL_FAN).get()).withPrefix("blocks/")))))),
        CORAL_WALL_FAN((color, type) -> new LivingCoralWallFanBlock(TFCBlocks.CORAL.get(color).get(DEAD_CORAL_WALL_FAN).holder(), TFCBlocks.withCurrentBlockId(BlockBehaviour.Properties.of()).mapColor(color.color).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).overrideLootTable(Optional.of(ResourceKey.create(Registries.LOOT_TABLE, BuiltInRegistries.BLOCK.getKey(TFCBlocks.CORAL.get(color).get(CORAL_FAN).get()).withPrefix("blocks/"))))));

        private final BiFunction<Coral, Coral.BlockType, ? extends Block> factory;
        private final BiFunction<Block, Item.Properties, ? extends BlockItem> blockItemFactory;

        BlockType(BiFunction<Coral, Coral.BlockType, ? extends Block> factory)
        {
            this(factory, BlockItem::new);
        }

        BlockType(BiFunction<Coral, Coral.BlockType, ? extends Block> factory, BiFunction<Block, Item.Properties, ? extends BlockItem> blockItemFactory)
        {
            this.factory = factory;
            this.blockItemFactory = blockItemFactory;
        }

        public boolean needsItem()
        {
            return this == DEAD_CORAL || this == CORAL;
        }

        public Supplier<Block> create(Coral color)
        {
            return () -> factory.apply(color, this);
        }

        @Nullable
        public Function<Block, BlockItem> createBlockItem(Item.Properties properties)
        {
            return needsItem() ? block -> blockItemFactory.apply(block, TFCItems.withCurrentItemId(properties)) : null;
        }
    }
}
