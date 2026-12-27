/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.joml.Matrix4f;
import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.AbstractFirepitBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.devices.FirepitBlock;
import net.dries007.tfc.util.Helpers;

/**
 * Shared render-state based implementation for firepit, grill and pot block entities.
 */
public class FirepitBlockEntityRenderer<T extends AbstractFirepitBlockEntity<?>> implements BlockEntityRenderer<T, FirepitBlockEntityRenderer.RenderState>
{
    public static final Map<AbstractFirepitBlockEntity.BurnStage, List<Identifier>> BURN_STAGE_MODELS = Helpers.mapOf(AbstractFirepitBlockEntity.BurnStage.class, stage -> {
        final String name = stage.name().toLowerCase(Locale.ROOT);
        return List.of(
            RenderHelpers.modelId("block/firepit_log_1_" + name),
            RenderHelpers.modelId("block/firepit_log_2_" + name),
            RenderHelpers.modelId("block/firepit_log_3_" + name),
            RenderHelpers.modelId("block/firepit_log_4_" + name)
        );
    });

    private static final Map<Identifier, StandaloneModelKey<BlockStateModelPart>> MODEL_KEYS = new HashMap<>();

    protected final ItemModelResolver itemModelResolver;

    public FirepitBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.itemModelResolver = context.itemModelResolver();
    }

    /**
     * Registers and retains the identity keys used to retrieve the log models after model baking.
     */
    public static void registerStandaloneModels(ModelEvent.RegisterStandalone event)
    {
        BURN_STAGE_MODELS.values().forEach(models -> models.forEach(id -> {
            final StandaloneModelKey<BlockStateModelPart> key = MODEL_KEYS.computeIfAbsent(id, modelId -> new StandaloneModelKey<>(modelId::toString));
            event.register(key, SimpleUnbakedStandaloneModel.simpleModelWrapper(id));
        }));
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(T firepit, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(firepit, state, partialTick, cameraPosition, breakProgress);

        state.rotateAxisZ = firepit.getBlockState().getValue(FirepitBlock.AXIS) == Direction.Axis.Z;
        state.stoveOffset = firepit.getBlockState().is(TFCBlocks.STOVE.get()) || firepit.getBlockState().is(TFCBlocks.STOVE_POT.get());

        final var modelManager = Minecraft.getInstance().getModelManager();
        for (int slot = AbstractFirepitBlockEntity.SLOT_FUEL_CONSUME; slot <= AbstractFirepitBlockEntity.SLOT_FUEL_INPUT; slot++)
        {
            final int index = slot - AbstractFirepitBlockEntity.SLOT_FUEL_CONSUME;
            final BlockModelRenderState modelState = state.logModels[index];
            modelState.clear();

            if (!firepit.getInventory().getStackInSlot(slot).isEmpty())
            {
                final Identifier modelId = BURN_STAGE_MODELS.get(firepit.getBurnStage(slot)).get(index);
                final StandaloneModelKey<BlockStateModelPart> key = MODEL_KEYS.get(modelId);
                final BlockStateModelPart modelPart = key == null ? null : modelManager.getStandaloneModel(key);
                if (modelPart != null)
                {
                    modelState.setupModel(new Matrix4f(), false).add(modelPart);
                }
            }
        }

        for (ItemStackRenderState item : state.additionalItems)
        {
            item.clear();
        }
        extractAdditional(firepit, state);
    }

    /**
     * Subclasses can extract their own item or fluid contents into the shared render state.
     */
    protected void extractAdditional(T firepit, RenderState state)
    {
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        for (BlockModelRenderState modelState : state.logModels)
        {
            if (!modelState.isEmpty())
            {
                poseStack.pushPose();
                if (state.rotateAxisZ)
                {
                    poseStack.translate(0.5f, 0.5f, 0.5f);
                    poseStack.mulPose(Axis.YP.rotationDegrees(90f));
                    poseStack.translate(-0.5f, -0.5f, -0.5f);
                }
                if (state.stoveOffset)
                {
                    poseStack.translate(0, 0.1875d, 0);
                }

                modelState.submitMultiLayer(poseStack, collector, state.lightCoords, 0, 0);
                poseStack.popPose();
            }
        }

        submitAdditional(state, poseStack, collector);
    }

    /**
     * Subclasses can submit additional geometry using only the captured render state.
     */
    protected void submitAdditional(RenderState state, PoseStack poseStack, SubmitNodeCollector collector)
    {
    }

    @Override
    public boolean shouldRenderOffScreen()
    {
        return true;
    }

    public static class RenderState extends BlockEntityRenderState
    {
        public final BlockModelRenderState[] logModels = createLogModels();
        public final ItemStackRenderState[] additionalItems = createItemStates();
        public boolean rotateAxisZ;
        public boolean stoveOffset;
        public boolean potOnStove;
        public Direction potFacing = Direction.NORTH;

        // Shared optional fill state for the pot renderer.
        @Nullable public Identifier fillTexture;
        public boolean hasFill;
        public boolean fillIsFluid;
        public int fillColor = 0xFFFFFFFF;
        public float fillHeight;

        private static BlockModelRenderState[] createLogModels()
        {
            final BlockModelRenderState[] states = new BlockModelRenderState[4];
            for (int i = 0; i < states.length; i++)
            {
                states[i] = new BlockModelRenderState();
            }
            return states;
        }

        private static ItemStackRenderState[] createItemStates()
        {
            final ItemStackRenderState[] states = new ItemStackRenderState[9];
            for (int i = 0; i < states.length; i++)
            {
                states[i] = new ItemStackRenderState();
            }
            return states;
        }
    }
}
