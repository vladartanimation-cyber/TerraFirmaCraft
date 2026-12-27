/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.FeaturePlacer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.TFCAttachments;
import net.dries007.tfc.mixin.accessor.ChunkAccessAccessor;
import net.dries007.tfc.mixin.accessor.ChunkGeneratorAccessor;
import net.dries007.tfc.mixin.accessor.ChunkMapAccessor;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.world.biome.BiomeExtension;
import net.dries007.tfc.world.biome.BiomeNoise;
import net.dries007.tfc.world.biome.BiomeSourceExtension;
import net.dries007.tfc.world.biome.TFCBiomes;
import net.dries007.tfc.world.chunkdata.ChunkData;
import net.dries007.tfc.world.chunkdata.ChunkDataGenerator;
import net.dries007.tfc.world.chunkdata.RockData;
import net.dries007.tfc.world.layer.TFCLayers;
import net.dries007.tfc.world.layer.framework.AreaFactory;
import net.dries007.tfc.world.layer.framework.ConcurrentArea;
import net.dries007.tfc.world.noise.ChunkNoiseSamplingSettings;
import net.dries007.tfc.world.noise.Noise2D;
import net.dries007.tfc.world.noise.NoiseSampler;
import net.dries007.tfc.world.region.RegionGenerator;
import net.dries007.tfc.world.river.RiverBlendType;
import net.dries007.tfc.world.river.RiverNoiseSampler;
import net.dries007.tfc.world.settings.Settings;
import net.dries007.tfc.world.shore.ShoreBlendType;
import net.dries007.tfc.world.shore.ShoreNoiseSampler;
import net.dries007.tfc.world.surface.SurfaceManager;
import net.dries007.tfc.world.volcano.CenteredFeatureBlendType;
import net.dries007.tfc.world.volcano.CenteredFeatureNoise;
import net.dries007.tfc.world.volcano.CenteredFeatureNoiseSampler;

@SuppressWarnings("NotNullFieldNotInitialized") // Since we do a separate `init` step
public class TFCChunkGenerator extends ChunkGenerator implements ChunkGeneratorExtension
{
    public static final MapCodec<TFCChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        BiomeSource.CODEC.comapFlatMap(TFCChunkGenerator::guardBiomeSource, BiomeSourceExtension::self).fieldOf("biome_source").forGetter(c -> c.customBiomeSource),
        NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(c -> c.noiseSettings),
        Settings.CODEC.fieldOf("tfc_settings").forGetter(c -> c.settings)
    ).apply(instance, TFCChunkGenerator::new));

    public static final int DECORATION_STEPS = GenerationStep.Decoration.values().length;
    public static final int SEA_LEVEL_Y = 63; // Matches vanilla

    private static DataResult<BiomeSourceExtension> guardBiomeSource(BiomeSource source)
    {
        return source instanceof BiomeSourceExtension s ? DataResult.success(s) : DataResult.error(() -> "Must be a " + BiomeSourceExtension.class.getSimpleName());
    }

    // Properties set from codec
    private final BiomeSourceExtension customBiomeSource; // narrowed type from superclass
    private final Holder<NoiseGeneratorSettings> noiseSettings; // Supplier is resolved in constructor
    private Settings settings;

    private final FastConcurrentCache<TFCAquifer> aquiferCache;

    private Seed seed;
    private ChunkDataGenerator chunkDataGenerator;
    private SurfaceManager surfaceManager;
    private NoiseSampler noiseSampler;
    private Noise2D tideHeightNoise;

    public TFCChunkGenerator(BiomeSourceExtension biomeSource, Holder<NoiseGeneratorSettings> noiseSettings, Settings settings)
    {
        super(biomeSource.self());

        this.noiseSettings = noiseSettings;
        this.customBiomeSource = biomeSource;
        this.settings = settings;

        this.aquiferCache = new FastConcurrentCache<>(256);
    }

    @Override
    public Settings settings()
    {
        return settings;
    }

    @Override
    public void applySettings(UnaryOperator<Settings> settings)
    {
        this.settings = settings.apply(this.settings);
    }

    @Override
    public ChunkDataGenerator chunkDataGenerator()
    {
        return chunkDataGenerator;
    }

    @Override
    public Aquifer getOrCreateAquifer(ChunkAccess chunk)
    {
        final ChunkNoiseSamplingSettings settings = createNoiseSamplingSettingsForChunk(chunk);
        final ChunkBaseBlockSource baseBlockSource = createBaseBlockSourceForChunk(chunk);
        return getOrCreateAquifer(chunk, settings, baseBlockSource);
    }

    /**
     * Vanilla initializes this as the {@link RandomState} as part of {@link ChunkMap}. For various reasons that is terribly
     * difficult for mods to edit, but we need data that is only accessible at the initialization of {@link RandomState} (like world seed). So, I think
     * the best solution is to intercept that constructor, but initialize data just as part of the chunk generator.
     * <p>
     * This works for TFC as we have an entirely custom chunk generator, and have no need to share {@link RandomState}-like data with any other generator.
     * <p>
     * Another issue may arise if a mod tries to attach the same chunk generator to another world. Create does this to create simulated / wrapped worlds.
     * This causes us a problem, because it in effect, resets the random state, and importantly will reset, and clear the cache of partial chunk data, in
     * {@code this.chunkDataGenerator}. In order to prevent this from being an issue, we will duplicate the chunk generator on the {@link ChunkMap} first,
     * then re-call initialization on that duplicated version.
     * <p>
     * See: <a href="https://github.com/TerraFirmaCraft/TerraFirmaCraft/issues/2591">TerraFirmaCraft#2591</a>
     */
    @Override
    @SuppressWarnings("ConstantConditions") // this.chunkDataGenerator is null
    public void initRandomState(ChunkMap chunkMap, ServerLevel level)
    {
        if (chunkDataGenerator != null)
        {
            // Already initialized, so (1) duplicate the chunk generator, only for this chunk map, then (2) re-initialize random state
            final TFCChunkGenerator copy = copy();

            ((ChunkMapBridge) chunkMap).tfc$updateGenerator(copy);
            copy.initRandomState(chunkMap, level);
            return;
        }

        final Seed seed = Seed.of(level.getSeed());

        final RegionGenerator regionGenerator = new RegionGenerator(settings, seed);
        final AreaFactory factory = TFCLayers.createRegionBiomeLayer(regionGenerator, seed);
        final ConcurrentArea<BiomeExtension> biomeLayer = new ConcurrentArea<>(factory, TFCLayers::getFromLayerId);

        this.seed = seed;
        this.noiseSampler = new NoiseSampler(seed.next(), level.registryAccess().lookupOrThrow(Registries.NOISE), level.registryAccess().lookupOrThrow(Registries.DENSITY_FUNCTION));
        this.chunkDataGenerator = regionGenerator.chunkDataGenerator();
        this.surfaceManager = new SurfaceManager(seed);
        this.tideHeightNoise = BiomeNoise.shoreTideLevelNoise(seed);

        this.customBiomeSource.initRandomState(regionGenerator, biomeLayer);

        // Update the cached chunk generator extension on the RandomState
        // This is done here when we initialize this chunk generator, and have ensured we are unique to this state and chunk map
        // We do this to be able to access the chunk generator through the random state later, i.e. in structure generation
        ((RandomStateExtension) (Object) ((ChunkMapAccessor) chunkMap).accessor$getRandomState()).tfc$setChunkGeneratorExtension(this);
    }

    public ChunkHeightFiller createHeightFillerForChunk(ChunkPos pos)
    {
        final Object2DoubleMap<BiomeExtension>[] biomeWeights = ChunkBiomeSampler.sampleBiomes(pos, this::sampleBiomeNoRiver, BiomeExtension::biomeBlendType);
        return new ChunkHeightFiller(biomeWeights, customBiomeSource, createBiomeSamplersForChunk(null), createRiverSamplersForChunk(), createShoreSamplersForChunk(), createVolcanoSamplersForChunk(), getSeaLevel(), tideHeightNoise);
    }

    @Override
    protected MapCodec<TFCChunkGenerator> codec()
    {
        return CODEC;
    }


    @Override
    public void addDebugScreenInfo(BiConsumer<String, String> addFact, RandomState randomState, BlockPos feetPos, SamplerContext samplerContext)
    {
        // TFC has no additional chunk-generator debug facts to display.
    }

    @Override
    public CompletableFuture<ChunkAccess> createBiomes(NoiseBiomeResolver noiseBiomeResolver, RandomState randomState, ChunkAccess chunk)
    {
        return CompletableFuture.supplyAsync(() -> {
            chunkDataGenerator.generate(chunk);
            chunk.fillBiomes((quartX, quartY, quartZ) -> customBiomeSource.getBiome(quartX, quartZ));
            return chunk;
        }, Util.backgroundExecutor()).thenApply(generatedChunk -> {
            makeBedrock(generatedChunk);
            return generatedChunk;
        });
    }

    private void applyCarvers(@Nullable WorldGenRegion carverBiomeRegion, RandomState randomState, ChunkAccess chunk, CarvingMask carvingMask)
    {
        if (carverBiomeRegion == null)
        {
            return;
        }
        final PositionalRandomFactory fork = new XoroshiroRandomSource(randomState.seed()).forkPositional();
        final ChunkPos chunkPos = chunk.getPos();
        for (int offsetX = -8; offsetX <= 8; ++offsetX)
        {
            for (int offsetZ = -8; offsetZ <= 8; ++offsetZ)
            {
                final ChunkPos sourceChunkPos = new ChunkPos(chunkPos.x() + offsetX, chunkPos.z() + offsetZ);
                final ChunkAccess sourceChunk = carverBiomeRegion.getChunk(sourceChunkPos.x(), sourceChunkPos.z());
                final Iterable<Holder<WorldCarver>> carvers = sourceChunk
                    .carverBiome(() -> customBiomeSource.getBiome(
                        QuartPos.fromBlock(sourceChunkPos.getMinBlockX()),
                        QuartPos.fromBlock(sourceChunkPos.getMinBlockZ())
                    ).value().getGenerationSettings())
                    .getCarvers();
                int index = 1;
                for (Holder<WorldCarver> holder : carvers)
                {
                    final RandomSource carverRandom = fork.at(sourceChunkPos.x(), index++, sourceChunkPos.z());
                    final WorldCarver carver = holder.value();
                    if (carver.isStartChunk(carverRandom))
                    {
                        carver.carve(randomState.verticalAnchors(), carverRandom, chunkPos, sourceChunkPos, carvingMask);
                    }
                }
            }
        }
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureFeatureManager)
    {
        final ChunkPos chunkPos = chunk.getPos();
        final SectionPos sectionPos = SectionPos.of(chunkPos, level.getMinSectionY());
        final BlockPos originPos = sectionPos.origin();

        final Registry<Structure> structureFeatures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        final Map<Integer, List<Structure>> structureFeaturesByStep = structureFeatures.stream()
            .collect(Collectors.groupingBy(feature -> feature.step().ordinal()));

        final List<FeatureSorter.StepFeatureData> orderedFeatures = ((ChunkGeneratorAccessor) this).accessor$getFeaturesPerStep().get();
        final WorldgenRandom random = new WorldgenRandom(new XoroshiroRandomSource(RandomSupport.generateUniqueSeed()));
        final long baseSeed = Helpers.hash(128739412341L, originPos);
        final FeaturePlacer featurePlacer = new FeaturePlacer(level, this);

        final Set<Holder<Biome>> allAdjacentBiomes = new ObjectArraySet<>();
        ChunkPos.rangeClosed(sectionPos.chunk(), 1).forEach((chunkPos1_) -> {
            final ChunkAccess adjChunk = level.getChunk(chunkPos1_.x(), chunkPos1_.z());
            for (LevelChunkSection adjSection : adjChunk.getSections())
            {
                adjSection.getBiomes().getAll(allAdjacentBiomes::add);
            }
        });
        allAdjacentBiomes.retainAll(this.biomeSource.possibleBiomes());

        for (int decorationIndex = 0; decorationIndex < Math.max(DECORATION_STEPS, orderedFeatures.size()); ++decorationIndex)
        {
            if (structureFeatureManager.shouldGenerateStructures())
            {
                int featureIndex = 0;
                for (Structure feature : structureFeaturesByStep.getOrDefault(decorationIndex, Collections.emptyList()))
                {
                    Helpers.seedLargeFeatures(random, baseSeed, featureIndex, decorationIndex);

                    structureFeatureManager
                        .startsForStructure(sectionPos.x(), sectionPos.z(), feature)
                        .forEach(start -> start.placeInChunk(level, structureFeatureManager, this, random, getBoundingBoxForStructure(chunk), chunkPos));
                    featureIndex++;
                }
            }

            if (decorationIndex < orderedFeatures.size())
            {
                final IntSet featureIndices = new IntArraySet();
                for (Holder<Biome> biomeHolder : allAdjacentBiomes)
                {
                    final Biome biome = biomeHolder.value();
                    List<HolderSet<PlacedFeature>> featuresPerBiome = TFCBiomes.getExtensionOrThrow(level, biome).getFlattenedFeatures(biome);
                    if (decorationIndex < featuresPerBiome.size())
                    {
                        final HolderSet<PlacedFeature> featuresPerBiomeAtStep = featuresPerBiome.get(decorationIndex);
                        final FeatureSorter.StepFeatureData stepIndex = orderedFeatures.get(decorationIndex);
                        for (Holder<PlacedFeature> holder : featuresPerBiomeAtStep)
                        {
                            featureIndices.add(stepIndex.indexMapping().applyAsInt(holder.value()));
                        }
                    }
                }

                final int[] sortedIndices = featureIndices.toIntArray();
                final FeatureSorter.StepFeatureData step = orderedFeatures.get(decorationIndex);

                Arrays.sort(sortedIndices);
                for (int featureIndex : sortedIndices)
                {
                    Helpers.seedLargeFeatures(random, baseSeed, featureIndex, decorationIndex);
                    featurePlacer.placeWithBiomeCheck(step.features().get(featureIndex), random, originPos);
                }
            }
        }

        level.setCurrentlyGenerating(null);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void spawnOriginalMobs(WorldGenRegion level)
    {
        if (!this.noiseSettings.value().disableMobGeneration())
        {
            final ChunkPos pos = level.getCenter();
            final Holder<Biome> biome = level.getBiome(pos.getWorldPosition().atY(level.getMaxY() - 1));
            final WorldgenRandom random = new WorldgenRandom(new XoroshiroRandomSource(RandomSupport.generateUniqueSeed()));
            random.setDecorationSeed(level.getSeed(), pos.getMinBlockX(), pos.getMinBlockZ());

            NaturalSpawner.spawnMobsForChunkGeneration(level, pos.getWorldPosition().atY(level.getMaxY() - 1), pos, random);
        }
    }

    @Override
    public BiomeSource getBiomeSource()
    {
        return customBiomeSource.self();
    }

    @Override
    public int getGenDepth()
    {
        return this.noiseSettings.value().noiseSettings().height();
    }

    @Override
    public CompletableFuture<ChunkAccess> createStructures(HolderGetter.Provider dynamicRegistry, ChunkGeneratorStructureState structureState, StructureManager structureFeatureManager, ChunkAccess chunk, StructureTemplateManager templateManager, ResourceKey<Level> level)
    {
        chunkDataGenerator.generate(chunk); // populate chunk data before references to enable placements
        return super.createStructures(dynamicRegistry, structureState, structureFeatureManager, chunk, templateManager, level);
    }

    @Override
    public void createReferences(WorldGenLevel level, StructureManager structureFeatureManager, ChunkAccess chunk)
    {
        super.createReferences(level, structureFeatureManager, chunk);
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState randomState, StructureManager structureManager, @Nullable WorldGenRegion carverBiomeRegion, Set<Holder<Biome>> possibleBiomes)
    {
        final LevelHeightAccessor heightAccessor = chunk.getHeightAccessorForGeneration();
        final CarvingMask carvingMask = new CarvingMask(heightAccessor.getMinY(), heightAccessor.getMaxY());
        applyCarvers(carverBiomeRegion, randomState, chunk, carvingMask);
        chunk.setData(TFCAttachments.CARVING_MASK.get(), carvingMask);

        // Initialization
        final ChunkNoiseSamplingSettings settings = createNoiseSamplingSettingsForChunk(chunk);
        final LevelAccessor actualLevel = (LevelAccessor) ((ChunkAccessAccessor) chunk).accessor$getLevelHeightAccessor();
        final ChunkPos chunkPos = chunk.getPos();
        final RandomSource random = new XoroshiroRandomSource(chunkPos.x() * 1842639486192314L, chunkPos.z() * 579238196380231L);
        final ChunkData chunkData = chunkDataGenerator.generate(chunk);

        // Lock sections
        final Set<LevelChunkSection> sections = new HashSet<>();
        for (LevelChunkSection section : chunk.getSections())
        {
            section.acquire();
            sections.add(section);
        }

        final Object2DoubleMap<BiomeExtension>[] biomeWeights = ChunkBiomeSampler.sampleBiomes(chunkPos, this::sampleBiomeNoRiver, BiomeExtension::biomeBlendType);
        final ChunkBaseBlockSource baseBlockSource = createBaseBlockSourceForChunk(chunk);
        final ChunkNoiseFiller filler = new ChunkNoiseFiller((ProtoChunk) chunk, biomeWeights, customBiomeSource, createBiomeSamplersForChunk(chunk), createRiverSamplersForChunk(), createShoreSamplersForChunk(), createVolcanoSamplersForChunk(), noiseSampler, randomState, baseBlockSource, settings, getSeaLevel(), tideHeightNoise, Beardifier.forStructuresInChunk(structureManager, chunkPos), carvingMask);

        final BiomeExtension cinderConeBiome = CenteredFeatureNoise.cinder(seed).getCenterBiome(chunkPos.getBlockX(8), chunkPos.getBlockZ(8), customBiomeSource);
        final BiomeExtension tuffRingBiome = CenteredFeatureNoise.tuffRing(seed).getCenterBiome(chunkPos.getBlockX(8), chunkPos.getBlockZ(8), customBiomeSource);
        final BiomeExtension tuyaBiome = CenteredFeatureNoise.tuya(seed).getCenterBiome(chunkPos.getBlockX(8), chunkPos.getBlockZ(8), customBiomeSource);
        final BiomeExtension atollBiome = CenteredFeatureNoise.atolls(seed).getCenterBiome(chunkPos.getBlockX(8), chunkPos.getBlockZ(8), customBiomeSource);
        final BiomeExtension stratovolcanoBiome = CenteredFeatureNoise.stratovolcano(seed).getCenterBiome(chunkPos.getBlockX(8), chunkPos.getBlockZ(8), customBiomeSource);

        return CompletableFuture.supplyAsync(() -> {
            filler.sampleAquiferSurfaceHeight(this::sampleBiomeNoRiver);
            chunkData.generateFull(filler.surfaceHeight(), filler.aquifer().surfaceHeights());
            chunkData.getRockData().useCache(chunkPos);
            filler.fillFromNoise();
            chunkData.modifyBaseGroundwater(filler.surfaceHeight());

            aquiferCache.set(chunkPos.x(), chunkPos.z(), filler.aquifer());

            sections.forEach(LevelChunkSection::release);

            surfaceManager.buildSurface(actualLevel, chunk, rockLayerSettings(), chunkData, filler.localBiomes(), filler.localBiomesNoRivers(), filler.localBiomeWeights(), filler.createSlopeMap(), filler.preVolcanicHeight(), random, getSeaLevel(), settings.minY(), cinderConeBiome, tuffRingBiome, tuyaBiome, atollBiome, stratovolcanoBiome);

            return chunk;
        }, Util.backgroundExecutor()).thenApply(generatedChunk -> {
            makeBedrock(generatedChunk);
            return generatedChunk;
        });
    }

    @Override
    public int getSeaLevel()
    {
        return SEA_LEVEL_Y;
    }

    @Override
    public int getMinY()
    {
        return noiseSettings.value().noiseSettings().minY();
    }

    @Override
    public int getFirstFreeHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState state)
    {
        final ChunkPos pos = new ChunkPos(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z));
        return (int) createHeightFillerForChunk(pos).sampleHeight(x, z) + 1;
    }

    @Override
    public int getFirstOccupiedHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState state)
    {
        final ChunkPos pos = new ChunkPos(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z));
        return (int) createHeightFillerForChunk(pos).sampleHeight(x, z);
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState state)
    {
        return new NoiseColumn(level.getMinY(), level.getHeight());
    }

    /**
     * Builds either a single flat layer of bedrock, or natural vanilla bedrock
     * Writes directly to the bottom chunk section for better efficiency
     */
    private void makeBedrock(ChunkAccess chunk)
    {
        final ChunkPos chunkPos = chunk.getPos();
        final RandomSource random = new XoroshiroRandomSource(chunkPos.x() * 2369412341L, chunkPos.z() * 8192836412341L);
        final LevelChunkSection bottomSection = chunk.getSection(0);
        final BlockState bedrock = Blocks.BEDROCK.defaultBlockState();

        for (int x = 0; x < 16; x++)
        {
            for (int z = 0; z < 16; z++)
            {
                if (settings.flatBedrock())
                {
                    bottomSection.setBlockState(x, 0, z, bedrock, false);
                }
                else
                {
                    for (int y = 0; y < 6; y++)
                    {
                        if (random.nextInt(6) < 6 - y)
                        {
                            bottomSection.setBlockState(x, y, z, bedrock, false);
                        }
                    }
                }
            }
        }
    }

    private BoundingBox getBoundingBoxForStructure(ChunkAccess chunk)
    {
        final ChunkPos pos = chunk.getPos();
        final int blockX = pos.getMinBlockX(), blockZ = pos.getMinBlockZ();
        final LevelHeightAccessor level = chunk.getHeightAccessorForGeneration();
        return new BoundingBox(blockX, level.getMinY() + 1, blockZ, blockX + 15, level.getMaxY() - 1, blockZ + 15);
    }

    private BiomeExtension sampleBiomeNoRiver(int blockX, int blockZ)
    {
        return customBiomeSource.getBiomeExtensionNoRiver(QuartPos.fromBlock(blockX), QuartPos.fromBlock(blockZ));
    }

    private ChunkBaseBlockSource createBaseBlockSourceForChunk(ChunkAccess chunk)
    {
        final RockData rockData = ChunkData.get(chunk).getRockData();
        return new ChunkBaseBlockSource(rockData, this::sampleBiomeNoRiver);
    }

    private ChunkNoiseSamplingSettings createNoiseSamplingSettingsForChunk(ChunkAccess chunk)
    {
        return createNoiseSamplingSettingsForChunk(chunk.getPos(), chunk.getHeightAccessorForGeneration());
    }

    private ChunkNoiseSamplingSettings createNoiseSamplingSettingsForChunk(ChunkPos pos, LevelHeightAccessor level)
    {
        final NoiseSettings noiseSettings = this.noiseSettings.value().noiseSettings();

        // Minecraft 26.4 no longer stores interpolation cell sizes in NoiseSettings. Keep the legacy
        // 4x8 sampling grid used by TFC's chunk surface sampler.
        final int cellWidth = 4;
        final int cellHeight = 8;

        final int minY = Math.max(noiseSettings.minY(), level.getMinY());
        final int maxY = Math.min(noiseSettings.minY() + noiseSettings.height(), level.getMaxY());

        final int cellCountY = Math.floorDiv(maxY - minY, cellHeight);

        final int firstCellX = Math.floorDiv(pos.getMinBlockX(), cellWidth);
        final int firstCellY = Math.floorDiv(minY, cellHeight);
        final int firstCellZ = Math.floorDiv(pos.getMinBlockZ(), cellWidth);

        return new ChunkNoiseSamplingSettings(minY, 16 / cellWidth, cellCountY, cellWidth, cellHeight, firstCellX, firstCellY, firstCellZ);
    }

    private TFCAquifer getOrCreateAquifer(ChunkAccess chunk, ChunkNoiseSamplingSettings settings, ChunkBaseBlockSource baseBlockSource)
    {
        final ChunkPos chunkPos = chunk.getPos();

        TFCAquifer aquifer = aquiferCache.getIfPresent(chunkPos.x(), chunkPos.z());
        if (aquifer == null)
        {
            final ChunkData chunkData = ChunkData.get(chunk);

            aquifer = new TFCAquifer(chunkPos, settings, baseBlockSource, getSeaLevel(), noiseSampler.positionalRandomFactory, noiseSampler.barrierNoise);
            aquifer.setSurfaceHeights(chunkData.getAquiferSurfaceHeight());

            aquiferCache.set(chunkPos.x(), chunkPos.z(), aquifer);
        }
        return aquifer;
    }

    private Map<BiomeExtension, BiomeNoiseSampler> createBiomeSamplersForChunk(@Nullable ChunkAccess chunk)
    {
        final Seed noiseSamplerSeed = seed.forkStable();
        final ImmutableMap.Builder<BiomeExtension, BiomeNoiseSampler> builder = ImmutableMap.builder();
        for (BiomeExtension extension : TFCBiomes.REGISTRY)
        {
            final BiomeNoiseSampler sampler = extension.createNoiseSampler(noiseSamplerSeed);
            if (sampler != null)
            {
                sampler.prepare(this, chunk);
                builder.put(extension, sampler);
            }
        }
        return builder.build();
    }

    private Map<RiverBlendType, RiverNoiseSampler> createRiverSamplersForChunk()
    {
        final Seed noiseSamplerSeed = seed.forkStable();
        final EnumMap<RiverBlendType, RiverNoiseSampler> builder = new EnumMap<>(RiverBlendType.class);
        for (RiverBlendType blendType : RiverBlendType.ALL)
        {
            builder.put(blendType, blendType.createNoiseSampler(noiseSamplerSeed));
        }
        return builder;
    }

    private Map<ShoreBlendType, ShoreNoiseSampler> createShoreSamplersForChunk()
    {
        final Seed noiseSamplerSeed = seed.forkStable();
        final EnumMap<ShoreBlendType, ShoreNoiseSampler> builder = new EnumMap<>(ShoreBlendType.class);
        for (ShoreBlendType blendType : ShoreBlendType.ALL)
        {
            builder.put(blendType, blendType.createNoiseSampler(noiseSamplerSeed));
        }
        return builder;
    }

    private Map<CenteredFeatureBlendType, CenteredFeatureNoiseSampler> createVolcanoSamplersForChunk()
    {
        final Seed noiseSamplerSeed = seed.forkStable();
        final EnumMap<CenteredFeatureBlendType, CenteredFeatureNoiseSampler> builder = new EnumMap<>(CenteredFeatureBlendType.class);
        for (CenteredFeatureBlendType blendType : CenteredFeatureBlendType.ALL)
        {
             builder.put(blendType, blendType.createNoiseSampler(noiseSamplerSeed));
        }
        return builder;
    }

    private TFCChunkGenerator copy()
    {
        return new TFCChunkGenerator(customBiomeSource.copy(), noiseSettings, settings);
    }
}