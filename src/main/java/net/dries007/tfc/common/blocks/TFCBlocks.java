/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.blocks;

import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PlaceOnFluidBlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.TFCSounds;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blockentities.AbstractFirepitBlockEntity;
import net.dries007.tfc.common.blockentities.AnemometerBlockEntity;
import net.dries007.tfc.common.blockentities.BellowsBlockEntity;
import net.dries007.tfc.common.blockentities.BlastFurnaceBlockEntity;
import net.dries007.tfc.common.blockentities.BloomeryBlockEntity;
import net.dries007.tfc.common.blockentities.BuoyBlockEntity;
import net.dries007.tfc.common.blockentities.BurningLogPileBlockEntity;
import net.dries007.tfc.common.blockentities.CalendarClockBlockEntity;
import net.dries007.tfc.common.blockentities.CharcoalForgeBlockEntity;
import net.dries007.tfc.common.blockentities.CrucibleBlockEntity;
import net.dries007.tfc.common.blockentities.DecayingBlockEntity;
import net.dries007.tfc.common.blockentities.FireboxBlockEntity;
import net.dries007.tfc.common.blockentities.GlassBasinBlockEntity;
import net.dries007.tfc.common.blockentities.HotPouredGlassBlockEntity;
import net.dries007.tfc.common.blockentities.MoldTableBlockEntity;
import net.dries007.tfc.common.blockentities.NestBoxBlockEntity;
import net.dries007.tfc.common.blockentities.PitKilnBlockEntity;
import net.dries007.tfc.common.blockentities.PowderkegBlockEntity;
import net.dries007.tfc.common.blockentities.QuernBlockEntity;
import net.dries007.tfc.common.blockentities.TFCBlockEntities;
import net.dries007.tfc.common.blockentities.ThermometerBlockEntity;
import net.dries007.tfc.common.blockentities.VaneBlockEntity;
import net.dries007.tfc.common.blockentities.rotation.CreativeRotationBlockEntity;
import net.dries007.tfc.common.blockentities.rotation.PowerLoomBlockEntity;
import net.dries007.tfc.common.blockentities.rotation.PumpBlockEntity;
import net.dries007.tfc.common.blockentities.rotation.TripHammerBlockEntity;
import net.dries007.tfc.common.blocks.crop.Crop;
import net.dries007.tfc.common.blocks.crop.DecayingBlock;
import net.dries007.tfc.common.blocks.crop.TFCPumpkinBlock;
import net.dries007.tfc.common.blocks.devices.AnemometerBlock;
import net.dries007.tfc.common.blocks.devices.BarrelRackBlock;
import net.dries007.tfc.common.blocks.devices.BellowsBlock;
import net.dries007.tfc.common.blocks.devices.BlastFurnaceBlock;
import net.dries007.tfc.common.blocks.devices.BloomeryBlock;
import net.dries007.tfc.common.blocks.devices.BurningLogPileBlock;
import net.dries007.tfc.common.blocks.devices.CalendarClockBlock;
import net.dries007.tfc.common.blocks.devices.ChannelBlock;
import net.dries007.tfc.common.blocks.devices.CharcoalForgeBlock;
import net.dries007.tfc.common.blocks.devices.CrucibleBlock;
import net.dries007.tfc.common.blocks.devices.DoubleIngotPileBlock;
import net.dries007.tfc.common.blocks.devices.FirepitBlock;
import net.dries007.tfc.common.blocks.devices.GrillBlock;
import net.dries007.tfc.common.blocks.devices.IngotPileBlock;
import net.dries007.tfc.common.blocks.devices.JackOLanternBlock;
import net.dries007.tfc.common.blocks.devices.LogPileBlock;
import net.dries007.tfc.common.blocks.devices.MoldTableBlock;
import net.dries007.tfc.common.blocks.devices.NestBoxBlock;
import net.dries007.tfc.common.blocks.devices.PitKilnBlock;
import net.dries007.tfc.common.blocks.devices.PlacedItemBlock;
import net.dries007.tfc.common.blocks.devices.PotBlock;
import net.dries007.tfc.common.blocks.devices.PowderkegBlock;
import net.dries007.tfc.common.blocks.devices.PowerLoomBlock;
import net.dries007.tfc.common.blocks.devices.QuernBlock;
import net.dries007.tfc.common.blocks.devices.ScrapingBlock;
import net.dries007.tfc.common.blocks.devices.StoveBlock;
import net.dries007.tfc.common.blocks.devices.StovePotBlock;
import net.dries007.tfc.common.blocks.devices.TFCComposterBlock;
import net.dries007.tfc.common.blocks.devices.ThermometerBlock;
import net.dries007.tfc.common.blocks.devices.VaneBlock;
import net.dries007.tfc.common.blocks.plant.KrummholzBlock;
import net.dries007.tfc.common.blocks.plant.Plant;
import net.dries007.tfc.common.blocks.plant.coral.Coral;
import net.dries007.tfc.common.blocks.plant.coral.TFCSeaPickleBlock;
import net.dries007.tfc.common.blocks.plant.fruit.DeadBananaPlantBlock;
import net.dries007.tfc.common.blocks.plant.fruit.DeadBerryBushBlock;
import net.dries007.tfc.common.blocks.plant.fruit.DeadCaneBlock;
import net.dries007.tfc.common.blocks.plant.fruit.FruitBlocks;
import net.dries007.tfc.common.blocks.rock.Ore;
import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.blocks.rock.RockAnvilBlock;
import net.dries007.tfc.common.blocks.rock.RockCategory;
import net.dries007.tfc.common.blocks.rotation.CrankshaftBlock;
import net.dries007.tfc.common.blocks.rotation.CreativeRotationBlock;
import net.dries007.tfc.common.blocks.rotation.FluidPipeBlock;
import net.dries007.tfc.common.blocks.rotation.FluidPumpBlock;
import net.dries007.tfc.common.blocks.soil.ColoredBlock;
import net.dries007.tfc.common.blocks.soil.ConnectedGrassBlock;
import net.dries007.tfc.common.blocks.soil.SandBlockType;
import net.dries007.tfc.common.blocks.soil.SoilBlockType;
import net.dries007.tfc.common.blocks.wood.TFCCeilingHangingSignBlock;
import net.dries007.tfc.common.blocks.wood.TFCDoorBlock;
import net.dries007.tfc.common.blocks.wood.TFCSlabBlock;
import net.dries007.tfc.common.blocks.wood.TFCStairBlock;
import net.dries007.tfc.common.blocks.wood.TFCWallHangingSignBlock;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.common.fluids.IFluidLoggable;
import net.dries007.tfc.common.fluids.SimpleFluid;
import net.dries007.tfc.common.fluids.TFCFluids;
import net.dries007.tfc.common.items.CandleBlockItem;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.common.items.TooltipBlockItem;
import net.dries007.tfc.mixin.accessor.BlockBehaviourAccessor;
import net.dries007.tfc.mixin.accessor.BlockStateBaseAccessor;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.Metal;
import net.dries007.tfc.util.registry.RegistrationHelpers;
import net.dries007.tfc.util.registry.RegistryHolder;

import static net.dries007.tfc.TerraFirmaCraft.*;

/**
 * Collection of all TFC blocks.
 * Unused is as the registry object fields themselves may be unused but they are required to register each item.
 * Whenever possible, avoid using hardcoded references to these, prefer tags or recipes.
 */
@SuppressWarnings("unused")
public final class TFCBlocks
{
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MOD_ID);

    private static final ThreadLocal<ResourceKey<Block>> CURRENT_BLOCK_ID = new ThreadLocal<>();

    public static Properties withCurrentBlockId(Properties properties)
    {
        final ResourceKey<Block> id = CURRENT_BLOCK_ID.get();
        return id == null ? properties : properties.setId(id);
    }

    private static Item.Properties withCurrentBlockItemId(Item.Properties properties)
    {
        return TFCItems.withCurrentItemId(properties);
    }

    // Earth

    public static final Map<SoilBlockType, Map<SoilBlockType.Variant, Id<Block>>> SOIL = Helpers.mapOf(SoilBlockType.class, type ->
        Helpers.mapOf(SoilBlockType.Variant.class, variant ->
            register((type.name() + "/" + variant.name()), () -> type.create(variant))
        )
    );

    public static final Map<SoilBlockType.Variant, DecorationBlockHolder> MUD_BRICK_DECORATIONS = Helpers.mapOf(SoilBlockType.Variant.class, variant -> registerDecorations(
        "mud_bricks/" + variant.name(),
        () -> new SlabBlock(withCurrentBlockId(Properties.of()).mapColor(MapColor.DIRT).strength(2.6f).sound(BlockSoundSets.WART_BLOCK)),
        () -> new StairBlock(SOIL.get(SoilBlockType.MUD_BRICKS).get(variant).get().defaultBlockState(), withCurrentBlockId(Properties.of()).mapColor(MapColor.DIRT).strength(2.6f).sound(BlockSoundSets.WART_BLOCK).instrument(NoteBlockInstrument.BASEDRUM)),
        () -> new WallBlock(withCurrentBlockId(Properties.of()).mapColor(MapColor.DIRT).strength(2.6f).sound(BlockSoundSets.WART_BLOCK)),
        new Item.Properties()
    ));

    public static final Id<Block> SMOOTH_MUD_BRICKS = register("smooth_mud_bricks", () -> new Block(withCurrentBlockId(BlockBehaviour.Properties.of()).mapColor(MapColor.DIRT).sound(BlockSoundSets.MUD_BRICKS).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.6f)));
    public static final Id<Block> PEAT = register("peat", () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.TERRACOTTA_BLACK).strength(3.0F).sound(TFCSounds.PEAT)));
    public static final Id<Block> PEAT_GRASS = register("peat_grass", () -> new ConnectedGrassBlock(withCurrentBlockId(Properties.of()).mapColor(MapColor.GRASS).randomTicks().strength(3.0F).sound(TFCSounds.PEAT), PEAT, null, null));

    public static final Id<Block> RED_KAOLIN_CLAY = register("red_kaolin_clay", () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.COLOR_RED).strength(4.0F).sound(BlockSoundSets.GRAVEL)));
    public static final Id<Block> PINK_KAOLIN_CLAY = register("pink_kaolin_clay", () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.COLOR_PINK).strength(4.5F).sound(BlockSoundSets.GRAVEL)));
    public static final Id<Block> WHITE_KAOLIN_CLAY = register("white_kaolin_clay", () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.TERRACOTTA_WHITE).strength(5.0F).sound(BlockSoundSets.GRAVEL)));
    public static final Id<Block> KAOLIN_CLAY_GRASS = register("kaolin_clay_grass", () -> new ConnectedGrassBlock(withCurrentBlockId(Properties.of()).mapColor(MapColor.GRASS).randomTicks().strength(5.0F).sound(BlockSoundSets.GRAVEL), RED_KAOLIN_CLAY, null, null));

    public static final Id<Block> HARDENED_CLAY = register("hardened_clay", () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.TERRACOTTA_ORANGE).strength(7.0F).sound(BlockSoundSets.PACKED_MUD).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()));

    // Solid Minerals
    public static final Id<Block> HALITE = register("halite", () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.SNOW).strength(6.0F).sound(BlockSoundSets.STONE).requiresCorrectToolForDrops()));
    public static final Id<Block> LIGNITE = register("lignite", () -> new ExtendedBlock(ExtendedProperties.of().mapColor(MapColor.TERRACOTTA_BLACK).strength(6.0F).sound(TFCSounds.CHARCOAL).requiresCorrectToolForDrops().flammable(5, 120)));
    public static final Id<Block> BITUMINOUS_COAL = register("bituminous_coal", () -> new ExtendedBlock(ExtendedProperties.of().mapColor(MapColor.TERRACOTTA_BLACK).strength(6.0F).sound(TFCSounds.CHARCOAL).requiresCorrectToolForDrops().flammable(5, 120)));


    public static final Map<SandBlockType, Id<Block>> SAND = Helpers.mapOf(SandBlockType.class, type ->
        register(("sand/" + type.name()), type::create)
    );

    public static final Map<SandBlockType, Map<SandstoneBlockType, Id<Block>>> SANDSTONE = Helpers.mapOf(SandBlockType.class, color ->
        Helpers.mapOf(SandstoneBlockType.class, type ->
            register((type.name() + "_sandstone/" + color.name()), () -> new Block(withCurrentBlockId(type.properties(color))))
        )
    );

    public static final Map<SandBlockType, Map<SandstoneBlockType, DecorationBlockHolder>> SANDSTONE_DECORATIONS = Helpers.mapOf(SandBlockType.class, color ->
        Helpers.mapOf(SandstoneBlockType.class, type -> registerDecorations(
            type.name() + "_sandstone/" + color.name(),
            () -> new SlabBlock(withCurrentBlockId(type.properties(color))),
            () -> new StairBlock(SANDSTONE.get(color).get(type).get().defaultBlockState(), withCurrentBlockId(type.properties(color))),
            () -> new WallBlock(withCurrentBlockId(type.properties(color))),
            new Item.Properties()
        ))
    );

    public static final Map<GroundcoverBlockType, Id<Block>> GROUNDCOVER = Helpers.mapOf(GroundcoverBlockType.class, type ->
        register(("groundcover/" + type.name()), () -> new GroundcoverBlock(type), type.createBlockItem())
    );

    public static final Id<Block> SEA_ICE = register("sea_ice", () -> new SeaIceBlock(withCurrentBlockId(Properties.ofFullCopy(Blocks.ICE)).isValidSpawn(TFCBlocks::onlyColdMobs)));

    public static final Id<SnowPileBlock> SNOW_PILE = register("snow_pile", () -> new SnowPileBlock(ExtendedProperties.of(Blocks.SNOW).randomTicks().blockEntity(TFCBlockEntities.PILE).cloneItem(Blocks.SNOW)));
    public static final Id<IcePileBlock> ICE_PILE = register("ice_pile", () -> new IcePileBlock(ExtendedProperties.of(Blocks.ICE).randomTicks().blockEntity(TFCBlockEntities.PILE).cloneItem(Blocks.ICE)));
    public static final Id<ThinSpikeBlock> ICICLE = register("icicle", () -> new IcicleBlock(withCurrentBlockId(Properties.of()).mapColor(MapColor.ICE).pushReaction(PushReaction.POPPED).noLootTable().strength(0.4f).sound(BlockSoundSets.GLASS).noOcclusion()));

    public static final Id<ThinSpikeBlock> CALCITE = register("calcite", () -> new ThinSpikeBlock(withCurrentBlockId(Properties.of()).mapColor(MapColor.ICE).pushReaction(PushReaction.POPPED).noLootTable().strength(0.2f).sound(TFCSounds.THIN)));

    // Ores

    public static final Map<Rock, Map<Ore, Id<Block>>> ORES = Helpers.mapOf(Rock.class, rock ->
        Helpers.mapOf(Ore.class, ore -> (!ore.isGraded() && ore.hasBlock()), ore ->
            register(("ore/" + ore.name() + "/" + rock.name()), () -> ore.create(rock))
        )
    );

    public static final Map<Rock, Map<Ore, Map<Ore.Grade, Id<Block>>>> GRADED_ORES = Helpers.mapOf(Rock.class, rock ->
        Helpers.mapOf(Ore.class, Ore::isGraded, ore ->
            Helpers.mapOf(Ore.Grade.class, grade ->
                register(("ore/" + grade.name() + "_" + ore.name() + "/" + rock.name()), () -> ore.create(rock))
            )
        )
    );

    public static final Map<Ore, Id<Block>> SMALL_ORES = Helpers.mapOf(Ore.class, Ore::isGraded, type ->
        register(("ore/small_" + type.name()), () -> GroundcoverBlock.looseOre(withCurrentBlockId(Properties.of()).mapColor(MapColor.GRASS).strength(0.05F, 0.0F).sound(BlockSoundSets.NETHER_ORE).noCollision().pushReaction(PushReaction.POPPED)))
    );

    public static final Map<Rock, Map<OreDeposit, Id<Block>>> ORE_DEPOSITS = Helpers.mapOf(Rock.class, rock ->
        Helpers.mapOf(OreDeposit.class, ore ->
            register("deposit/" + ore.name() + "/" + rock.name(), () -> new Block(withCurrentBlockId(Block.Properties.of()).mapColor(MapColor.STONE).sound(BlockSoundSets.GRAVEL).strength(rock.category().hardness(2.0f)))) // Same hardness as gravel
        )
    );

    public static final Map<Rock, Map<Rock.BlockType, Id<Block>>> ROCK_BLOCKS = Helpers.mapOf(Rock.class, rock ->
        Helpers.mapOf(Rock.BlockType.class, type ->
            type.needsItem() ?
                register(("rock/" + type.name() + "/" + rock.name()), () -> type.create(rock), rock.createItemProperties()) :
                registerNoItem(("rock/" + type.name() + "/" + rock.name()), () -> type.create(rock))
        )
    );

    public static final Map<Rock, Map<Rock.BlockType, DecorationBlockHolder>> ROCK_DECORATIONS = Helpers.mapOf(Rock.class, rock ->
        Helpers.mapOf(Rock.BlockType.class, type -> type.hasVariants() || type == Rock.BlockType.MOSSY_COBBLE || type == Rock.BlockType.MOSSY_BRICKS, type -> registerDecorations(
            "rock/" + type.name() + "/" + rock.name(),
            () -> type.createSlab(rock),
            () -> type.createStairs(rock),
            () -> type.createWall(rock),
            rock.createItemProperties()
        ))
    );

    public static final Map<Rock, Id<Block>> ROCK_ANVILS = Helpers.mapOf(Rock.class, rock -> rock.category() == RockCategory.IGNEOUS_EXTRUSIVE || rock.category() == RockCategory.IGNEOUS_INTRUSIVE, rock ->
        register("rock/anvil/" + rock.name(), () -> new RockAnvilBlock(ExtendedProperties.of().mapColor(MapColor.STONE).sound(BlockSoundSets.STONE).strength(2, 10).requiresCorrectToolForDrops().cloneItem(TFCBlocks.ROCK_BLOCKS.get(rock).get(Rock.BlockType.RAW)).blockEntity(TFCBlockEntities.ANVIL)), b -> new BlockItem(b, rock.createItemProperties()))
    );

    public static final Map<Rock, Id<Block>> MAGMA_BLOCKS = Helpers.mapOf(Rock.class, rock -> rock.category() == RockCategory.IGNEOUS_EXTRUSIVE || rock.category() == RockCategory.IGNEOUS_INTRUSIVE, rock ->
        register("rock/magma/" + rock.name(), () -> new TFCMagmaBlock(ExtendedProperties.of().pathType(PathType.LAVA).mapColor(MapColor.NETHER).requiresCorrectToolForDrops().lightLevel(s -> 6).randomTicks().strength(0.5F).isValidSpawn((state, level, pos, type) -> type.fireImmune()).hasPostProcess(TFCBlocks::always)), b -> new BlockItem(b, rock.createItemProperties()))
    );

    public static final Id<Block> HYDROTHERMAL_VENT = register("hydrothermal_vent", () -> new HydrothermalVentBlock(ExtendedProperties.of().pathType(PathType.FIRE).mapColor(MapColor.COLOR_GRAY).noLootTable().strength(4f).isValidSpawn((state, level, pos, type) -> type.fireImmune())));

    // Metals

    public static final Map<Metal, Map<Metal.BlockType, Id<Block>>> METALS = Helpers.mapOf(Metal.class, metal ->
        Helpers.mapOf(Metal.BlockType.class, type -> type.has(metal), type ->
            register(type.createName(metal), type.create(metal), type.createBlockItem(new Item.Properties().rarity(metal.rarity())))
        )
    );

    // Wood

    public static final Map<Wood, Map<Wood.BlockType, Id<Block>>> WOODS = Helpers.mapOf(Wood.class, wood ->
        Helpers.mapOf(Wood.BlockType.class, type ->
            register(type.nameFor(wood), type.create(wood), type.createBlockItem(wood, new Item.Properties()))
        )
    );

    public static final Map<Wood, Map<Metal, Id<TFCCeilingHangingSignBlock>>> CEILING_HANGING_SIGNS = registerHangingSigns("hanging_sign", TFCCeilingHangingSignBlock::new);
    public static final Map<Wood, Map<Metal, Id<TFCWallHangingSignBlock>>> WALL_HANGING_SIGNS = registerHangingSigns("wall_hanging_sign", TFCWallHangingSignBlock::new);

    private static <B extends SignBlock> Map<Wood, Map<Metal, Id<B>>> registerHangingSigns(String variant, BiFunction<ExtendedProperties, WoodType, B> factory)
    {
        return Helpers.mapOf(Wood.class, wood ->
            Helpers.mapOf(Metal.class, Metal::allParts, metal -> register(
                "wood/" + variant + "/" + metal.getSerializedName() + "/" + wood.getSerializedName(),
                () -> factory.apply(ExtendedProperties.of(wood.woodColor()).sound(BlockSoundSets.WOOD).noCollission().strength(1F).flammableLikePlanks().blockEntity(TFCBlockEntities.HANGING_SIGN).ticks(SignBlockEntity::tick), wood.getVanillaWoodType()),
                (Function<B, BlockItem>) null)
            )
        );
    }

    public static final Id<Block> PALM_MOSAIC = register("wood/planks/palm_mosaic", () -> new Block(withCurrentBlockId(Properties.ofFullCopy(Blocks.BAMBOO_MOSAIC))));
    public static final Id<Block> PALM_MOSAIC_STAIRS = register("wood/planks/palm_mosaic_stairs", () -> new TFCStairBlock(() -> PALM_MOSAIC.get().defaultBlockState(), ExtendedProperties.of(Blocks.BAMBOO_MOSAIC_STAIRS).flammableLikePlanks()));
    public static final Id<Block> PALM_MOSAIC_SLAB = register("wood/planks/palm_mosaic_slab", () -> new TFCSlabBlock(ExtendedProperties.of(Blocks.BAMBOO_MOSAIC_SLAB).flammableLikePlanks()));

    public static final Id<Block> GOLDEN_BAMBOO_BLOCK = register("golden_bamboo_block", () -> new BambooBlock(ExtendedProperties.of(Blocks.BAMBOO_BLOCK)));
    public static final Id<Block> TREE_ROOTS = register("tree_roots", () -> new TreeRootsBlock(ExtendedProperties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(0.7F).randomTicks().sound(BlockSoundSets.MANGROVE_ROOTS).noOcclusion().isSuffocating(TFCBlocks::never).isViewBlocking(TFCBlocks::neverViewBlocking).noOcclusion().ignitedByLava()));

    // Flora

    public static final Map<Plant, Id<Block>> PLANTS = Helpers.mapOf(Plant.class, plant ->
        register(("plant/" + plant.name()), plant::create, plant.createBlockItem(new Item.Properties()))
    );

    public static final Map<Plant, Id<Block>> POTTED_PLANTS = Helpers.mapOf(Plant.class, Plant::hasFlowerPot, plant ->
        registerNoItem(("plant/potted/" + plant.name()), () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PLANTS.get(plant), withCurrentBlockId(BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_ACACIA_SAPLING))))
    );

    public static final Map<Crop, Id<Block>> CROPS = Helpers.mapOf(Crop.class, crop ->
        registerNoItem("crop/" + crop.name(), crop::create)
    );

    public static final Map<Crop, Id<Block>> DEAD_CROPS = Helpers.mapOf(Crop.class, crop ->
        registerNoItem("dead_crop/" + crop.name(), crop::createDead)
    );

    public static final Map<Crop, Id<Block>> WILD_CROPS = Helpers.mapOf(Crop.class, crop ->
        register("wild_crop/" + crop.name(), crop::createWild)
    );

    public static final Map<Coral, Map<Coral.BlockType, Id<Block>>> CORAL = Helpers.mapOf(Coral.class, color ->
        Helpers.mapOf(Coral.BlockType.class, type ->
            register("coral/" + color.toString() + "_" + type.toString(), type.create(color), type.createBlockItem(new Item.Properties()))
        )
    );

    public static final Id<Block> PINE_KRUMMHOLZ = register("plant/pine_krummholz", () -> new KrummholzBlock(ExtendedProperties.of().mapColor(MapColor.PLANT).strength(8f).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED).flammableLikeLogs()));
    public static final Id<Block> SPRUCE_KRUMMHOLZ = register("plant/spruce_krummholz", () -> new KrummholzBlock(ExtendedProperties.of().mapColor(MapColor.PLANT).strength(8f).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED).flammableLikeLogs()));
    public static final Id<Block> WHITE_CEDAR_KRUMMHOLZ = register("plant/white_cedar_krummholz", () -> new KrummholzBlock(ExtendedProperties.of().mapColor(MapColor.PLANT).strength(8f).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED).flammableLikeLogs()));
    public static final Id<Block> DOUGLAS_FIR_KRUMMHOLZ = register("plant/douglas_fir_krummholz", () -> new KrummholzBlock(ExtendedProperties.of().mapColor(MapColor.PLANT).strength(8f).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED).flammableLikeLogs()));
    public static final Id<Block> ASPEN_KRUMMHOLZ = register("plant/aspen_krummholz", () -> new KrummholzBlock(ExtendedProperties.of().mapColor(MapColor.PLANT).strength(8f).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED).flammableLikeLogs()));
    public static final Id<Block> POTTED_PINE_KRUMMHOLZ = registerNoItem("plant/potted/pine_krummholz", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PINE_KRUMMHOLZ, withCurrentBlockId(BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_ACACIA_SAPLING))));
    public static final Id<Block> POTTED_SPRUCE_KRUMMHOLZ = registerNoItem("plant/potted/spruce_krummholz", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PINE_KRUMMHOLZ, withCurrentBlockId(BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_ACACIA_SAPLING))));
    public static final Id<Block> POTTED_WHITE_CEDAR_KRUMMHOLZ = registerNoItem("plant/potted/white_cedar_krummholz", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PINE_KRUMMHOLZ, withCurrentBlockId(BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_ACACIA_SAPLING))));
    public static final Id<Block> POTTED_DOUGLAS_FIR_KRUMMHOLZ = registerNoItem("plant/potted/douglas_fir_krummholz", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PINE_KRUMMHOLZ, withCurrentBlockId(BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_ACACIA_SAPLING))));
    public static final Id<Block> POTTED_ASPEN_KRUMMHOLZ = registerNoItem("plant/potted/aspen_krummholz", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PINE_KRUMMHOLZ, withCurrentBlockId(BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_ACACIA_SAPLING))));

    public static final Id<Block> ROTTEN_PUMPKIN = registerNoItem("rotten_pumpkin", () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.COLOR_ORANGE).strength(1.0F).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED)));
    public static final Id<Block> ROTTEN_MELON = registerNoItem("rotten_melon", () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.COLOR_GREEN).strength(1.0F).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED)));
    public static final Id<Block> PUMPKIN = register("pumpkin", () -> new TFCPumpkinBlock(ExtendedProperties.of(MapColor.COLOR_ORANGE).strength(1.0F).sound(BlockSoundSets.WOOD).blockEntity(TFCBlockEntities.DECAYING).serverTicks(DecayingBlockEntity::serverTick).instrument(NoteBlockInstrument.DIDGERIDOO).pushReaction(PushReaction.POPPED), ROTTEN_PUMPKIN), b -> new BlockItem(b, withCurrentBlockItemId(new Item.Properties())));
    public static final Id<Block> MELON = register("melon", () -> new DecayingBlock(ExtendedProperties.of(MapColor.COLOR_GREEN).strength(1.0F).sound(BlockSoundSets.WOOD).blockEntity(TFCBlockEntities.DECAYING).serverTicks(DecayingBlockEntity::serverTick).instrument(NoteBlockInstrument.DIDGERIDOO).pushReaction(PushReaction.POPPED), ROTTEN_MELON), b -> new BlockItem(b, withCurrentBlockItemId(new Item.Properties())));

    public static final Id<Block> SEA_PICKLE = register("sea_pickle", () -> new TFCSeaPickleBlock(withCurrentBlockId(Properties.of()).pushReaction(PushReaction.POPPED).mapColor(MapColor.COLOR_GREEN).pushReaction(PushReaction.POPPED).lightLevel((state) -> TFCSeaPickleBlock.isDead(state) ? 0 : 3 + 3 * state.getValue(SeaPickleBlock.PICKLES)).sound(BlockSoundSets.SLIME_BLOCK).noOcclusion()));

    public static final Map<FruitBlocks.StationaryBush, Id<Block>> STATIONARY_BUSHES = Helpers.mapOf(FruitBlocks.StationaryBush.class, bush -> register("plant/" + bush.name() + "_bush", bush::create, bush::createItem));
    public static final Map<FruitBlocks.SpreadingBush, Id<Block>> SPREADING_CANES = Helpers.mapOf(FruitBlocks.SpreadingBush.class, bush -> registerNoItem("plant/" + bush.name() + "_bush_cane", bush::createCane));
    public static final Map<FruitBlocks.SpreadingBush, Id<Block>> SPREADING_BUSHES = Helpers.mapOf(FruitBlocks.SpreadingBush.class, bush -> register("plant/" + bush.name() + "_bush", bush::createBush, bush::createItem));
    public static final Id<Block> CRANBERRY_BUSH = register("plant/cranberry_bush", FruitBlocks::createCranberry, FruitBlocks::createCranberryItem);

    public static final Id<Block> DEAD_BERRY_BUSH = registerNoItem("plant/dead_berry_bush", () -> new DeadBerryBushBlock(ExtendedProperties.of(MapColor.PLANT).strength(0.6f).noOcclusion().sound(BlockSoundSets.SWEET_BERRY_BUSH).randomTicks().blockEntity(TFCBlockEntities.TICK_COUNTER).flammable(120, 90)));
    public static final Id<Block> DEAD_BANANA_PLANT = registerNoItem("plant/dead_banana_plant", () -> new DeadBananaPlantBlock(ExtendedProperties.of(MapColor.PLANT).strength(0.6f).noOcclusion().sound(BlockSoundSets.SWEET_BERRY_BUSH).blockEntity(TFCBlockEntities.TICK_COUNTER).flammable(120, 90)));
    public static final Id<Block> DEAD_CANE = registerNoItem("plant/dead_cane", () -> new DeadCaneBlock(ExtendedProperties.of(MapColor.PLANT).strength(0.6f).noOcclusion().sound(BlockSoundSets.SWEET_BERRY_BUSH).randomTicks().blockEntity(TFCBlockEntities.TICK_COUNTER).flammable(120, 90)));
    public static final Map<FruitBlocks.Tree, Id<Block>> FRUIT_TREE_LEAVES = Helpers.mapOf(FruitBlocks.Tree.class, tree -> register("plant/" + tree.name() + "_leaves", tree::createLeaves));
    public static final Map<FruitBlocks.Tree, Id<Block>> FRUIT_TREE_BRANCHES = Helpers.mapOf(FruitBlocks.Tree.class, tree -> registerNoItem("plant/" + tree.name() + "_branch", tree::createBranch));
    public static final Map<FruitBlocks.Tree, Id<Block>> FRUIT_TREE_GROWING_BRANCHES = Helpers.mapOf(FruitBlocks.Tree.class, tree -> registerNoItem("plant/" + tree.name() + "_growing_branch", tree::createGrowingBranch));
    public static final Map<FruitBlocks.Tree, Id<Block>> FRUIT_TREE_SAPLINGS = Helpers.mapOf(FruitBlocks.Tree.class, tree -> register("plant/" + tree.name() + "_sapling", tree::createSapling, tree::createSaplingItem));
    public static final Map<FruitBlocks.Tree, Id<Block>> FRUIT_TREE_POTTED_SAPLINGS = Helpers.mapOf(FruitBlocks.Tree.class, tree -> registerNoItem("plant/potted/" + tree.name() + "_sapling", tree::createPottedSapling));
    public static final Id<Block> BANANA_PLANT = registerNoItem("plant/banana_plant", FruitBlocks::createBananaPlant);
    public static final Id<Block> BANANA_SAPLING = register("plant/banana_sapling", FruitBlocks::createBananaSapling, FruitBlocks::createBananaSaplingItem);
    public static final Id<Block> BANANA_POTTED_SAPLING = registerNoItem("plant/potted/banana_sapling", FruitBlocks::createPottedBananaSapling);

    // Decorations

    public static final Id<Block> PLAIN_ALABASTER = register("alabaster/raw", () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(1.5F, 6.0F)));
    public static final Id<Block> PLAIN_ALABASTER_BRICKS = register("alabaster/bricks", () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(1.5F, 6.0F)));
    public static final Id<Block> PLAIN_POLISHED_ALABASTER = register("alabaster/polished", () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(1.5F, 6.0F)));

    public static final Id<Block> AGGREGATE = register("aggregate", () -> new ColoredBlock(-8356741, withCurrentBlockId(Properties.ofFullCopy(Blocks.GRAVEL)).strength(0.6F).sound(BlockSoundSets.GRAVEL)));

    public static final Map<DyeColor, Id<Block>> RAW_ALABASTER = Helpers.mapOf(DyeColor.class, color ->
        register(("alabaster/raw/" + color.getName()), () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).requiresCorrectToolForDrops().strength(1.0F, 6.0F)))
    );
    public static final Map<DyeColor, Id<Block>> ALABASTER_BRICKS = Helpers.mapOf(DyeColor.class, color ->
        register(("alabaster/bricks/" + color.getName()), () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).requiresCorrectToolForDrops().strength(1.5F, 6.0F)))
    );
    public static final Map<DyeColor, Id<Block>> POLISHED_ALABASTER = Helpers.mapOf(DyeColor.class, color ->
        register(("alabaster/polished/" + color.getName()), () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).requiresCorrectToolForDrops().strength(1.5F, 6.0F)))
    );

    public static final Map<DyeColor, DecorationBlockHolder> ALABASTER_BRICK_DECORATIONS = Helpers.mapOf(DyeColor.class, color -> registerDecorations(
        "alabaster/bricks/" + color.getName(),
        () -> new SlabBlock(withCurrentBlockId(Properties.of()).mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).requiresCorrectToolForDrops().strength(1.5F, 6.0F)),
        () -> new StairBlock(ALABASTER_BRICKS.get(color).get().defaultBlockState(), withCurrentBlockId(Properties.of()).mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).requiresCorrectToolForDrops().strength(1.5F, 6.0F)),
        () -> new WallBlock(withCurrentBlockId(Properties.of()).mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).requiresCorrectToolForDrops().strength(1.5F, 6.0F)),
        new Item.Properties()
    ));

    public static final Map<DyeColor, DecorationBlockHolder> ALABASTER_POLISHED_DECORATIONS = Helpers.mapOf(DyeColor.class, color -> registerDecorations(
        "alabaster/polished/" + color.getName(),
        () -> new SlabBlock(withCurrentBlockId(Properties.of()).mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).requiresCorrectToolForDrops().strength(1.5F, 6.0F)),
        () -> new StairBlock(ALABASTER_BRICKS.get(color).get().defaultBlockState(), withCurrentBlockId(Properties.of()).mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).requiresCorrectToolForDrops().strength(1.5F, 6.0F)),
        () -> new WallBlock(withCurrentBlockId(Properties.of()).mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).requiresCorrectToolForDrops().strength(1.5F, 6.0F)),
        new Item.Properties()
    ));

    public static final Map<DyeColor, Id<Block>> COLORED_POURED_GLASS = Helpers.mapOf(DyeColor.class, color -> register(color.getSerializedName() + "_poured_glass", () -> new PouredGlassBlock(ExtendedProperties.of().pushReaction(PushReaction.POPPED).strength(0.3F).sound(BlockSoundSets.GLASS).noOcclusion().requiresCorrectToolForDrops(), () -> PouredGlassBlock.getStainedGlass(color))));
    public static final Id<Block> POURED_GLASS = register("poured_glass", () -> new PouredGlassBlock(ExtendedProperties.of().strength(0.3F).sound(BlockSoundSets.GLASS).pushReaction(PushReaction.POPPED).noOcclusion().requiresCorrectToolForDrops(), () -> Items.GLASS_PANE));
    public static final Id<Block> HOT_POURED_GLASS = registerNoItem("hot_poured_glass", () -> new HotPouredGlassBlock(ExtendedProperties.of().strength(0.3F).lightLevel(s -> 10).sound(BlockSoundSets.GLASS).pushReaction(PushReaction.POPPED).noOcclusion().noLootTable().pathType(PathType.FIRE).blockEntity(TFCBlockEntities.HOT_POURED_GLASS).ticks(HotPouredGlassBlockEntity::tick)));
    public static final Id<Block> GLASS_BASIN = registerNoItem("glass_basin", () -> new GlassBasinBlock(ExtendedProperties.of().strength(0.3f).lightLevel(s -> 10).sound(BlockSoundSets.GLASS).pushReaction(PushReaction.POPPED).noOcclusion().noLootTable().pathType(PathType.FIRE).blockEntity(TFCBlockEntities.GLASS_BASIN).dynamicShape().ticks(GlassBasinBlockEntity::ticks)));

    public static final Id<Block> REINFORCED_FIRE_BRICKS = register("reinforced_fire_bricks", () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.COLOR_RED).requiresCorrectToolForDrops().strength(2.0F, 6.0F)));
    public static final Id<Block> FIRE_BRICKS = register("fire_bricks", () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.COLOR_RED).requiresCorrectToolForDrops().strength(2.0F, 6.0F)));
    public static final Id<Block> FIRE_BRICK_SHELF = register("fire_brick_shelf", () -> new ShelfBlock(ExtendedProperties.of().mapColor(MapColor.COLOR_RED).strength(2.0F, 6.0F).noOcclusion().strength(2.5f).blockEntity(TFCBlockEntities.SHELF), true));
    public static final Id<Block> FIREPROOF_DOOR = register("fireproof_door", () -> new TFCDoorBlock(ExtendedProperties.of().sound(BlockSoundSets.COPPER).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 6.0F).noOcclusion(), BlockSetType.COPPER));
    public static final Id<Block> FIREBOX = register("firebox", () -> new FireboxBlock(ExtendedProperties.of().mapColor(MapColor.COLOR_BROWN).sound(BlockSoundSets.COPPER).strength(6f).lightLevel(litBlockEmission(15)).blockEntity(TFCBlockEntities.FIREBOX).serverTicks(FireboxBlockEntity::serverTick)));
    public static final Id<Block> FIRE_CLAY_BLOCK = register("fire_clay_block", () -> new Block(withCurrentBlockId(Properties.of()).mapColor(MapColor.CLAY).strength(0.6F).sound(BlockSoundSets.GRAVEL)));

    public static final Id<Block> WATTLE = register("wattle", () -> new WattleBlock(ExtendedProperties.of(MapColor.WOOD).strength(0.3F).noOcclusion().sound(BlockSoundSets.SCAFFOLDING).flammable(60, 30)));
    public static final Id<Block> UNSTAINED_WATTLE = register("wattle/unstained", () -> new StainedWattleBlock(ExtendedProperties.of(MapColor.WOOD).strength(0.3F).sound(BlockSoundSets.SCAFFOLDING).flammable(60, 30)));
    public static final Map<DyeColor, Id<Block>> STAINED_WATTLE = Helpers.mapOf(DyeColor.class, color ->
        register("wattle/" + color.getName(), () -> new StainedWattleBlock(ExtendedProperties.of(MapColor.WOOD).strength(0.3F).sound(BlockSoundSets.SCAFFOLDING).flammable(60, 30)))
    );

    // Misc

    public static final Id<Block> THATCH = register("thatch", () -> new ThatchBlock(ExtendedProperties.of(MapColor.SAND).strength(0.6F, 0.4F).noOcclusion().isViewBlocking(TFCBlocks::neverViewBlocking).sound(TFCSounds.THATCH).flammable(50, 100)));
    public static final Id<Block> THATCH_BED = register("thatch_bed", () -> new ThatchBedBlock(ExtendedProperties.of(MapColor.SAND).sound(TFCSounds.THATCH).strength(0.6F, 0.4F).flammable(50, 100).pushReaction(PushReaction.POPPED).blockEntity(TFCBlockEntities.THATCH_BED)), b -> new BlockItem(b, withCurrentBlockItemId(new Item.Properties())));
    public static final Id<Block> LOG_PILE = registerNoItem("log_pile", () -> new LogPileBlock(ExtendedProperties.of(MapColor.WOOD).strength(0.6F).sound(BlockSoundSets.WOOD).flammable(60, 30).blockEntity(TFCBlockEntities.LOG_PILE)));
    public static final Id<Block> BURNING_LOG_PILE = registerNoItem("burning_log_pile", () -> new BurningLogPileBlock(ExtendedProperties.of(MapColor.WOOD).randomTicks().strength(0.6F).sound(BlockSoundSets.WOOD).flammableLikeLogs().blockEntity(TFCBlockEntities.BURNING_LOG_PILE).serverTicks(BurningLogPileBlockEntity::serverTick).cloneItem(Items.CHARCOAL).noOcclusion()));
    public static final Id<Block> FIREPIT = register("firepit", () -> new FirepitBlock(ExtendedProperties.of(MapColor.DIRT).strength(0.4F, 0.4F).sound(BlockSoundSets.NETHER_WART).randomTicks().noOcclusion().lightLevel(litBlockEmission(15)).blockEntity(TFCBlockEntities.FIREPIT).pathType(PathType.FIRE).<AbstractFirepitBlockEntity<?>>ticks(AbstractFirepitBlockEntity::serverTick, AbstractFirepitBlockEntity::clientTick)));
    public static final Id<Block> STOVE = register("stove", () -> new StoveBlock(ExtendedProperties.of(MapColor.METAL).strength(3).sound(BlockSoundSets.METAL).randomTicks().noOcclusion().lightLevel(litBlockEmission(15)).blockEntity(TFCBlockEntities.FIREPIT).pathType(PathType.FIRE).<AbstractFirepitBlockEntity<?>>ticks(AbstractFirepitBlockEntity::serverTick, AbstractFirepitBlockEntity::clientTick)));
    public static final Id<Block> STOVE_POT = register("stove_pot", () -> new StovePotBlock(ExtendedProperties.of(MapColor.METAL).strength(3F).sound(BlockSoundSets.METAL).randomTicks().noOcclusion().lightLevel(litBlockEmission(15)).blockEntity(TFCBlockEntities.POT).pathType(PathType.FIRE).<AbstractFirepitBlockEntity<?>>ticks(AbstractFirepitBlockEntity::serverTick, AbstractFirepitBlockEntity::clientTick)));

    public static final Id<Block> GRILL = register("grill", () -> new GrillBlock(ExtendedProperties.of(MapColor.DIRT).strength(0.4F, 0.4F).sound(BlockSoundSets.NETHER_WART).randomTicks().noOcclusion().lightLevel(litBlockEmission(15)).blockEntity(TFCBlockEntities.GRILL).pathType(PathType.FIRE).<AbstractFirepitBlockEntity<?>>ticks(AbstractFirepitBlockEntity::serverTick, AbstractFirepitBlockEntity::clientTick)));
    public static final Id<Block> POT = register("pot", () -> new PotBlock(ExtendedProperties.of(MapColor.DIRT).strength(0.4F, 0.4F).sound(BlockSoundSets.NETHER_WART).randomTicks().noOcclusion().lightLevel(litBlockEmission(15)).blockEntity(TFCBlockEntities.POT).pathType(PathType.FIRE).<AbstractFirepitBlockEntity<?>>ticks(AbstractFirepitBlockEntity::serverTick, AbstractFirepitBlockEntity::clientTick)));
    public static final Id<Block> BELLOWS = register("bellows", () -> new BellowsBlock(ExtendedProperties.of(MapColor.WOOD).noOcclusion().dynamicShape().pushReaction(PushReaction.POPPED).sound(BlockSoundSets.WOOD).strength(3.0f).blockEntity(TFCBlockEntities.BELLOWS).ticks(BellowsBlockEntity::tickBoth)));
    public static final Id<Block> POWDERKEG = register("powderkeg", () -> new PowderkegBlock(ExtendedProperties.of(MapColor.WOOD).noOcclusion().dynamicShape().sound(BlockSoundSets.WOOD).strength(2.5f).blockEntity(TFCBlockEntities.POWDERKEG).serverTicks(PowderkegBlockEntity::serverTick)), block -> new TooltipBlockItem(block, withCurrentBlockItemId(new Item.Properties())));
    public static final Id<Block> BARREL_RACK = register("barrel_rack", () -> new BarrelRackBlock(ExtendedProperties.of(MapColor.WOOD).sound(BlockSoundSets.WOOD).flammableLikePlanks().strength(4f)));

    public static final Id<Block> PLACED_ITEM = registerNoItem("placed_item", () -> new PlacedItemBlock(ExtendedProperties.of().instabreak().sound(BlockSoundSets.STEM).noOcclusion().blockEntity(TFCBlockEntities.PLACED_ITEM)));
    public static final Id<Block> SCRAPING = registerNoItem("scraping", () -> new ScrapingBlock(ExtendedProperties.of().strength(0.2F).sound(BlockSoundSets.STEM).noOcclusion().blockEntity(TFCBlockEntities.SCRAPING)));
    public static final Id<Block> PIT_KILN = registerNoItem("pit_kiln", () -> new PitKilnBlock(ExtendedProperties.of(MapColor.WOOD).sound(BlockSoundSets.WOOD).strength(0.6f).noOcclusion().blockEntity(TFCBlockEntities.PIT_KILN).serverTicks(PitKilnBlockEntity::serverTick)));
    public static final Id<Block> QUERN = register("quern", () -> new QuernBlock(ExtendedProperties.of().mapColor(MapColor.STONE).strength(0.5F, 2.0F).sound(BlockSoundSets.BASALT).noOcclusion().blockEntity(TFCBlockEntities.QUERN).ticks(QuernBlockEntity::serverTick, QuernBlockEntity::clientTick)));
    public static final Id<Block> CHARCOAL_PILE = registerNoItem("charcoal_pile", () -> new CharcoalPileBlock(withCurrentBlockId(Properties.of()).mapColor(MapColor.COLOR_BLACK).strength(0.2F).sound(TFCSounds.CHARCOAL).pushReaction(PushReaction.POPPED).isViewBlocking((state, level, pos, nearPlaneBox) -> state.getValue(CharcoalPileBlock.LAYERS) >= 8).isSuffocating((state, level, pos) -> state.getValue(CharcoalPileBlock.LAYERS) >= 8)));
    public static final Id<Block> CHARCOAL_FORGE = registerNoItem("charcoal_forge", () -> new CharcoalForgeBlock(ExtendedProperties.of(MapColor.COLOR_BLACK).pushReaction(PushReaction.POPPED).strength(0.2F).randomTicks().sound(TFCSounds.CHARCOAL).lightLevel(state -> state.getValue(CharcoalForgeBlock.HEAT) * 2).pathType(PathType.FIRE).blockEntity(TFCBlockEntities.CHARCOAL_FORGE).serverTicks(CharcoalForgeBlockEntity::serverTick)));

    public static final Id<Block> TORCH = registerNoItem("torch", () -> new TFCTorchBlock(ExtendedProperties.of().noCollission().instabreak().randomTicks().lightLevel(state -> 14).sound(BlockSoundSets.WOOD).blockEntity(TFCBlockEntities.TICK_COUNTER).pushReaction(PushReaction.POPPED), ParticleTypes.FLAME));
    public static final Id<Block> WALL_TORCH = registerNoItem("wall_torch", () -> new TFCWallTorchBlock(ExtendedProperties.of().noCollission().instabreak().randomTicks().lightLevel(state -> 14).sound(BlockSoundSets.WOOD).dropsLike(TORCH).blockEntity(TFCBlockEntities.TICK_COUNTER).pushReaction(PushReaction.POPPED), ParticleTypes.FLAME));
    public static final Id<Block> DEAD_TORCH = registerNoItem("dead_torch", () -> new DeadTorchBlock(ExtendedProperties.of().noCollission().instabreak().cloneItem(TFCBlocks.TORCH).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED), ParticleTypes.FLAME));
    public static final Id<Block> DEAD_WALL_TORCH = registerNoItem("dead_wall_torch", () -> new DeadWallTorchBlock(ExtendedProperties.of().noCollission().instabreak().sound(BlockSoundSets.WOOD).cloneItem(TFCBlocks.TORCH).dropsLike(DEAD_TORCH).pushReaction(PushReaction.POPPED), ParticleTypes.FLAME));
    public static final Id<Block> JACK_O_LANTERN = register("jack_o_lantern", () -> new JackOLanternBlock(ExtendedProperties.of(MapColor.COLOR_ORANGE).strength(1.0F).sound(BlockSoundSets.WOOD).randomTicks().lightLevel(alwaysLit()).blockEntity(TFCBlockEntities.TICK_COUNTER), () -> Blocks.CARVED_PUMPKIN));
    public static final Id<Block> BRONZE_BELL = register("bronze_bell", () -> new TFCBellBlock(ExtendedProperties.of(MapColor.GOLD).requiresCorrectToolForDrops().strength(5.0F).sound(BlockSoundSets.ANVIL).blockEntity(TFCBlockEntities.BELL).ticks(BellBlockEntity::serverTick, BellBlockEntity::clientTick), 0.8f, "bronze"));
    public static final Id<Block> BRASS_BELL = register("brass_bell", () -> new TFCBellBlock(ExtendedProperties.of(MapColor.GOLD).requiresCorrectToolForDrops().strength(5.0F).sound(BlockSoundSets.ANVIL).blockEntity(TFCBlockEntities.BELL).ticks(BellBlockEntity::serverTick, BellBlockEntity::clientTick), 0.6f, "brass"));

    public static final Id<Block> CRUCIBLE = register("crucible", () -> new CrucibleBlock(ExtendedProperties.of(MapColor.METAL).strength(3).sound(BlockSoundSets.METAL).blockEntity(TFCBlockEntities.CRUCIBLE).serverTicks(CrucibleBlockEntity::serverTick)), block -> new TooltipBlockItem(block, withCurrentBlockItemId(new Item.Properties())));
    public static final Id<Block> COMPOSTER = register("composter", () -> new TFCComposterBlock(ExtendedProperties.of(MapColor.WOOD).strength(0.6F).noOcclusion().sound(BlockSoundSets.WOOD).randomTicks().flammable(60, 90).blockEntity(TFCBlockEntities.COMPOSTER)));
    public static final Id<Block> BLOOMERY = register("bloomery", () -> new BloomeryBlock(ExtendedProperties.of(MapColor.METAL).strength(3).sound(BlockSoundSets.METAL).lightLevel(litBlockEmission(15)).blockEntity(TFCBlockEntities.BLOOMERY).serverTicks(BloomeryBlockEntity::serverTick)));
    public static final Id<Block> BLAST_FURNACE = register("blast_furnace", () -> new BlastFurnaceBlock(ExtendedProperties.of(MapColor.METAL).strength(5f).sound(BlockSoundSets.METAL).lightLevel(litBlockEmission(15)).blockEntity(TFCBlockEntities.BLAST_FURNACE).serverTicks(BlastFurnaceBlockEntity::serverTick)));
    public static final Id<Block> BLOOM = registerNoItem("bloom", () -> new BloomBlock(ExtendedProperties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(3F, 6F).noOcclusion().blockEntity(TFCBlockEntities.BLOOM)));
    public static final Id<Block> MOLTEN = registerNoItem("molten", () -> new MoltenBlock(ExtendedProperties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(-1.0F, 3600000.0F).noOcclusion().lightLevel(litBlockEmission(15)).pathType(PathType.FIRE)));
    public static final Id<Block> WOODEN_BOWL = registerNoItem("wooden_bowl", () -> new BowlBlock(ExtendedProperties.of().mapColor(MapColor.WOOD).sound(BlockSoundSets.WOOD).strength(0.3f).noOcclusion().blockEntity(TFCBlockEntities.BOWL))); // No item, since we use the vanilla one
    public static final Id<Block> CERAMIC_BOWL = register("ceramic/bowl", () -> new BowlBlock(ExtendedProperties.of().mapColor(MapColor.STONE).sound(BlockSoundSets.STONE).strength(0.3f).noOcclusion().blockEntity(TFCBlockEntities.BOWL)));

    public static final Id<Block> NEST_BOX = register("nest_box", () -> new NestBoxBlock(ExtendedProperties.of(MapColor.WOOD).strength(3f).noOcclusion().sound(TFCSounds.THATCH).blockEntity(TFCBlockEntities.NEST_BOX).serverTicks(NestBoxBlockEntity::serverTick).flammable(60, 30)));

    public static final Id<Block> LIGHT = register("light", () -> new TFCLightBlock(withCurrentBlockId(Properties.ofFullCopy(Blocks.LIGHT))
        .replaceable().lightLevel(state -> state.getValue(TFCLightBlock.LEVEL)).randomTicks()
        .mapColor(MapColor.NONE) // Need to override map color so it doesn't use the default (which checks waterlogged property)
    ));
    public static final Id<Block> FRESHWATER_BUBBLE_COLUMN = registerNoItem("freshwater_bubble_column", () -> new TFCBubbleColumnBlock(withCurrentBlockId(Properties.ofFullCopy(Blocks.BUBBLE_COLUMN)).noCollision().noLootTable(), () -> Fluids.WATER));
    public static final Id<Block> SALTWATER_BUBBLE_COLUMN = registerNoItem("saltwater_bubble_column", () -> new TFCBubbleColumnBlock(withCurrentBlockId(Properties.ofFullCopy(Blocks.BUBBLE_COLUMN)).noCollision().noLootTable(), TFCFluids.SALT_WATER::getSource));
    public static final Id<Block> SPRING_WATER_BUBBLE_COLUMN = registerNoItem("spring_water_bubble_column", () -> new TFCBubbleColumnBlock(withCurrentBlockId(Properties.ofFullCopy(Blocks.BUBBLE_COLUMN)).noCollision().noLootTable(), TFCFluids.SPRING_WATER::getSource));

    public static final Id<Block> INGOT_PILE = registerNoItem("ingot_pile", () -> new IngotPileBlock(ExtendedProperties.of(MapColor.METAL).strength(4, 60).sound(BlockSoundSets.METAL).noOcclusion().blockEntity(TFCBlockEntities.INGOT_PILE)));
    public static final Id<Block> DOUBLE_INGOT_PILE = registerNoItem("double_ingot_pile", () -> new DoubleIngotPileBlock(ExtendedProperties.of(MapColor.METAL).strength(4, 60).sound(BlockSoundSets.METAL).noOcclusion().blockEntity(TFCBlockEntities.INGOT_PILE)));

    public static final Id<Block> CAKE = register("cake", () -> new TFCCakeBlock(withCurrentBlockId(Properties.ofFullCopy(Blocks.CAKE)).strength(0.5f).sound(BlockSoundSets.WOOL)));
    public static final Id<Block> CANDLE_CAKE = registerNoItem("candle_cake", () -> new TFCCandleCakeBlock(ExtendedProperties.of(Blocks.CANDLE_CAKE).strength(0.5f).sound(BlockSoundSets.WOOL).randomTicks().lightLevel(litBlockEmission(3)).blockEntity(TFCBlockEntities.TICK_COUNTER).cloneItem(Blocks.CAKE)));
    public static final Id<Block> CANDLE = register("candle", () -> new TFCCandleBlock(ExtendedProperties.of(Blocks.CANDLE).mapColor(MapColor.SAND).randomTicks().noOcclusion().strength(0.1F).sound(BlockSoundSets.CANDLE).lightLevel(TFCCandleBlock.LIGHTING_SCALE).blockEntity(TFCBlockEntities.TICK_COUNTER)), b -> new CandleBlockItem(withCurrentBlockItemId(new Item.Properties()), b, TFCBlocks.CANDLE_CAKE));

    public static final Id<Block> ROPE = registerNoItem("rope", () -> new GroundedRopeBlock(ExtendedProperties.of().mapColor(DyeColor.BROWN).noOcclusion().strength(1f).sound(BlockSoundSets.WOOL)));
    public static final Id<Block> HANGING_ROPE = registerNoItem("hanging_rope", () -> new HangingRopeBlock(ExtendedProperties.of().mapColor(DyeColor.BROWN).noOcclusion().strength(1f).sound(BlockSoundSets.WOOL)));
    public static final Id<Block> STEEL_ROPE_ANCHOR = register("steel_rope_anchor", () -> new MetalRopeAnchorBlock(ExtendedProperties.of().mapColor(MapColor.METAL).noOcclusion().randomTicks().strength(4f, 10f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL)));

    public static final Id<Block> CRANKSHAFT = register("crankshaft", () -> new CrankshaftBlock(ExtendedProperties.of().sound(BlockSoundSets.METAL).strength(3f).noOcclusion().pushReaction(PushReaction.POPPED).blockEntity(TFCBlockEntities.CRANKSHAFT)));
    public static final Id<Block> TRIP_HAMMER = register("trip_hammer", () -> new TripHammerBlock(ExtendedProperties.of().sound(BlockSoundSets.METAL).strength(3f).noOcclusion().pushReaction(PushReaction.POPPED).blockEntity(TFCBlockEntities.TRIP_HAMMER).serverTicks(TripHammerBlockEntity::serverTick)));
    public static final Id<Block> STEEL_PIPE = register("steel_pipe", () -> new FluidPipeBlock(ExtendedProperties.of().strength(5f).sound(BlockSoundSets.METAL)));
    public static final Id<Block> STEEL_PUMP = register("steel_pump", () -> new FluidPumpBlock(ExtendedProperties.of().strength(5f).sound(BlockSoundSets.METAL).blockEntity(TFCBlockEntities.PUMP).serverTicks(PumpBlockEntity::serverTick).forceSolidOn()));
    public static final Id<Block> POWER_LOOM = register("power_loom", () -> new PowerLoomBlock(ExtendedProperties.of().strength(5f).noOcclusion().sound(BlockSoundSets.METAL).blockEntity(TFCBlockEntities.POWER_LOOM).ticks(PowerLoomBlockEntity::powerLoomTick)));

    public static final Id<Block> CHANNEL = register("channel", () -> new ChannelBlock(ExtendedProperties.of(MapColor.METAL).strength(3).sound(BlockSoundSets.METAL).blockEntity(TFCBlockEntities.CHANNEL).lightLevel(s -> s.getValue(ChannelBlock.WITH_METAL) ? 10 : 0)));
    public static final Id<Block> MOLD_TABLE = register("mold_table", () -> new MoldTableBlock(ExtendedProperties.of(MapColor.METAL).strength(3).sound(BlockSoundSets.METAL).blockEntity(TFCBlockEntities.MOLD_TABLE).serverTicks(MoldTableBlockEntity::serverTick)));

    public static final Id<Block> VANE = register("vane", () -> new VaneBlock(ExtendedProperties.of(MapColor.METAL).strength(3).sound(BlockSoundSets.METAL).blockEntity(TFCBlockEntities.VANE).requiresCorrectToolForDrops().<VaneBlockEntity>ticks(VaneBlockEntity::serverTick, VaneBlockEntity::clientTick)));
    public static final Id<Block> ANEMOMETER = register("anemometer", () -> new AnemometerBlock(ExtendedProperties.of(MapColor.METAL).strength(3).sound(BlockSoundSets.METAL).blockEntity(TFCBlockEntities.ANEMOMETER).requiresCorrectToolForDrops().<AnemometerBlockEntity>ticks(AnemometerBlockEntity::serverTick, AnemometerBlockEntity::clientTick)));
    public static final Id<Block> CALENDAR_CLOCK = register("calendar_clock", () -> new CalendarClockBlock(ExtendedProperties.of(MapColor.METAL).strength(3).sound(BlockSoundSets.METAL).blockEntity(TFCBlockEntities.CALENDAR_CLOCK).requiresCorrectToolForDrops().<CalendarClockBlockEntity>ticks(CalendarClockBlockEntity::serverTick, CalendarClockBlockEntity::clientTick)));
    public static final Id<Block> THERMOMETER = register("thermometer", () -> new ThermometerBlock(ExtendedProperties.of(MapColor.METAL).strength(3).sound(BlockSoundSets.METAL).blockEntity(TFCBlockEntities.THERMOMETER).requiresCorrectToolForDrops().<ThermometerBlockEntity>serverTicks(ThermometerBlockEntity::serverTick)));

    public static final Map<DyeColor, Id<Block>> BUOYS = Helpers.mapOf(DyeColor.class, color ->
        register("buoy/" + color.getName(), () -> new BuoyBlock(ExtendedProperties.of(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).strength(1f).sound(BlockSoundSets.WOOD).noOcclusion().blockEntity(TFCBlockEntities.BUOY).clientTicks(BuoyBlockEntity::clientTick)), b -> new PlaceOnFluidBlockItem(b, withCurrentBlockItemId(new Item.Properties())))
    );
    public static final Id<Block> LOBSTER_TRAP = register("lobster_trap", () -> new LobsterTrapBlock(ExtendedProperties.of(MapColor.METAL).strength(3f).sound(BlockSoundSets.METAL).noOcclusion().blockEntity(TFCBlockEntities.LOBSTER_TRAP)));

    public static final Map<DyeColor, Id<Block>> DYED_CANDLE_CAKES = Helpers.mapOf(DyeColor.class, color ->
        registerNoItem("candle_cake/" + color.getName(), () -> new TFCCandleCakeBlock(ExtendedProperties.of(MapColor.SAND).randomTicks().noOcclusion().strength(0.5F).sound(BlockSoundSets.WOOL).lightLevel(litBlockEmission(3)).blockEntity(TFCBlockEntities.TICK_COUNTER).cloneItem(Blocks.CAKE)))
    );
    public static final Map<DyeColor, Id<Block>> DYED_CANDLE = Helpers.mapOf(DyeColor.class, color ->
        register("candle/" + color.getName(), () -> new TFCCandleBlock(ExtendedProperties.of(Blocks.CANDLE).mapColor(MapColor.SAND).randomTicks().noOcclusion().strength(0.1F).sound(BlockSoundSets.CANDLE).lightLevel(TFCCandleBlock.LIGHTING_SCALE).blockEntity(TFCBlockEntities.TICK_COUNTER)), b -> new CandleBlockItem(withCurrentBlockItemId(new Item.Properties()), b, TFCBlocks.DYED_CANDLE_CAKES.get(color)))
    );

    public static final Id<Block> LARGE_VESSEL = register("ceramic/large_vessel", () -> new LargeVesselBlock(ExtendedProperties.of(MapColor.CLAY).strength(2.5F).noOcclusion().blockEntity(TFCBlockEntities.LARGE_VESSEL)), block -> new TooltipBlockItem(block, withCurrentBlockItemId(new Item.Properties())));
    public static final Map<DyeColor, Id<Block>> GLAZED_LARGE_VESSELS = Helpers.mapOf(DyeColor.class, color ->
        register("ceramic/large_vessel/" + color.getName(), () -> new LargeVesselBlock(ExtendedProperties.of(MapColor.CLAY).strength(2.5F).noOcclusion().blockEntity(TFCBlockEntities.LARGE_VESSEL)), block -> new TooltipBlockItem(block, withCurrentBlockItemId(new Item.Properties())))
    );

    public static final Id<Block> CREATIVE_MOTOR = register("creative_motor", () -> new CreativeRotationBlock(ExtendedProperties.of(Blocks.IRON_BLOCK).noLootTable().blockEntity(TFCBlockEntities.CREATIVE_MOTOR).ticks(CreativeRotationBlockEntity::serverTick, CreativeRotationBlockEntity::clientTick)));

    // Fluids

    public static final Map<Metal, Id<LiquidBlock>> METAL_FLUIDS = Helpers.mapOf(Metal.class, metal ->
        registerNoItem("fluid/metal/" + metal.name(), () -> new MoltenFluidBlock(TFCFluids.METALS.get(metal).source(), withCurrentBlockId(Properties.ofFullCopy(Blocks.LAVA)).noLootTable()))
    );

    public static final Map<SimpleFluid, Id<LiquidBlock>> SIMPLE_FLUIDS = Helpers.mapOf(SimpleFluid.class, fluid ->
        registerNoItem("fluid/" + fluid.getId(), () -> new LiquidBlock(TFCFluids.SIMPLE_FLUIDS.get(fluid).getSource(), withCurrentBlockId(Properties.ofFullCopy(Blocks.WATER)).noLootTable()))
    );

    public static final Map<DyeColor, Id<LiquidBlock>> COLORED_FLUIDS = Helpers.mapOf(DyeColor.class, fluid ->
        registerNoItem("fluid/" + fluid.getName() + "_dye", () -> new LiquidBlock(TFCFluids.COLORED_FLUIDS.get(fluid).getSource(), withCurrentBlockId(Properties.ofFullCopy(Blocks.WATER)).noLootTable()))
    );

    public static final Id<LiquidBlock> SALT_WATER = registerNoItem("fluid/salt_water", () -> new LiquidBlock(TFCFluids.SALT_WATER.getFlowing(), withCurrentBlockId(Properties.ofFullCopy(Blocks.WATER)).noLootTable()));
    public static final Id<LiquidBlock> SPRING_WATER = registerNoItem("fluid/spring_water", () -> new HotWaterBlock(TFCFluids.SPRING_WATER.source(), withCurrentBlockId(Properties.ofFullCopy(Blocks.WATER)).noLootTable()));

    public static final Id<RiverWaterBlock> RIVER_WATER = registerNoItem("fluid/river_water", () -> new RiverWaterBlock(withCurrentBlockId(Properties.ofFullCopy(Blocks.WATER)).noLootTable()));


    public static void editBlockRequiredTools()
    {
        editBlockRequiredTool(Blocks.GLASS);
        editBlockRequiredTool(Blocks.GLASS_PANE);
        editBlockRequiredTool(Blocks.TINTED_GLASS);
        Blocks.STAINED_GLASS.forEach(TFCBlocks::editBlockRequiredTool);
        Blocks.STAINED_GLASS_PANE.forEach(TFCBlocks::editBlockRequiredTool);
    }

    private static void editBlockRequiredTool(Block block)
    {
        // Need to do both the block settings and the block state since the value is copied there for every state
        ((BlockBehaviourAccessor) block).getProperties().requiresCorrectToolForDrops();
        for (BlockState state : block.getStateDefinition().getPossibleStates())
        {
            ((BlockStateBaseAccessor) state).setRequiresCorrectToolForDrops(true);
        }
    }
    public static boolean always(BlockState state, BlockGetter level, BlockPos pos)
    {
        return true;
    }

    public static boolean never(BlockState state, BlockGetter level, BlockPos pos)
    {
        return false;
    }

    public static boolean always(BlockState state, BlockGetter level, BlockPos pos, AABB bounds)
    {
        return true;
    }

    public static boolean neverViewBlocking(BlockState state, BlockGetter level, BlockPos pos, AABB bounds)
    {
        return false;
    }

    public static boolean never(BlockState state, BlockGetter level, BlockPos pos, AABB bounds)
    {
        return false;
    }

    public static boolean neverEntity(BlockState state, BlockGetter world, BlockPos pos, EntityType<?> type)
    {
        return false;
    }

    public static boolean onlyColdMobs(BlockState state, BlockGetter world, BlockPos pos, EntityType<?> type)
    {
        return Helpers.isEntity(type, TFCTags.Entities.SPAWNS_ON_COLD_BLOCKS);
    }

    public static ToIntFunction<BlockState> alwaysLit()
    {
        return s -> 15;
    }

    public static ToIntFunction<BlockState> lavaLoggedBlockEmission()
    {
        return state -> state.getValue(((IFluidLoggable) state.getBlock()).getFluidProperty()).is(Fluids.LAVA) ? 15 : 0;
    }

    public static ToIntFunction<BlockState> litBlockEmission(int lightValue)
    {
        return state -> state.getValue(BlockStateProperties.LIT) ? lightValue : 0;
    }


    private static <T extends Block> Id<T> registerNoItem(String name, Supplier<T> blockSupplier)
    {
        return register(name, blockSupplier, (Function<T, ? extends BlockItem>) null);
    }

    private static <T extends Block> Id<T> register(String name, Supplier<T> blockSupplier)
    {
        return register(name, blockSupplier, block -> new BlockItem(block, withCurrentBlockItemId(new Item.Properties())));
    }

    private static <T extends Block> Id<T> register(String name, Supplier<T> blockSupplier, Item.Properties blockItemProperties)
    {
        return register(name, blockSupplier, block -> new BlockItem(block, withCurrentBlockItemId(blockItemProperties)));
    }

    private static <T extends Block> Id<T> register(String name, Supplier<T> blockSupplier, @Nullable Function<T, ? extends BlockItem> blockItemFactory)
    {
        final Supplier<T> identifiedSupplier = () -> {
            final ResourceKey<Block> previousId = CURRENT_BLOCK_ID.get();
            CURRENT_BLOCK_ID.set(ResourceKey.create(Registries.BLOCK, Helpers.identifier(name.toLowerCase(Locale.ROOT))));
            try
            {
                return blockSupplier.get();
            }
            finally
            {
                if (previousId == null) CURRENT_BLOCK_ID.remove();
                else CURRENT_BLOCK_ID.set(previousId);
            }
        };
        final Function<T, ? extends BlockItem> identifiedBlockItemFactory = blockItemFactory == null ? null : block ->
            TFCItems.withItemId(
                ResourceKey.create(Registries.ITEM, Helpers.identifier(name.toLowerCase(Locale.ROOT))),
                () -> blockItemFactory.apply(block)
            );
        return new Id<>(RegistrationHelpers.registerBlock(TFCBlocks.BLOCKS, TFCItems.ITEMS, name, identifiedSupplier, identifiedBlockItemFactory));
    }

    private static <T1 extends SlabBlock, T2 extends StairBlock, T3 extends WallBlock> DecorationBlockHolder registerDecorations(String baseName, Supplier<T1> slab, Supplier<T2> stair, Supplier<T3> wall, Item.Properties properties)
    {
        return new DecorationBlockHolder(
            register(baseName + "_slab", slab, b -> new BlockItem(b, withCurrentBlockItemId(properties))),
            register(baseName + "_stairs", stair, b -> new BlockItem(b, withCurrentBlockItemId(properties))),
            register(baseName + "_wall", wall, b -> new BlockItem(b, withCurrentBlockItemId(properties)))
        );
    }

    public record Id<T extends Block>(DeferredHolder<Block, T> holder) implements RegistryHolder<Block, T>, ItemLike
    {
        @Override
        public Item asItem()
        {
            return get().asItem();
        }
    }
}
