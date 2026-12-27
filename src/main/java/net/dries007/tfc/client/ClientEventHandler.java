/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.CamelModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.ChestRaftModel;
import net.minecraft.client.model.ChestedHorseModel;
import net.minecraft.client.model.CodModel;
import net.minecraft.client.model.GoatModel;
import net.minecraft.client.model.MinecartModel;
import net.minecraft.client.model.OcelotModel;
import net.minecraft.client.model.RaftModel;
import net.minecraft.client.model.SquidModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BellRenderer;
import net.minecraft.client.renderer.blockentity.LecternRenderer;
import net.minecraft.client.renderer.entity.ArmadilloRenderer;
import net.minecraft.client.renderer.entity.DolphinRenderer;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.minecraft.client.renderer.entity.FoxRenderer;
import net.minecraft.client.renderer.entity.FrogRenderer;
import net.minecraft.client.renderer.entity.LeashKnotRenderer;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.OcelotRenderer;
import net.minecraft.client.renderer.entity.PandaRenderer;
import net.minecraft.client.renderer.entity.RabbitRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.ModelIdentifier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.BlockTintSources;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;


import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.model.item.DynamicFluidContainerModel;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.TerraFirmaCraft;
import net.dries007.tfc.client.extensions.BlowpipeExtension;
import net.dries007.tfc.client.extensions.FluidRendererExtension;
import net.dries007.tfc.client.extensions.ItemRendererExtension;
import net.dries007.tfc.client.model.ContainedFluidModel;
import net.dries007.tfc.client.model.DoubleIngotPileBlockModel;
import net.dries007.tfc.client.model.IngotPileBlockModel;
import net.dries007.tfc.client.model.KrummholzBlockModel;
import net.dries007.tfc.client.model.LeavesBlockModel;
import net.dries007.tfc.client.model.MoldTableBlockModel;
import net.dries007.tfc.client.model.MoldsModelLoader;
import net.dries007.tfc.client.model.PlantBlockModel;
import net.dries007.tfc.client.model.ScrapingBlockModel;
import net.dries007.tfc.client.model.entity.AlpacaModel;
import net.dries007.tfc.client.model.entity.AnemometerModel;
import net.dries007.tfc.client.model.entity.ArcticCharModel;
import net.dries007.tfc.client.model.entity.BactrianCamelModel;
import net.dries007.tfc.client.model.entity.BisonModel;
import net.dries007.tfc.client.model.entity.BlackBearModel;
import net.dries007.tfc.client.model.entity.BluegillModel;
import net.dries007.tfc.client.model.entity.BoarModel;
import net.dries007.tfc.client.model.entity.BongoModel;
import net.dries007.tfc.client.model.entity.BurbotModel;
import net.dries007.tfc.client.model.entity.CalendarClockModel;
import net.dries007.tfc.client.model.entity.CaribouModel;
import net.dries007.tfc.client.model.entity.CougarModel;
import net.dries007.tfc.client.model.entity.CrocodileModel;
import net.dries007.tfc.client.model.entity.DeerModel;
import net.dries007.tfc.client.model.entity.DirewolfModel;
import net.dries007.tfc.client.model.entity.DogModel;
import net.dries007.tfc.client.model.entity.DuckModel;
import net.dries007.tfc.client.model.entity.GazelleModel;
import net.dries007.tfc.client.model.entity.GrizzlyBearModel;
import net.dries007.tfc.client.model.entity.GrouseModel;
import net.dries007.tfc.client.model.entity.HorseChestLayer;
import net.dries007.tfc.client.model.entity.HorseshoeCrabModel;
import net.dries007.tfc.client.model.entity.HyenaModel;
import net.dries007.tfc.client.model.entity.IsopodModel;
import net.dries007.tfc.client.model.entity.JavelinModel;
import net.dries007.tfc.client.model.entity.JellyfishModel;
import net.dries007.tfc.client.model.entity.JerboaModel;
import net.dries007.tfc.client.model.entity.LemmingModel;
import net.dries007.tfc.client.model.entity.LeopardSealModel;
import net.dries007.tfc.client.model.entity.LionModel;
import net.dries007.tfc.client.model.entity.LobsterModel;
import net.dries007.tfc.client.model.entity.ManateeModel;
import net.dries007.tfc.client.model.entity.MongooseModel;
import net.dries007.tfc.client.model.entity.MooseModel;
import net.dries007.tfc.client.model.entity.MuksunModel;
import net.dries007.tfc.client.model.entity.MuskOxModel;
import net.dries007.tfc.client.model.entity.NorthernPikeModel;
import net.dries007.tfc.client.model.entity.OrcaModel;
import net.dries007.tfc.client.model.entity.PacuModel;
import net.dries007.tfc.client.model.entity.PeacockBassModel;
import net.dries007.tfc.client.model.entity.PeafowlModel;
import net.dries007.tfc.client.model.entity.PenguinModel;
import net.dries007.tfc.client.model.entity.PheasantModel;
import net.dries007.tfc.client.model.entity.PolarBearModel;
import net.dries007.tfc.client.model.entity.PondTurtleModel;
import net.dries007.tfc.client.model.entity.QuailModel;
import net.dries007.tfc.client.model.entity.RatModel;
import net.dries007.tfc.client.model.entity.RedPiranhaModel;
import net.dries007.tfc.client.model.entity.SabertoothModel;
import net.dries007.tfc.client.model.entity.SpottedGudgeonModel;
import net.dries007.tfc.client.model.entity.TFCChickenModel;
import net.dries007.tfc.client.model.entity.TFCCowModel;
import net.dries007.tfc.client.model.entity.TFCGoatModel;
import net.dries007.tfc.client.model.entity.TFCPigModel;
import net.dries007.tfc.client.model.entity.TFCSheepModel;
import net.dries007.tfc.client.model.entity.TFCTurtleModel;
import net.dries007.tfc.client.model.entity.TFCWolfModel;
import net.dries007.tfc.client.model.entity.TigerModel;
import net.dries007.tfc.client.model.entity.TilapiaModel;
import net.dries007.tfc.client.model.entity.TurkeyModel;
import net.dries007.tfc.client.model.entity.VaneModel;
import net.dries007.tfc.client.model.entity.WaterWheelModel;
import net.dries007.tfc.client.model.entity.WildebeestModel;
import net.dries007.tfc.client.model.entity.WindmillBladeLatticeModel;
import net.dries007.tfc.client.model.entity.WindmillBladeModel;
import net.dries007.tfc.client.model.entity.WindmillBladeRusticModel;
import net.dries007.tfc.client.model.entity.YakModel;
import net.dries007.tfc.client.overworld.LevelRendererExtension;
import net.dries007.tfc.client.overworld.StarsReloadListener;
import net.dries007.tfc.client.particle.AnimatedParticle;
import net.dries007.tfc.client.particle.BubbleColumnDownParticle;
import net.dries007.tfc.client.particle.BubbleColumnUpParticle;
import net.dries007.tfc.client.particle.BubbleParticle;
import net.dries007.tfc.client.particle.FallingLeafParticle;
import net.dries007.tfc.client.particle.FluidDripParticle;
import net.dries007.tfc.client.particle.GlintParticleProvider;
import net.dries007.tfc.client.particle.LeafParticle;
import net.dries007.tfc.client.particle.SleepParticle;
import net.dries007.tfc.client.particle.SparkParticle;
import net.dries007.tfc.client.particle.SteamParticle;
import net.dries007.tfc.client.particle.TFCParticles;
import net.dries007.tfc.client.particle.VariableHeightSmokeParticle;
import net.dries007.tfc.client.particle.WaterFlowParticle;
import net.dries007.tfc.client.particle.WindParticle;
import net.dries007.tfc.client.render.blockentity.AnemometerBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.AnvilBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.AxleBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.BarrelBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.BellowsBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.BladedAxleBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.BowlBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.BuoyBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.CalendarClockBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.ChannelBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.CharcoalForgeBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.ChestItemRenderer;
import net.dries007.tfc.client.render.blockentity.CrankshaftBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.CrucibleBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.FirepitBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.GlassBasinBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.GrillBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.HotPouredGlassBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.JavelinItemRenderer;
import net.dries007.tfc.client.render.blockentity.LobsterTrapBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.LoomBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.MoldBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.NestBoxBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.PanItemRenderer;
import net.dries007.tfc.client.render.blockentity.PitKilnBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.PlacedItemBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.PotBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.PowerLoomBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.QuernBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.SluiceBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.TFCBellBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.TFCChestBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.TFCHangingSignBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.TFCSignBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.ToolRackBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.TripHammerBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.VaneBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.WaterWheelBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.WindmillBlockEntityRenderer;
import net.dries007.tfc.client.render.blockentity.PowderkegBlockEntityRenderer;
import net.dries007.tfc.client.render.entity.AnimalRenderer;
import net.dries007.tfc.client.render.entity.DogRenderer;
import net.dries007.tfc.client.render.entity.GlowArrowRenderer;
import net.dries007.tfc.client.render.entity.JellyfishRenderer;
import net.dries007.tfc.client.render.entity.JerboaRenderer;
import net.dries007.tfc.client.render.entity.LemmingRenderer;
import net.dries007.tfc.client.render.entity.MongooseRenderer;
import net.dries007.tfc.client.render.entity.OctopoteuthisRenderer;
import net.dries007.tfc.client.render.entity.OviparousRenderer;
import net.dries007.tfc.client.render.entity.PenguinRenderer;
import net.dries007.tfc.client.render.entity.RatRenderer;
import net.dries007.tfc.client.render.entity.SimpleMobRenderer;
import net.dries007.tfc.client.render.entity.TFCBoatRenderer;
import net.dries007.tfc.client.render.entity.TFCCatRenderer;
import net.dries007.tfc.client.render.entity.TFCChestBoatRenderer;
import net.dries007.tfc.client.render.entity.TFCChestedHorseRenderer;
import net.dries007.tfc.client.render.entity.TFCCodRenderer;
import net.dries007.tfc.client.render.entity.TFCFishingHookRenderer;
import net.dries007.tfc.client.render.entity.TFCHorseRenderer;
import net.dries007.tfc.client.render.entity.TFCPufferfishRenderer;
import net.dries007.tfc.client.render.entity.TFCSalmonRenderer;
import net.dries007.tfc.client.render.entity.TFCSquidRenderer;
import net.dries007.tfc.client.render.entity.TFCTropicalFishRenderer;
import net.dries007.tfc.client.render.entity.ThrownJavelinRenderer;
import net.dries007.tfc.client.render.entity.BactrianCamelRenderer;
import net.dries007.tfc.client.screen.AnvilPlanScreen;
import net.dries007.tfc.client.screen.AnvilScreen;
import net.dries007.tfc.client.screen.BarrelScreen;
import net.dries007.tfc.client.screen.BlastFurnaceScreen;
import net.dries007.tfc.client.screen.CalendarScreen;
import net.dries007.tfc.client.screen.CharcoalForgeScreen;
import net.dries007.tfc.client.screen.ClimateScreen;
import net.dries007.tfc.client.screen.CreateTFCWorldScreen;
import net.dries007.tfc.client.screen.CrucibleScreen;
import net.dries007.tfc.client.screen.FireboxScreen;
import net.dries007.tfc.client.screen.FirepitScreen;
import net.dries007.tfc.client.screen.GrillScreen;
import net.dries007.tfc.client.screen.KnappingScreen;
import net.dries007.tfc.client.screen.LargeVesselScreen;
import net.dries007.tfc.client.screen.MoldLikeAlloyScreen;
import net.dries007.tfc.client.screen.NestBoxScreen;
import net.dries007.tfc.client.screen.NutritionScreen;
import net.dries007.tfc.client.screen.PotScreen;
import net.dries007.tfc.client.screen.PowderkegScreen;
import net.dries007.tfc.client.screen.SaladScreen;
import net.dries007.tfc.client.screen.ScribingTableScreen;
import net.dries007.tfc.client.screen.SewingTableScreen;
import net.dries007.tfc.client.screen.SmallVesselInventoryScreen;
import net.dries007.tfc.common.blockentities.TFCBlockEntities;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.TooltipBlock;
import net.dries007.tfc.common.blocks.plant.KrummholzBlock;
import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.blocks.rock.RockCategory;
import net.dries007.tfc.common.blocks.soil.ConnectedGrassBlock;
import net.dries007.tfc.common.blocks.soil.SoilBlockType;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.common.component.TFCComponents;
import net.dries007.tfc.common.component.heat.Heat;
import net.dries007.tfc.common.component.heat.HeatCapability;
import net.dries007.tfc.common.container.TFCContainerTypes;
import net.dries007.tfc.common.entities.TFCEntities;
import net.dries007.tfc.common.entities.aquatic.Fish;
import net.dries007.tfc.common.entities.aquatic.Manatee;
import net.dries007.tfc.common.fluids.TFCFluids;
import net.dries007.tfc.common.items.TFCFishingRodItem;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.config.TFCConfig;
import net.dries007.tfc.mixin.client.accessor.BiomeColorsAccessor;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.Metal;

import static net.dries007.tfc.common.blocks.wood.Wood.BlockType.*;

public final class ClientEventHandler
{
    private static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(TerraFirmaCraft.MOD_ID);
    private static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS = DependentDeferredRegister.createEntityRenderers(TerraFirmaCraft.MOD_ID);
    private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS = DependentDeferredRegister.createBlockEntityRenderers(TerraFirmaCraft.MOD_ID);
    private static final DependentDeferredRegister.ParticleProviders PARTICLE_PROVIDERS = DependentDeferredRegister.createParticleProviders(TerraFirmaCraft.MOD_ID);

    /**
     * Texture locations for both vanilla and TFC fluid textures
     */
    public static final Identifier WATER_STILL = Helpers.identifierMC("block/water_still");
    public static final Identifier WATER_FLOW = Helpers.identifierMC("block/water_flow");
    public static final Identifier WATER_OVERLAY = Helpers.identifierMC("block/water_overlay");
    /**
     * @see net.minecraft.client.renderer.ScreenEffectRenderer#UNDERWATER_LOCATION
     */
    public static final Identifier UNDERWATER_LOCATION = Helpers.identifierMC("textures/misc/underwater.png");

    public static final Identifier MOLTEN_STILL = Helpers.identifier("block/molten_still");
    public static final Identifier MOLTEN_FLOW = Helpers.identifier("block/molten_flow");


    public static void init(ModContainer mod, IEventBus bus)
    {
        bus.addListener(ClientEventHandler::clientSetup);
        bus.addListener(ClientEventHandler::registerModelLoaders);
        bus.addListener(ClientEventHandler::registerSpecialModels);
        bus.addListener(MoldTableBlockModel::registerStandaloneModels);
        bus.addListener(ClientEventHandler::registerColorHandlerBlocks);
        bus.addListener(ClientEventHandler::registerColorHandlerItems);
        bus.addListener(ClientEventHandler::registerColorResolvers);
        bus.addListener(ClientEventHandler::registerClientReloadListeners);
        bus.addListener(ClientEventHandler::registerTooltipFactories);
        bus.addListener(ClientEventHandler::registerKeyBindings);
        bus.addListener(ClientEventHandler::registerLayerDefinitions);
        bus.addListener(ClientEventHandler::registerPresetEditors);
        registerMenuScreens();
        registerEntityRenderers();
        registerParticleFactories();
        MENU_SCREENS.register(bus);
        ENTITY_RENDERERS.register(bus);
        BLOCK_ENTITY_RENDERERS.register(bus);
        PARTICLE_PROVIDERS.register(bus);

        bus.addListener(ClientEventHandler::registerExtensions);
        bus.addListener(ClientEventHandler::registerFluidModels);
        bus.addListener(ClientEventHandler::registerDimensionEffects);
        bus.addListener(IngameOverlays::registerOverlays);

        mod.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }


    @SuppressWarnings("deprecation")
    public static void clientSetup(FMLClientSetupEvent event)
    {
        event.enqueueWork(() -> {

            for (Metal metal : Metal.values())
            {
                if (metal.allParts())
                {
                    Item rod = TFCItems.METAL_ITEMS.get(metal).get(Metal.ItemType.FISHING_ROD).get();
                    ItemProperties.register(rod, Helpers.identifier("cast"), (stack, level, entity, unused) -> {
                        if (entity == null)
                        {
                            return 0.0F;
                        }
                        else
                        {
                            return entity instanceof Player player && TFCFishingRodItem.isThisTheHeldRod(player, stack) && player.fishing != null ? 1.0F : 0.0F;
                        }
                    });

                    Item shield = TFCItems.METAL_ITEMS.get(metal).get(Metal.ItemType.SHIELD).get();
                    ItemProperties.register(shield, Helpers.identifierMC("blocking"), (stack, level, entity, unused) -> {
                        if (entity == null)
                        {
                            return 0.0F;
                        }
                        else
                        {
                            return entity instanceof Player && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f;
                        }
                    });

                    Item javelin = TFCItems.METAL_ITEMS.get(metal).get(Metal.ItemType.JAVELIN).get();
                    ItemProperties.register(javelin, Helpers.identifier("throwing"), (stack, level, entity, unused) ->
                        entity != null && ((entity.isUsingItem() && entity.getUseItem() == stack) || (entity instanceof Monster monster && monster.isAggressive())) ? 1.0F : 0.0F
                    );
                }
            }

            TFCItems.ROCK_TOOLS.values().forEach(tool -> {
                Item javelin = tool.get(RockCategory.ItemType.JAVELIN).get();
                ItemProperties.register(javelin, Helpers.identifier("throwing"), (stack, level, entity, unused) ->
                    entity != null && ((entity.isUsingItem() && entity.getUseItem() == stack) || (entity instanceof Monster monster && monster.isAggressive())) ? 1.0F : 0.0F
                );
            });

            ItemProperties.register(TFCItems.HANDSTONE.get(), Helpers.identifier("damaged"), (stack, level, entity, unused) -> stack.getDamageValue() > stack.getMaxDamage() - 10 ? 1F : 0F);

            registerSealedProperty(TFCBlocks.POWDERKEG, TFCComponents.CONTENTS);
            registerSealedProperty(TFCBlocks.LARGE_VESSEL, TFCComponents.CONTENTS);
            TFCBlocks.GLAZED_LARGE_VESSELS.values().forEach(item -> registerSealedProperty(item, TFCComponents.CONTENTS));
            TFCBlocks.WOODS.values().forEach(map -> registerSealedProperty(map.get(BARREL), TFCComponents.BARREL, barrel -> !barrel.isEmpty()));

            /*ItemProperties.register(TFCBlocks.LIGHT.get().asItem(), Helpers.identifierMC("level"), (stack, level, entity, unused) -> {
                CompoundTag stackTag = stack.getTag();
                if (stackTag != null && stackTag.contains("level", Tag.TAG_INT))
                {
                    return stackTag.getInt("level") / 16F;
                }
                return 1.0F;
            });
*/
            ItemProperties.register(TFCItems.BLOWPIPE_WITH_GLASS.get(), Helpers.identifier("heat"), (stack, level, entity, unused) -> Mth.clamp(HeatCapability.getTemperature(stack) / Heat.maxVisibleTemperature(), 0, 1));
            ItemProperties.register(TFCItems.CERAMIC_BLOWPIPE_WITH_GLASS.get(), Helpers.identifier("heat"), (stack, level, entity, unused) -> Mth.clamp(HeatCapability.getTemperature(stack) / Heat.maxVisibleTemperature(), 0, 1));

            TFCBlocks.WOODS.forEach((wood, map) -> {
                HorseChestLayer.registerChest(map.get(CHEST).get().asItem(), Helpers.identifier("textures/entity/chest/horse/" + wood.getSerializedName() + ".png"));
                HorseChestLayer.registerChest(map.get(TRAPPED_CHEST).get().asItem(), Helpers.identifier("textures/entity/chest/horse/" + wood.getSerializedName() + ".png"));
                HorseChestLayer.registerChest(map.get(BARREL).get().asItem(), Helpers.identifier("textures/entity/chest/horse/" + wood.getSerializedName() + "_barrel.png"));
            });
        });

        // Render Types
        final RenderType solid = RenderType.solid();
        final RenderType cutout = RenderType.cutout();
        final RenderType cutoutMipped = RenderType.cutoutMipped();
        final RenderType translucent = RenderType.translucent();

        // todo this is non-functional
        final Predicate<RenderType> ghostBlock = rt -> rt == cutoutMipped || rt == Sheets.translucentCullBlockSheet();

        // Rock blocks
        TFCBlocks.ROCK_BLOCKS.values().forEach(map -> {
            ItemBlockRenderTypes.setRenderLayer(map.get(Rock.BlockType.SPIKE).get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(map.get(Rock.BlockType.ROPE_ANCHOR).get(), cutout);
            ItemBlockRenderTypes.setRenderLayer(map.get(Rock.BlockType.AQUEDUCT).get(), cutout);
        });
        TFCBlocks.ORES.values().forEach(map -> map.values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutout)));
        TFCBlocks.GRADED_ORES.values().forEach(map -> map.values().forEach(inner -> inner.values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutout))));
        TFCBlocks.ORE_DEPOSITS.values().forEach(map -> map.values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutout)));

        // Wood blocks
        TFCBlocks.WOODS.values().forEach(map -> {
            Stream.of(SAPLING, DOOR, TRAPDOOR, FENCE, FENCE_GATE, BUTTON, PRESSURE_PLATE, SLAB, STAIRS, TWIG, BARREL, SCRIBING_TABLE, SEWING_TABLE, SHELF, POTTED_SAPLING, ENCASED_AXLE, CLUTCH, GEAR_BOX).forEach(type -> ItemBlockRenderTypes.setRenderLayer(map.get(type).get(), cutout));

        });

        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.TREE_ROOTS.get(), cutoutMipped);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.POTTED_PINE_KRUMMHOLZ.get(), cutoutMipped);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.POTTED_DOUGLAS_FIR_KRUMMHOLZ.get(), cutoutMipped);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.POTTED_SPRUCE_KRUMMHOLZ.get(), cutoutMipped);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.POTTED_WHITE_CEDAR_KRUMMHOLZ.get(), cutoutMipped);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.POTTED_ASPEN_KRUMMHOLZ.get(), cutoutMipped);

        // Grass
        TFCBlocks.SOIL.get(SoilBlockType.GRASS).values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutoutMipped));
        TFCBlocks.SOIL.get(SoilBlockType.CLAY_GRASS).values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutoutMipped));
        TFCBlocks.SOIL.get(SoilBlockType.DUFF).values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutoutMipped));
        TFCBlocks.SOIL.get(SoilBlockType.CLAY_DUFF).values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutoutMipped));
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.PEAT_GRASS.get(), cutoutMipped);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.KAOLIN_CLAY_GRASS.get(), cutoutMipped);

        // Metal blocks
        TFCBlocks.METALS.values().forEach(map -> map.values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutout)));

        // Groundcover
        TFCBlocks.GROUNDCOVER.values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutout));
        TFCBlocks.SMALL_ORES.values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutout));
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.CALCITE.get(), cutout);

        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.ICICLE.get(), translucent);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.SEA_ICE.get(), cutout);
        TFCBlocks.COLORED_POURED_GLASS.values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), translucent));
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.POURED_GLASS.get(), translucent);

        // Plants
        TFCBlocks.CROPS.values().forEach(reg -> {
            if (reg.get() instanceof IGhostBlockHandler)
            {
                ItemBlockRenderTypes.setRenderLayer(reg.get(), ghostBlock);
            }
            else
            {
                ItemBlockRenderTypes.setRenderLayer(reg.get(), cutout);
            }
        });
        TFCBlocks.DEAD_CROPS.values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutout));
        TFCBlocks.WILD_CROPS.values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutout));

        TFCBlocks.PLANTS.values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutout));
        TFCBlocks.POTTED_PLANTS.values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutout));
        TFCBlocks.CORAL.values().forEach(map -> map.values().forEach(reg -> ItemBlockRenderTypes.setRenderLayer(reg.get(), cutout)));
        TFCBlocks.SPREADING_BUSHES.values().forEach(bush -> ItemBlockRenderTypes.setRenderLayer(bush.get(), cutoutMipped));
        TFCBlocks.SPREADING_CANES.values().forEach(bush -> ItemBlockRenderTypes.setRenderLayer(bush.get(), cutoutMipped));
        TFCBlocks.STATIONARY_BUSHES.values().forEach(bush -> ItemBlockRenderTypes.setRenderLayer(bush.get(), cutoutMipped));
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.CRANBERRY_BUSH.get(), cutoutMipped);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.DEAD_BERRY_BUSH.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.DEAD_CANE.get(), cutout);
        TFCBlocks.FRUIT_TREE_SAPLINGS.values().forEach(leaves -> ItemBlockRenderTypes.setRenderLayer(leaves.get(), cutout));
        TFCBlocks.FRUIT_TREE_POTTED_SAPLINGS.values().forEach(leaves -> ItemBlockRenderTypes.setRenderLayer(leaves.get(), cutout));
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.BANANA_PLANT.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.DEAD_BANANA_PLANT.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.BANANA_SAPLING.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.BANANA_POTTED_SAPLING.get(), cutout);

        // Other
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.FIREPIT.get(), ghostBlock);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.GRILL.get(), ghostBlock);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.POT.get(), ghostBlock);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.STOVE.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.STOVE_POT.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.CERAMIC_BOWL.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.TORCH.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.WALL_TORCH.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.DEAD_TORCH.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.DEAD_WALL_TORCH.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.WATTLE.get(), ghostBlock);
        TFCBlocks.STAINED_WATTLE.values().forEach(wattle -> ItemBlockRenderTypes.setRenderLayer(wattle.get(), ghostBlock));
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.UNSTAINED_WATTLE.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.INGOT_PILE.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.DOUBLE_INGOT_PILE.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.SCRAPING.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.STEEL_PIPE.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.STEEL_PUMP.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.ROPE.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.HANGING_ROPE.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.STEEL_ROPE_ANCHOR.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.LOBSTER_TRAP.get(), cutout);

        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.COMPOSTER.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.BLOOMERY.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.FIRE_BRICK_SHELF.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.FIREPROOF_DOOR.get(), cutout);
        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.ICE_PILE.get(), translucent);

        ItemBlockRenderTypes.setRenderLayer(TFCBlocks.LARGE_VESSEL.get(), cutout);
        TFCBlocks.GLAZED_LARGE_VESSELS.values().forEach(vessel -> ItemBlockRenderTypes.setRenderLayer(vessel.get(), cutout));

        // Fluids
        ItemBlockRenderTypes.setRenderLayer(TFCFluids.SALT_WATER.getFlowing(), translucent);
        ItemBlockRenderTypes.setRenderLayer(TFCFluids.SALT_WATER.getSource(), translucent);
        ItemBlockRenderTypes.setRenderLayer(TFCFluids.SPRING_WATER.getFlowing(), translucent);
        ItemBlockRenderTypes.setRenderLayer(TFCFluids.SPRING_WATER.getSource(), translucent);
        ItemBlockRenderTypes.setRenderLayer(TFCFluids.RIVER_WATER.get(), translucent);

        // Misc
        BiomeColorsAccessor.accessor$setWaterColorsResolver(TFCColors.FRESH_WATER);

        for (Wood wood : Wood.VALUES)
        {
            Sheets.addWoodType(wood.getVanillaWoodType());
        }
    }

    private static final Identifier SEALED = Helpers.identifier("sealed");
    private static final Identifier MANATEE = RenderHelpers.animalTexture("manatee");
    private static final Identifier MANATEE_ALGAE = RenderHelpers.animalTexture("manatee_algae");

    private static <T> void registerSealedProperty(ItemLike item, Supplier<? extends DataComponentType<T>> type)
    {
        registerSealedProperty(item, type, t -> true);
    }

    private static <T> void registerSealedProperty(ItemLike item, Supplier<? extends DataComponentType<T>> type, Predicate<T> predicate)
    {
        ItemProperties.register(item.asItem(), SEALED, (stack, level, entity, unused) -> stack.has(type) && predicate.test(stack.get(type)) ? 1.0f : 0f);
    }

    private static void registerMenuScreens()
    {
        MENU_SCREENS.registerScreen(TFCContainerTypes.CALENDAR.holder(), CalendarScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.NUTRITION.holder(), NutritionScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.CLIMATE.holder(), ClimateScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.SALAD.holder(), SaladScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.WORKBENCH.holder(), CraftingScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.FIREPIT.holder(), FirepitScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.GRILL.holder(), GrillScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.POT.holder(), PotScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.POWDERKEG.holder(), PowderkegScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.CHARCOAL_FORGE.holder(), CharcoalForgeScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.FIREBOX.holder(), FireboxScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.NEST_BOX.holder(), NestBoxScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.CRUCIBLE.holder(), CrucibleScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.BARREL.holder(), BarrelScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.ANVIL.holder(), AnvilScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.ANVIL_PLAN.holder(), AnvilPlanScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.BLAST_FURNACE.holder(), BlastFurnaceScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.CHEST_9x2.holder(), ContainerScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.CHEST_9x4.holder(), ContainerScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.KNAPPING.holder(), KnappingScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.SMALL_VESSEL_INVENTORY.holder(), SmallVesselInventoryScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.MOLD_LIKE_ALLOY.holder(), MoldLikeAlloyScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.LARGE_VESSEL.holder(), LargeVesselScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.SCRIBING_TABLE.holder(), ScribingTableScreen::new);
        MENU_SCREENS.registerScreen(TFCContainerTypes.SEWING_TABLE.holder(), SewingTableScreen::new);
    }

    public static void registerTooltipFactories(RegisterClientTooltipComponentFactoriesEvent event)
    {
        event.register(TooltipBlock.Instance.class, ClientInventoryTooltip::new);
    }

    public static void registerKeyBindings(RegisterKeyMappingsEvent event)
    {
        event.register(TFCKeyBindings.PLACE_BLOCK);
        event.register(TFCKeyBindings.CYCLE_CHISEL_MODE);
        event.register(TFCKeyBindings.STACK_FOOD);
    }

    private static void registerEntityRenderers()
    {
        // Entities
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FALLING_BLOCK.holder(), FallingBlockRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FISHING_BOBBER.holder(), TFCFishingHookRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.THROWN_JAVELIN.holder(), ThrownJavelinRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.GLOW_ARROW.holder(), GlowArrowRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.SEAT.holder(), NoopRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.ROPE_KNOT.holder(), LeashKnotRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.CHEST_MINECART.holder(), ctx -> new MinecartRenderer<>(ctx, RenderHelpers.layerId("chest_minecart")));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.HOLDING_MINECART.holder(), ctx -> new MinecartRenderer<>(ctx, RenderHelpers.layerId("holding_minecart")));
        for (Wood wood : Wood.VALUES)
        {
            ENTITY_RENDERERS.registerRenderer(TFCEntities.BOATS.get(wood).holder(), ctx -> new TFCBoatRenderer(ctx, wood.getSerializedName()));
            ENTITY_RENDERERS.registerRenderer(TFCEntities.CHEST_BOATS.get(wood).holder(), ctx -> new TFCChestBoatRenderer(ctx, wood.getSerializedName()));
        }
        ENTITY_RENDERERS.registerRenderer(TFCEntities.COD.holder(), TFCCodRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.SALMON).holder(), TFCSalmonRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.LARGEMOUTH_BASS).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, CodModel::new, "largemouth_bass").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.SMALLMOUTH_BASS).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, CodModel::new, "smallmouth_bass").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.LAKE_TROUT).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, CodModel::new, "lake_trout").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.RAINBOW_TROUT).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, CodModel::new, "rainbow_trout").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.CRAPPIE).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, CodModel::new, "crappie").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.BLUEGILL).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, BluegillModel::new, "bluegill").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.NORTHERN_PIKE).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, NorthernPikeModel::new, "northern_pike").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.BURBOT).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, BurbotModel::new, "burbot").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.ARCTIC_CHAR).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, ArcticCharModel::new, "arctic_char").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.MUKSUN).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, MuksunModel::new, "muksun").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.TILAPIA).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, TilapiaModel::new, "tilapia").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.SPOTTED_GUDGEON).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, SpottedGudgeonModel::new, "spotted_gudgeon").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.PEACOCK_BASS).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, PeacockBassModel::new, "peacock_bass").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.PACU).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, PacuModel::new, "pacu").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FRESHWATER_FISH.get(Fish.RED_PIRANHA).holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, RedPiranhaModel::new, "red_piranha").flops().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.TROPICAL_FISH.holder(), TFCTropicalFishRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.PUFFERFISH.holder(), TFCPufferfishRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.JELLYFISH.holder(), JellyfishRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.LOBSTER.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, LobsterModel::new, "lobster").build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.CRAYFISH.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, LobsterModel::new, "crayfish").build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.ISOPOD.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, IsopodModel::new, "isopod").build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.HORSESHOE_CRAB.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, HorseshoeCrabModel::new, "horseshoe_crab").build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.DOLPHIN.holder(), DolphinRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.ORCA.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, OrcaModel::new, "orca").build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.MANATEE.holder(), ctx -> new SimpleMobRenderer.Builder<Manatee, ManateeModel>(ctx, ManateeModel::new, "manatee").texture(e -> e.hasAlgae() ? MANATEE_ALGAE : MANATEE).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.TURTLE.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, TFCTurtleModel::new, "turtle").build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.POND_TURTLE.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, PondTurtleModel::new, "pond_turtle").build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.PENGUIN.holder(), PenguinRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.LEOPARD_SEAL.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, LeopardSealModel::new, "seal").build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FROG.holder(), FrogRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.POLAR_BEAR.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, PolarBearModel::new, "polar_bear").shadow(0.9f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.GRIZZLY_BEAR.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, GrizzlyBearModel::new, "grizzly_bear").shadow(0.9f).scale(1.1f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.BLACK_BEAR.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, BlackBearModel::new, "black_bear").shadow(0.9f).scale(0.9f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.COUGAR.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, CougarModel::new, "cougar").shadow(0.8f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.PANTHER.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, CougarModel::new, "panther").shadow(0.8f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.LION.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, LionModel::new, "lion").shadow(0.8f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.SABERTOOTH.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, SabertoothModel::new, "sabertooth").shadow(0.8f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.TIGER.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, TigerModel::new, "tiger").shadow(0.8f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.CROCODILE.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, CrocodileModel::new, "crocodile").shadow(0.8f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.WOLF.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, TFCWolfModel::new, "wolf").shadow(0.5f).scale(1.1f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.HYENA.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, HyenaModel::new, "hyena").shadow(0.5f).scale(1.1f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.DIREWOLF.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, DirewolfModel::new, "direwolf").shadow(0.9f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.SQUID.holder(), ctx -> new TFCSquidRenderer<>(ctx, new SquidModel<>(RenderHelpers.bakeSimple(ctx, "squid"))));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.OCTOPOTEUTHIS.holder(), ctx -> new OctopoteuthisRenderer(ctx, new SquidModel<>(RenderHelpers.bakeSimple(ctx, "glow_squid"))));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.PIG.holder(), ctx -> new AnimalRenderer<>(ctx, new TFCPigModel<>(RenderHelpers.bakeSimple(ctx, "pig")), "pig"));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.COW.holder(), ctx -> new AnimalRenderer<>(ctx, new TFCCowModel(RenderHelpers.bakeSimple(ctx, "cow")), "cow"));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.GOAT.holder(), ctx -> new AnimalRenderer<>(ctx, new TFCGoatModel(RenderHelpers.bakeSimple(ctx, "goat")), "goat"));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.YAK.holder(), ctx -> new AnimalRenderer<>(ctx, new YakModel(RenderHelpers.bakeSimple(ctx, "yak")), "yak"));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.ALPACA.holder(), ctx -> new AnimalRenderer<>(ctx, new AlpacaModel(RenderHelpers.bakeSimple(ctx, "alpaca")), "alpaca"));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.SHEEP.holder(), ctx -> new AnimalRenderer<>(ctx, new TFCSheepModel(RenderHelpers.bakeSimple(ctx, "sheep")), "sheep"));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.MUSK_OX.holder(), ctx -> new AnimalRenderer<>(ctx, new MuskOxModel(RenderHelpers.bakeSimple(ctx, "musk_ox")), "musk_ox"));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.CHICKEN.holder(), ctx -> new OviparousRenderer<>(ctx, new TFCChickenModel(RenderHelpers.bakeSimple(ctx, "chicken")), "chicken", "rooster", "chick"));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.DUCK.holder(), ctx -> new OviparousRenderer<>(ctx, new DuckModel(RenderHelpers.bakeSimple(ctx, "duck")), "duck", "drake", "duckling"));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.QUAIL.holder(), ctx -> new OviparousRenderer<>(ctx, new QuailModel(RenderHelpers.bakeSimple(ctx, "quail")), "quail", "quail_male", "quail_chick"));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.RABBIT.holder(), RabbitRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.FOX.holder(), FoxRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.PANDA.holder(), PandaRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.OCELOT.holder(), OcelotRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.BONGO.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, BongoModel::new, "bongo").shadow(0.6f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.CARIBOU.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, CaribouModel::new, "caribou").shadow(0.6f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.DEER.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, DeerModel::new, "deer").shadow(0.6f).hasBabyTexture().build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.GAZELLE.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, GazelleModel::new, "gazelle").shadow(0.6f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.GROUSE.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, GrouseModel::new, "grouse").shadow(0.5f).texture(e -> RenderHelpers.getGenderedTexture(e, "grouse")).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.PHEASANT.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, PheasantModel::new, "pheasant").shadow(0.5f).texture(e -> RenderHelpers.getGenderedTexture(e, "pheasant")).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.TURKEY.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, TurkeyModel::new, "turkey").shadow(0.5f).texture(e -> RenderHelpers.getGenderedTexture(e, "turkey")).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.PEAFOWL.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, PeafowlModel::new, "peafowl").shadow(0.5f).texture(e -> RenderHelpers.getGenderedTexture(e, "peafowl")).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.MULE.holder(), ctx -> new TFCChestedHorseRenderer<>(ctx, 0.92F, RenderHelpers.layerId("mule"), "mule"));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.DONKEY.holder(), ctx -> new TFCChestedHorseRenderer<>(ctx, 0.87F, RenderHelpers.layerId("donkey"), "donkey"));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.HORSE.holder(), TFCHorseRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.DROMEDARY_CAMEL.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, CamelModel::new, "dromedary_camel").shadow(0.7f).texture((e) -> Identifier.withDefaultNamespace("textures/entity/camel/camel.png")).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.BACTRIAN_CAMEL.holder(), ctx -> new BactrianCamelRenderer<>(ctx, new BactrianCamelModel(RenderHelpers.bakeSimple(ctx, "bactrian_camel")), 0.6F));
        ENTITY_RENDERERS.registerRenderer(TFCEntities.RAT.holder(), RatRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.JERBOA.holder(), JerboaRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.LEMMING.holder(), LemmingRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.MONGOOSE.holder(), MongooseRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.CAT.holder(), TFCCatRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.DOG.holder(), DogRenderer::new);
        ENTITY_RENDERERS.registerRenderer(TFCEntities.BOAR.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, BoarModel::new, "boar").build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.WILDEBEEST.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, WildebeestModel::new, "wildebeest").build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.MOOSE.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, MooseModel::new, "moose").shadow(1.0f).scale(0.8f).build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.BISON.holder(), ctx -> new SimpleMobRenderer.Builder<>(ctx, BisonModel::new, "bison").build());
        ENTITY_RENDERERS.registerRenderer(TFCEntities.ARMADILLO.holder(), ArmadilloRenderer::new);

        // BEs
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.FIREPIT.holder(), ctx -> new FirepitBlockEntityRenderer<>());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.POT.holder(), ctx -> new PotBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.GRILL.holder(), ctx -> new GrillBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.PLACED_ITEM.holder(), ctx -> new PlacedItemBlockEntityRenderer<>());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.PIT_KILN.holder(), ctx -> new PitKilnBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.SHELF.holder(), ctx -> new PlacedItemBlockEntityRenderer<>());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.QUERN.holder(), ctx -> new QuernBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.CHEST.holder(), TFCChestBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.TRAPPED_CHEST.holder(), TFCChestBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.LOOM.holder(), ctx -> new LoomBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.POWER_LOOM.holder(), ctx -> new PowerLoomBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.SLUICE.holder(), ctx -> new SluiceBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.BELLOWS.holder(), ctx -> new BellowsBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.TOOL_RACK.holder(), ctx -> new ToolRackBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.SIGN.holder(), TFCSignBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.HANGING_SIGN.holder(), TFCHangingSignBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.BARREL.holder(), ctx -> new BarrelBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.CRUCIBLE.holder(), ctx -> new CrucibleBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.LECTERN.holder(), LecternRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.ANVIL.holder(), ctx -> new AnvilBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.CHARCOAL_FORGE.holder(), ctx -> new CharcoalForgeBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.NEST_BOX.holder(), ctx -> new NestBoxBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.BELL.holder(), TFCBellBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.BOWL.holder(), ctx -> new BowlBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.HOT_POURED_GLASS.holder(), ctx -> new HotPouredGlassBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.GLASS_BASIN.holder(), ctx -> new GlassBasinBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.AXLE.holder(), ctx -> new AxleBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.BLADED_AXLE.holder(), ctx -> new BladedAxleBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.TRIP_HAMMER.holder(), ctx -> new TripHammerBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.WATER_WHEEL.holder(), WaterWheelBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.WINDMILL.holder(), WindmillBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.VANE.holder(), VaneBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.ANEMOMETER.holder(), AnemometerBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.CRANKSHAFT.holder(), ctx -> new CrankshaftBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.BELL.holder(), TFCBellBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.CHANNEL.holder(), ctx -> new ChannelBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.MOLD_TABLE.holder(), ctx -> new MoldBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.CALENDAR_CLOCK.holder(), CalendarClockBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.POWDERKEG.holder(), ctx -> new PowderkegBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.BUOY.holder(), ctx -> new BuoyBlockEntityRenderer());
        BLOCK_ENTITY_RENDERERS.registerRenderer(TFCBlockEntities.LOBSTER_TRAP.holder(), ctx -> new LobsterTrapBlockEntityRenderer());
    }

    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event)
    {
        LayerDefinition boatLayer = BoatModel.createBodyModel();
        LayerDefinition raftLayer = RaftModel.createBodyModel();
        LayerDefinition chestLayer = ChestBoatModel.createBodyModel();
        LayerDefinition chestRaftLayer = ChestRaftModel.createBodyModel();
        for (Wood wood : Wood.VALUES)
        {
            event.registerLayerDefinition(TFCBoatRenderer.boatName(wood.getSerializedName()), wood == Wood.PALM ? () -> raftLayer : () -> boatLayer);
            event.registerLayerDefinition(TFCChestBoatRenderer.chestBoatName(wood.getSerializedName()), wood == Wood.PALM ? () -> chestRaftLayer : () -> chestLayer);
        }
        event.registerLayerDefinition(RenderHelpers.layerId("bluegill"), BluegillModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("crappie"), CodModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("smallmouth_bass"), CodModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("largemouth_bass"), CodModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("rainbow_trout"), CodModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("lake_trout"), CodModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("arctic_char"), ArcticCharModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("burbot"), BurbotModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("muksun"), MuksunModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("northern_pike"), NorthernPikeModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("pacu"), PacuModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("peacock_bass"), PeacockBassModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("red_piranha"), RedPiranhaModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("spotted_gudgeon"), SpottedGudgeonModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("tilapia"), TilapiaModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("jellyfish"), JellyfishModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("lobster"), LobsterModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("crayfish"), LobsterModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("horseshoe_crab"), HorseshoeCrabModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("isopod"), IsopodModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("orca"), OrcaModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("manatee"), ManateeModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("turtle"), TFCTurtleModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("pond_turtle"), PondTurtleModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("penguin"), PenguinModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("seal"), LeopardSealModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("polar_bear"), PolarBearModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("grizzly_bear"), GrizzlyBearModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("black_bear"), BlackBearModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("cougar"), CougarModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("panther"), CougarModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("lion"), LionModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("sabertooth"), SabertoothModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("tiger"), TigerModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("crocodile"), CrocodileModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("wolf"), TFCWolfModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("hyena"), HyenaModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("direwolf"), DirewolfModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("squid"), SquidModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("glow_squid"), SquidModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("pig"), () -> TFCPigModel.createTFCBodyLayer(CubeDeformation.NONE));
        event.registerLayerDefinition(RenderHelpers.layerId("cow"), TFCCowModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("goat"), GoatModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("yak"), YakModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("alpaca"), AlpacaModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("sheep"), TFCSheepModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("musk_ox"), MuskOxModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("chicken"), TFCChickenModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("duck"), DuckModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("quail"), QuailModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("bongo"), BongoModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("caribou"), CaribouModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("deer"), DeerModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("gazelle"), GazelleModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("moose"), MooseModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("grouse"), GrouseModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("pheasant"), PheasantModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("turkey"), TurkeyModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("peafowl"), PeafowlModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("rat"), RatModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("lemming"), LemmingModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("jerboa"), JerboaModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("mongoose"), MongooseModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("dog"), DogModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("cat"), () -> LayerDefinition.create(OcelotModel.createBodyMesh(CubeDeformation.NONE), 64, 32));
        event.registerLayerDefinition(RenderHelpers.layerId("cat_collar"), () -> LayerDefinition.create(OcelotModel.createBodyMesh(new CubeDeformation(0.01f)), 64, 32));
        event.registerLayerDefinition(RenderHelpers.layerId("boar"), BoarModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("wildebeest"), WildebeestModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("bison"), BisonModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("javelin"), JavelinModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("chest_minecart"), MinecartModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("holding_minecart"), MinecartModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("bell_body"), BellRenderer::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("water_wheel"), WaterWheelModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("windmill_blade"), WindmillBladeModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("windmill_blade_lattice"), WindmillBladeLatticeModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("windmill_blade_rustic"), WindmillBladeRusticModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("horse_chest"), ChestedHorseModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("mule"), ChestedHorseModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("donkey"), ChestedHorseModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("dromedary_camel"), CamelModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("bactrian_camel"), BactrianCamelModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("water_wheel"), WaterWheelModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("vane"), VaneModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("anemometer"), AnemometerModel::createBodyLayer);
        event.registerLayerDefinition(RenderHelpers.layerId("calendar_clock"), CalendarClockModel::createBodyLayer);
    }


    public static void registerSpecialModels(ModelEvent.RegisterAdditional event)
    {
        for (String metal : new String[] {"native_copper", "native_silver", "native_gold", "cassiterite"})
        {
            register(event, Helpers.identifier("item/pan/" + metal + "/result"));

            for (Rock rock : Rock.values())
            {
                register(event, Helpers.identifier("item/pan/" + metal + "/" + rock.getSerializedName() + "_half"));
                register(event, Helpers.identifier("item/pan/" + metal + "/" + rock.getSerializedName() + "_full"));
            }
        }

        PlacedItemBlockEntityRenderer.MODELS.forEach((item, model) -> event.register(model.model()));
        FirepitBlockEntityRenderer.BURN_STAGE_MODELS.values().forEach(list -> list.forEach(event::register));

        event.register(CrankshaftBlockEntityRenderer.WHEEL_MODEL);

        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        Map<Identifier, Resource> resources = rm.listResources("models/block/mold", r -> r.getPath().endsWith(".json"));
        for (Identifier model : resources.keySet())
        {
            String path = model.getPath();
            path = path.substring("models/".length(), path.length() - ".json".length());
            register(event, Helpers.resourceLocation(model.getNamespace(), path));
        }

        TFCConfig.CLIENT.additionalSpecialModels.get().forEach(s -> register(event, Helpers.resourceLocation(s)));
    }

    private static void register(ModelEvent.RegisterAdditional event, Identifier id)
    {
        event.register(ModelIdentifier.standalone(id)); // This event will assert this is the case, piss poor API design here
    }

    public static void registerModelLoaders(RegisterEvent event)
    {
        // 26.4 moved model loader registration from ModelEvent to the client loader registry.
        event.register(NeoForgeClientRegistries.Keys.UNBAKED_MODEL_LOADER, helper ->
            helper.register(Helpers.identifier("mold"), new MoldsModelLoader()));
        event.register(ClientRegistries.ITEM_MODEL_TYPE, helper ->
            helper.register(Helpers.identifier("fluid_container"), ContainedFluidModel.Unbaked.MAP_CODEC));
        event.register(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, helper -> {
            helper.register(Helpers.identifier("mold_table"), MoldTableBlockModel.Unbaked.CODEC);
            helper.register(Helpers.identifier("plant"), PlantBlockModel.Unbaked.CODEC);
            helper.register(Helpers.identifier("leaves"), LeavesBlockModel.Unbaked.CODEC);
        });
    }

    @FunctionalInterface
    private interface BlockTintFunction
    {
        int color(BlockState state, @Nullable BlockPos pos);
    }

    private static BlockTintSource blockTint(BlockTintFunction function)
    {
        return new BlockTintSource()
        {
            @Override
            public int color(BlockState state)
            {
                return function.color(state, null);
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos)
            {
                return function.color(state, pos);
            }

            @Override
            public int colorAsTerrainParticle(BlockState state, BlockAndTintGetter level, BlockPos pos)
            {
                return function.color(state, pos);
            }
        };
    }

    private static List<BlockTintSource> blockTints(BlockTintFunction first, BlockTintFunction second)
    {
        return List.of(blockTint(first), blockTint(second));
    }

    public static void registerColorHandlerBlocks(BlockTintSources event)
    {
        final BlockTintSource noTint = blockTintSource((state, pos) -> -1);
        final BlockTintSource grassColor0 = blockTintSource((state, pos) -> TFCColors.getGrassColor(pos, 0));
        final BlockTintSource grassColor1 = blockTintSource((state, pos) -> TFCColors.getGrassColor(pos, 1));
        final List<BlockTintSource> grassColors = List.of(grassColor0, grassColor1);
        final List<BlockTintSource> foliageColors = List.of(
            blockTintSource((state, pos) -> TFCColors.getFoliageColor(pos, 0)), noTint);
        final List<BlockTintSource> tallGrassColors = List.of(
            blockTintSource((state, pos) -> TFCColors.getTallGrassColor(pos, 0)), noTint);
        final List<BlockTintSource> waterColors = List.of(
            blockTintSource((state, pos) -> TFCColors.getWaterColor(pos)),
            blockTintSource((state, pos) -> TFCColors.getWaterColor(pos)));
        final BlockTintSource grassBlockTint = blockTintSource((state, pos) ->
            state.getValue(ConnectedGrassBlock.SNOWY) ? -1 : TFCColors.getGrassColor(pos, 1));
        final List<BlockTintSource> grassBlockColors = List.of(noTint, grassBlockTint);

        TFCBlocks.SOIL.get(SoilBlockType.GRASS).values().forEach(reg -> event.register(grassBlockColors, reg.get()));
        TFCBlocks.SOIL.get(SoilBlockType.CLAY_GRASS).values().forEach(reg -> event.register(grassBlockColors, reg.get()));
        event.register(grassBlockColors, TFCBlocks.PEAT_GRASS.get());
        event.register(grassBlockColors, TFCBlocks.KAOLIN_CLAY_GRASS.get());

        TFCBlocks.PLANTS.forEach((plant, reg) -> {
            if (plant.isBlockTinted())
            {
                final List<BlockTintSource> tintSources =
                    plant.usesWaterTint() ? waterColors :
                    plant.isTallGrass() ? tallGrassColors :
                    plant.isSeasonal() ? List.of(blockTintSource((state, pos) -> TFCColors.getSeasonalFoliageColor(pos, 0, 145)), noTint) :
                    plant.isFoliage() ? foliageColors :
                    grassColors;
                event.register(tintSources, reg.get());
            }
        });
        TFCBlocks.POTTED_PLANTS.forEach((plant, reg) -> {
            if (plant.isFlowerpotTinted())
                event.register(grassColors, reg.get());
        });
        TFCBlocks.WOODS.forEach((wood, reg) -> event.register(
            wood.isConifer() ?
                foliageColors :
                List.of(blockTintSource((state, pos) -> TFCColors.getSeasonalFoliageColor(pos, 0, wood.autumnIndex())), noTint),
            reg.get(Wood.BlockType.LEAVES).get()));

        TFCBlocks.WOODS.forEach((wood, reg) -> event.register(
            wood.isConifer() ?
                List.of(blockColor(0xcf7d13), blockColor(0xcf7d13)) :
                List.of(blockTintSource((state, pos) -> TFCColors.getSeasonalFoliageColor(pos, 0, wood.autumnIndex())), noTint),
            reg.get(Wood.BlockType.FALLEN_LEAVES).get()));

        event.register(List.of(blockTintSource((state, pos) -> TFCColors.getSeasonalFoliageColor(pos, 0, Wood.PINE.autumnIndex())), noTint), TFCBlocks.POTTED_PINE_KRUMMHOLZ.get());
        event.register(List.of(blockTintSource((state, pos) -> TFCColors.getSeasonalFoliageColor(pos, 0, Wood.DOUGLAS_FIR.autumnIndex())), noTint), TFCBlocks.POTTED_DOUGLAS_FIR_KRUMMHOLZ.get());
        event.register(List.of(blockTintSource((state, pos) -> TFCColors.getSeasonalFoliageColor(pos, 0, Wood.SPRUCE.autumnIndex())), noTint), TFCBlocks.POTTED_SPRUCE_KRUMMHOLZ.get());
        event.register(List.of(blockTintSource((state, pos) -> TFCColors.getSeasonalFoliageColor(pos, 0, Wood.WHITE_CEDAR.autumnIndex())), noTint), TFCBlocks.POTTED_WHITE_CEDAR_KRUMMHOLZ.get());
        event.register(List.of(blockTintSource((state, pos) -> TFCColors.getSeasonalFoliageColor(pos, 0, Wood.ASPEN.autumnIndex())), noTint), TFCBlocks.POTTED_ASPEN_KRUMMHOLZ.get());
        event.register(List.of(blockTintSource((state, pos) -> state.getValue(KrummholzBlock.SNOWY) ? -1 : TFCColors.getSeasonalFoliageColor(pos, 0, Wood.PINE.autumnIndex())), noTint), TFCBlocks.PINE_KRUMMHOLZ.get());
        event.register(List.of(blockTintSource((state, pos) -> state.getValue(KrummholzBlock.SNOWY) ? -1 : TFCColors.getSeasonalFoliageColor(pos, 0, Wood.DOUGLAS_FIR.autumnIndex())), noTint), TFCBlocks.DOUGLAS_FIR_KRUMMHOLZ.get());
        event.register(List.of(blockTintSource((state, pos) -> state.getValue(KrummholzBlock.SNOWY) ? -1 : TFCColors.getSeasonalFoliageColor(pos, 0, Wood.SPRUCE.autumnIndex())), noTint), TFCBlocks.SPRUCE_KRUMMHOLZ.get());
        event.register(List.of(blockTintSource((state, pos) -> state.getValue(KrummholzBlock.SNOWY) ? -1 : TFCColors.getSeasonalFoliageColor(pos, 0, Wood.WHITE_CEDAR.autumnIndex())), noTint), TFCBlocks.WHITE_CEDAR_KRUMMHOLZ.get());
        event.register(List.of(blockTintSource((state, pos) -> state.getValue(KrummholzBlock.SNOWY) ? -1 : TFCColors.getSeasonalFoliageColor(pos, 0, Wood.ASPEN.autumnIndex())), noTint), TFCBlocks.ASPEN_KRUMMHOLZ.get());

        TFCBlocks.WILD_CROPS.forEach((crop, reg) -> event.register(grassColors, reg.get()));

        event.register(waterColors, TFCBlocks.SALT_WATER.get(), TFCBlocks.SEA_ICE.get(), TFCBlocks.RIVER_WATER.get());
        event.register(List.of(blockColor(0x5FB5B8), blockColor(0x5FB5B8)), TFCBlocks.SPRING_WATER.get());
    }

    private static BlockTintSource blockTintSource(BlockTintFunction tintFunction)
    {
        return new BlockTintSource()
        {
            @Override
            public int color(BlockState state)
            {
                return tintFunction.color(state, null);
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos)
            {
                return tintFunction.color(state, pos);
            }

            @Override
            public int colorAsTerrainParticle(BlockState state, BlockAndTintGetter level, BlockPos pos)
            {
                return tintFunction.color(state, pos);
            }
        };
    }

    private static BlockTintSource blockColor(int color)
    {
        return blockTintSource((state, pos) -> color);
    }

    public static void registerColorResolvers(RegisterColorHandlersEvent.ColorResolvers event)
    {
        event.register(TFCColors.SALT_WATER);
        event.register(TFCColors.FRESH_WATER);
    }

    public static void registerColorHandlerItems(RegisterColorHandlersEvent.Item event)
    {
        final ItemColor grassColor = (stack, tintIndex) -> TFCColors.getGrassColor(null, tintIndex);
        final ItemColor seasonalFoliageColor = (stack, tintIndex) -> TFCColors.getFoliageColor(null, tintIndex);

        TFCBlocks.PLANTS.forEach((plant, reg) -> {
            if (plant.isItemTinted())
                event.register(plant.isSeasonal() ? seasonalFoliageColor : grassColor, reg.get());
        });
        TFCBlocks.WOODS.forEach((key, value) -> event.register(seasonalFoliageColor, value.get(Wood.BlockType.FALLEN_LEAVES).get(), value.get(LEAVES).get()));
        TFCBlocks.WILD_CROPS.forEach((key, value) -> event.register(grassColor, value.get().asItem()));
        event.register(seasonalFoliageColor, TFCBlocks.PINE_KRUMMHOLZ.get().asItem());
        event.register(seasonalFoliageColor, TFCBlocks.DOUGLAS_FIR_KRUMMHOLZ.get().asItem());
        event.register(seasonalFoliageColor, TFCBlocks.WHITE_CEDAR_KRUMMHOLZ.get().asItem());
        event.register(seasonalFoliageColor, TFCBlocks.SPRUCE_KRUMMHOLZ.get().asItem());
        event.register(seasonalFoliageColor, TFCBlocks.ASPEN_KRUMMHOLZ.get().asItem());

        for (Fluid fluid : BuiltInRegistries.FLUID)
        {
            if (Objects.requireNonNull(BuiltInRegistries.FLUID.getKey(fluid)).getNamespace().equals(TerraFirmaCraft.MOD_ID))
            {
                event.register(new DynamicFluidContainerModel.Colors(), fluid.getBucket());
            }
        }

        TFCItems.MOLDS.values().forEach(reg -> event.register(ContainedFluidModel.COLOR, reg.get()));
        event.register(
            ContainedFluidModel.COLOR,
            TFCItems.WOODEN_BUCKET.get(),
            TFCItems.RED_STEEL_BUCKET.get(),
            TFCItems.BLUE_STEEL_BUCKET.get(),
            TFCItems.BELL_MOLD.get(),
            TFCItems.FIRE_INGOT_MOLD.get(),
            TFCItems.JUG.get(),
            TFCItems.SILICA_GLASS_BOTTLE.get(),
            TFCItems.HEMATITIC_GLASS_BOTTLE.get(),
            TFCItems.VOLCANIC_GLASS_BOTTLE.get(),
            TFCItems.OLIVINE_GLASS_BOTTLE.get()
        );
    }

    public static void registerClientReloadListeners(AddClientReloadListenersEvent event)
    {
        // Color maps
        // We maintain a series of color maps independent and beyond the vanilla color maps
        // Sky, Fog, Water and Water Fog color to replace hardcoded per-biome water colors
        // Grass and foliage (which we replace vanilla's anyway, but use our own for better indexing)
        // Foliage winter and fall (for deciduous trees which have leaves which change color during those seasons)
        event.addListener(Helpers.identifier("reload/sky_colors"), new ColorMapReloadListener(TFCColors::setSkyColors, TFCColors.SKY_COLORS_LOCATION));
        event.addListener(Helpers.identifier("reload/fog_colors"), new ColorMapReloadListener(TFCColors::setFogColors, TFCColors.FOG_COLORS_LOCATION));
        event.addListener(Helpers.identifier("reload/water_colors"), new ColorMapReloadListener(TFCColors::setWaterColors, TFCColors.WATER_COLORS_LOCATION));
        event.addListener(Helpers.identifier("reload/water_fog_colors"), new ColorMapReloadListener(TFCColors::setWaterFogColors, TFCColors.WATER_FOG_COLORS_LOCATION));
        event.addListener(Helpers.identifier("reload/grass_colors"), new ColorMapReloadListener(TFCColors::setGrassColors, TFCColors.GRASS_COLORS_LOCATION));
        event.addListener(Helpers.identifier("reload/tall_grass_colors"), new ColorMapReloadListener(TFCColors::setTallGrassColors, TFCColors.TALL_GRASS_COLORS_LOCATION));
        event.addListener(Helpers.identifier("reload/foliage_colors"), new ColorMapReloadListener(TFCColors::setFoliageColors, TFCColors.FOLIAGE_COLORS_LOCATION));
        event.addListener(Helpers.identifier("reload/foliage_summer_colors"), new ColorMapReloadListener(TFCColors::setFoliageSummerColors, TFCColors.FOLIAGE_SUMMER_COLORS_LOCATION));
        event.addListener(Helpers.identifier("reload/foliage_fall_colors"), new ColorMapReloadListener(TFCColors::setFoliageFallColors, TFCColors.FOLIAGE_FALL_COLORS_LOCATION));

        event.addListener(Helpers.identifier("reload/stars"), new StarsReloadListener());
    }

    private static void registerParticleFactories()
    {
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.BUBBLE.holder(), BubbleParticle.Provider::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.BUBBLE_COLUMN_UP.holder(), BubbleColumnUpParticle.Provider::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.BUBBLE_COLUMN_DOWN.holder(), BubbleColumnDownParticle.Provider::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.WATER_FLOW.holder(), WaterFlowParticle.Provider::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.STEAM.holder(), SteamParticle.Provider::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.NITROGEN.holder(), set -> new GlintParticleProvider(set, ChatFormatting.AQUA));
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.PHOSPHORUS.holder(), set -> new GlintParticleProvider(set, ChatFormatting.GOLD));
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.POTASSIUM.holder(), set -> new GlintParticleProvider(set, ChatFormatting.LIGHT_PURPLE));
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.COMPOST_READY.holder(), set -> new GlintParticleProvider(set, ChatFormatting.GRAY));
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.COMPOST_ROTTEN.holder(), set -> new GlintParticleProvider(set, ChatFormatting.DARK_RED));
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.SLEEP.holder(), SleepParticle.Provider::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.LEAF.holder(), set -> new LeafParticle.Provider(set, true));
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.SNOWFLAKE.holder(), FallingLeafParticle.SimpleProvider::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.FLYING_SNOWFLAKE.holder(), WindParticle.Provider::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.WIND.holder(), WindParticle.Provider::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.FALLING_LEAF.holder(), set -> new FallingLeafParticle.Provider(set, true));
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.FEATHER.holder(), set -> new LeafParticle.Provider(set, false));
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.SPARK.holder(), SparkParticle.Provider::new);
        TFCParticles.BUTTERFLIES.values().forEach(fly -> PARTICLE_PROVIDERS.registerSpriteRegistration(fly.holder(), AnimatedParticle.Provider::new));
        TFCParticles.MOTHS.values().forEach(moth -> PARTICLE_PROVIDERS.registerSpriteRegistration(moth.holder(), AnimatedParticle.Provider::new));
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.FLUID_DRIP.holder(), set -> FluidDripParticle.provider(set, FluidDripParticle.FluidHangParticle::new));
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.FLUID_FALL.holder(), set -> FluidDripParticle.provider(set, FluidDripParticle.FluidFallAndLandParticle::new));
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.FLUID_LAND.holder(), set -> FluidDripParticle.provider(set, FluidDripParticle.FluidLandParticle::new));
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.BARREL_DRIP.holder(), set -> FluidDripParticle.provider(set, FluidDripParticle.BarrelDripParticle::new));
        PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.BARREL_SPILL.holder(), set -> FluidDripParticle.provider(set, FluidDripParticle.BarrelSpillParticle::new));

        for (int i = 0; i < 5; i++)
        {
            final int lifetime = i * 80 + 10;
            PARTICLE_PROVIDERS.registerSpriteRegistration(TFCParticles.SMOKES.get(i).holder(), set -> new VariableHeightSmokeParticle.Provider(set, lifetime));
        }
    }

    public static void registerPresetEditors(RegisterEvent event)
    {
        event.register(NeoForgeClientRegistries.Keys.WORLD_PRESET_EDITOR, helper ->
            helper.register(TerraFirmaCraft.PRESET.location(), CreateTFCWorldScreen::new));
    }

    public static void registerExtensions(RegisterClientExtensionsEvent event)
    {
        // Items
        TFCItems.ROCK_TOOLS.values().forEach(map -> registerCustomItemRenderer(event, map.get(RockCategory.ItemType.JAVELIN), JavelinItemRenderer::new));
        TFCItems.METAL_ITEMS.values().forEach(map -> registerCustomItemRenderer(event, map.get(Metal.ItemType.JAVELIN), JavelinItemRenderer::new));
        registerCustomItemRenderer(event, TFCItems.OBSIDIAN_JAVELIN, JavelinItemRenderer::new);
        TFCBlocks.WOODS.values().forEach(map -> registerCustomItemRenderer(event, map.get(CHEST), ChestItemRenderer::new));
        TFCBlocks.WOODS.values().forEach(map -> registerCustomItemRenderer(event, map.get(TRAPPED_CHEST), ChestItemRenderer::new));

        event.registerItem(ItemRendererExtension.cached(PanItemRenderer::new), TFCItems.FILLED_PAN.get());
        event.registerItem(BlowpipeExtension.INSTANCE,
            TFCItems.BLOWPIPE.get(),
            TFCItems.BLOWPIPE_WITH_GLASS.get(),
            TFCItems.CERAMIC_BLOWPIPE.get(),
            TFCItems.CERAMIC_BLOWPIPE_WITH_GLASS.get());

        // Fluids are registered against Fluid directly in 26.4.
        TFCFluids.METALS.forEach((metal, holder) -> registerFluidExtension(event, holder.getSource(),
            new FluidRendererExtension(TFCFluids.ALPHA_MASK | metal.getColor(), MOLTEN_STILL, MOLTEN_FLOW, null, null)));
        TFCFluids.SIMPLE_FLUIDS.forEach((fluid, holder) -> registerFluidExtension(event, holder.getSource(),
            new FluidRendererExtension(fluid.isTransparent() ? TFCFluids.ALPHA_MASK | fluid.getColor() : fluid.getColor(), WATER_STILL, WATER_FLOW, WATER_OVERLAY, UNDERWATER_LOCATION)));
        TFCFluids.COLORED_FLUIDS.forEach((color, holder) -> registerFluidExtension(event, holder.getSource(),
            new FluidRendererExtension(color.getTextureDiffuseColor(), WATER_STILL, WATER_FLOW, WATER_OVERLAY, null)));

        registerFluidExtension(event, TFCFluids.SALT_WATER.getSource(),
            new FluidRendererExtension(TFCFluids.ALPHA_MASK | 0x3F76E4,
                (level, pos) -> level.getBlockTint(pos, TFCColors.SALT_WATER) | TFCFluids.ALPHA_MASK,
                WATER_STILL, WATER_FLOW, WATER_OVERLAY, UNDERWATER_LOCATION));
        registerFluidExtension(event, TFCFluids.SPRING_WATER.getSource(),
            new FluidRendererExtension(TFCFluids.ALPHA_MASK | 0x4ECBD7, WATER_STILL, WATER_FLOW, WATER_OVERLAY, UNDERWATER_LOCATION));
    }

    private static void registerFluidExtension(RegisterClientExtensionsEvent event, Fluid fluid, FluidRendererExtension extension)
    {
        FluidRendererExtension.register(fluid, extension);
        event.registerFluid(extension, fluid);
    }

    public static void registerFluidModels(RegisterFluidModelsEvent event)
    {
        FluidRendererExtension.registerFluidModels(event);
    }

    @SuppressWarnings("unchecked")
    private static <T> void registerCustomItemRenderer(RegisterClientExtensionsEvent event, @Nullable Supplier<? extends ItemLike> item, Function<T, BlockEntityWithoutLevelRenderer> renderer)
    {
        if (item != null) event.registerItem(ItemRendererExtension.cached(() -> renderer.apply((T) item.get().asItem())), item.get().asItem());
    }

    public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event)
    {
        event.register(BuiltinDimensionTypes.OVERWORLD_EFFECTS, LevelRendererExtension.INSTANCE);
    }
}
