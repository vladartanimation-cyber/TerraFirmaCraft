/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.blocks.soil;

import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MudBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

import net.dries007.tfc.common.blockentities.FarmlandBlockEntity;
import net.dries007.tfc.common.blockentities.TFCBlockEntities;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.devices.DryingBricksBlock;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.util.registry.RegistrySoilVariant;

import static net.dries007.tfc.common.blocks.TFCBlocks.withCurrentBlockId;

/**
 * @see RegistrySoilVariant
 */
public enum SoilBlockType
{
    DIRT((self, variant) -> new DirtBlock(withCurrentBlockId(Block.Properties.of()).mapColor(MapColor.DIRT).strength(1.4f).sound(BlockSoundSets.GRAVEL), self.transform(), variant)),
    GRASS((self, variant) -> new ConnectedGrassBlock(withCurrentBlockId(Block.Properties.of()).mapColor(MapColor.GRASS).randomTicks().strength(1.8f).sound(BlockSoundSets.GRASS), self.transform(), variant)),
    DUFF((self, variant) -> new ConnectedDuffBlock(withCurrentBlockId(Block.Properties.of()).mapColor(MapColor.GRASS).randomTicks().strength(1.6f).sound(BlockSoundSets.GRASS), self.transform(), variant)),
    GRASS_PATH((self, variant) -> new PathBlock(withCurrentBlockId(Block.Properties.of()).mapColor(MapColor.DIRT).strength(1.5f).sound(BlockSoundSets.GRASS), self.transform(), variant)),
    CLAY((self, variant) -> new DirtBlock(withCurrentBlockId(Block.Properties.of()).mapColor(MapColor.DIRT).strength(1.5f).sound(BlockSoundSets.GRAVEL), self.transform(), variant)),
    CLAY_GRASS((self, variant) -> new ConnectedGrassBlock(withCurrentBlockId(Block.Properties.of()).mapColor(MapColor.GRASS).randomTicks().strength(1.8f).sound(BlockSoundSets.GRASS), self.transform(), variant)),
    CLAY_DUFF((self, variant) -> new ConnectedDuffBlock(withCurrentBlockId(Block.Properties.of()).mapColor(MapColor.GRASS).randomTicks().strength(1.8f).sound(BlockSoundSets.GRASS), self.transform(), variant)),
    FARMLAND((self, variant) -> new FarmlandBlock(ExtendedProperties.of(MapColor.DIRT).strength(1.3f).sound(BlockSoundSets.GRAVEL).randomTicks().isViewBlocking(TFCBlocks::always).isSuffocating(TFCBlocks::always).blockEntity(TFCBlockEntities.FARMLAND).serverTicks(FarmlandBlockEntity::serverTick), variant)),
    ROOTED_DIRT((self, variant) -> new TFCRootedDirtBlock(withCurrentBlockId(Block.Properties.of()).mapColor(MapColor.DIRT).strength(2.0f).sound(BlockSoundSets.ROOTED_DIRT), self.transform(), variant)),
    COARSE_DIRT((self, variant) -> new Block(withCurrentBlockId(Block.Properties.of()).mapColor(MapColor.DIRT).sound(BlockSoundSets.GRAVEL).strength(1.6f).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops())),
    MUD((self, variant) -> new MudBlock(withCurrentBlockId(BlockBehaviour.Properties.of()).mapColor(MapColor.DIRT).sound(BlockSoundSets.MUD).strength(2f).speedFactor(0.8f).isRedstoneConductor(TFCBlocks::always).isViewBlocking(TFCBlocks::always).isSuffocating(TFCBlocks::always).instrument(NoteBlockInstrument.BASEDRUM))),
    MUD_BRICKS((self, variant) -> new Block(withCurrentBlockId(BlockBehaviour.Properties.of()).mapColor(MapColor.DIRT).sound(BlockSoundSets.MUD_BRICKS).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.6f))),
    DRYING_BRICKS((self, variant) -> new DryingBricksBlock(ExtendedProperties.of(MapColor.DIRT).noCollission().noOcclusion().instabreak().sound(BlockSoundSets.STEM).randomTicks().blockEntity(TFCBlockEntities.TICK_COUNTER), variant.mudBrick())),
    MUDDY_ROOTS((self, variant) -> new RotatedPillarBlock(withCurrentBlockId(BlockBehaviour.Properties.ofFullCopy(Blocks.MUDDY_MANGROVE_ROOTS)).strength(4f)));

    public static final SoilBlockType[] VALUES = values();

    public static SoilBlockType valueOf(int i)
    {
        return i >= 0 && i < VALUES.length ? VALUES[i] : DIRT;
    }

    private final BiFunction<SoilBlockType, RegistrySoilVariant, Block> factory;

    SoilBlockType(BiFunction<SoilBlockType, RegistrySoilVariant, Block> factory)
    {
        this.factory = factory;
    }

    public Block create(RegistrySoilVariant variant)
    {
        return factory.apply(this, variant);
    }

    /**
     * Gets the transformed state between grass and dirt variants. Used to subvert shitty compiler illegal forward reference errors.
     */
    private SoilBlockType transform()
    {
        return switch (this)
        {
            case DIRT -> GRASS;
            case GRASS, GRASS_PATH, FARMLAND, ROOTED_DIRT, MUD, MUD_BRICKS, DRYING_BRICKS, MUDDY_ROOTS, DUFF -> DIRT;
            case CLAY -> CLAY_GRASS;
            case CLAY_GRASS, CLAY_DUFF -> CLAY;
            case COARSE_DIRT -> COARSE_DIRT;
        };
    }

    public enum Variant implements RegistrySoilVariant
    {
        ENTISOL,
        ARIDISOL,
        OXISOL,
        FLUVISOL,
        ANDISOL,
        PODZOL,
        ALFISOL,
        MOLLISOL;

        private static final Variant[] VALUES = values();

        public static Variant valueOf(int i)
        {
            return i >= 0 && i < VALUES.length ? VALUES[i] : ENTISOL;
        }

        @Override
        public Supplier<? extends Block> getBlock(SoilBlockType type)
        {
            return TFCBlocks.SOIL.get(type).get(this);
        }

        @Override
        public TFCItems.ItemId mudBrick()
        {
            return switch (this)
            {
                case ENTISOL -> TFCItems.ENTISOL_MUD_BRICK;
                case ARIDISOL -> TFCItems.ARIDISOL_MUD_BRICK;
                case OXISOL -> TFCItems.OXISOL_MUD_BRICK;
                case FLUVISOL -> TFCItems.FLUVISOL_MUD_BRICK;
                case ANDISOL -> TFCItems.ANDISOL_MUD_BRICK;
                case PODZOL -> TFCItems.PODZOL_MUD_BRICK;
                case ALFISOL -> TFCItems.ALFISOL_MUD_BRICK;
                case MOLLISOL -> TFCItems.MOLLISOL_MUD_BRICK;
            };
        }
    }
}