/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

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
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.PlacedItemBlockEntity;
import net.dries007.tfc.common.items.JavelinItem;
import net.dries007.tfc.common.items.TFCItems;

public class PlacedItemBlockEntityRenderer<T extends PlacedItemBlockEntity> implements BlockEntityRenderer<T, PlacedItemBlockEntityRenderer.RenderState>
{
    /**
     * Custom block models, on a per-item basis, when rendered in a placed item.
     */
    public static final Map<Item, Provider> MODELS = RenderHelpers.mapOf(map -> {
        map.accept(TFCItems.WROUGHT_IRON_GRILL, cutout("block/firepit_grill"));
        map.accept(TFCItems.POT, cutout("block/firepit_pot_placed"));
        map.accept(TFCItems.UNFIRED_POT, cutout("block/firepit_pot_placed_unfired"));
        map.accept(TFCItems.JUG, cutout("block/ceramic/jug"));
        map.accept(TFCItems.UNFIRED_JUG, cutout("block/ceramic/unfired_jug"));
        map.accept(TFCItems.VESSEL, cutout("block/ceramic/small_vessel"));
        map.accept(TFCItems.UNFIRED_VESSEL, cutout("block/ceramic/small_vessel_unfired"));
        TFCItems.GLAZED_VESSELS.forEach((color, item) -> map.accept(item, cutout("block/ceramic/small_vessel/" + color.getSerializedName() + "/small_vessel")));
        TFCItems.UNFIRED_GLAZED_VESSELS.forEach((color, item) -> map.accept(item, cutout("block/ceramic/small_vessel/" + color.getSerializedName() + "/small_vessel_unfired")));
        map.accept(TFCItems.EMPTY_JAR, translucent("block/jar/empty"));
        map.accept(TFCItems.EMPTY_JAR_WITH_LID, translucent("block/jar"));
        TFCItems.FRUIT_PRESERVES.forEach((fruit, item) -> map.accept(item, translucent("block/jar/" + fruit.getSerializedName())));
        TFCItems.UNSEALED_FRUIT_PRESERVES.forEach((fruit, item) -> map.accept(item, translucent("block/jar/" + fruit.getSerializedName() + "_unsealed")));
    });

    private final ItemModelResolver itemModelResolver;

    public PlacedItemBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.itemModelResolver = context.itemModelResolver();
    }

    private static Provider translucent(String model)
    {
        return provider(model, RenderTypes.translucentMovingBlock());
    }

    private static Provider cutout(String model)
    {
        return provider(model, RenderTypes.cutoutMovingBlock());
    }

    private static Provider provider(String path, RenderType renderType)
    {
        final Identifier model = RenderHelpers.modelId(path);
        return new Provider(model, renderType, new StandaloneModelKey<>(model::toString));
    }

    public static void registerStandaloneModels(ModelEvent.RegisterStandalone event)
    {
        MODELS.values().forEach(provider ->
            event.register(provider.key(), SimpleUnbakedStandaloneModel.simpleModelWrapper(provider.model()))
        );
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(T placedItem, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderState.extractBase(placedItem, state, breakProgress);

        state.large = placedItem.holdingLargeItem();
        state.inventorySize = placedItem.getInventory().getSlots();
        final ModelManager modelManager = Minecraft.getInstance().getModelManager();
        final BlockPos blockPos = placedItem.getBlockPos();
        state.heightAdjust = (blockPos.getX() % 2 == 0 ? -0.001f : 0f) + (blockPos.getZ() % 2 == 0 ? -0.002f : 0f);

        for (int slot = 0; slot < state.items.length; slot++)
        {
            final ItemStackRenderState itemState = state.items[slot];
            final BlockModelRenderState blockModelState = state.blockModels[slot];
            itemState.clear();
            blockModelState.clear();
            state.customModel[slot] = false;
            state.renderAsBlock[slot] = false;
            state.rotations[slot] = 0f;

            if (slot >= state.inventorySize || (state.large && slot != PlacedItemBlockEntity.SLOT_LARGE_ITEM))
            {
                continue;
            }

            final ItemStack stack = placedItem.getInventory().getStackInSlot(slot);
            if (stack.isEmpty())
            {
                continue;
            }

            state.rotations[slot] = placedItem.getRotations(slot);
            final Provider custom = MODELS.get(stack.getItem());
            if (custom != null)
            {
                final BlockStateModelPart modelPart = modelManager.getStandaloneModel(custom.key());
                blockModelState.setupModel(new Matrix4f(), custom.renderType() == RenderTypes.translucentMovingBlock()).add(modelPart);
                state.customModel[slot] = true;
            }
            else
            {
                itemModelResolver.updateForTopItem(itemState, stack, ItemDisplayContext.FIXED, placedItem.getLevel(), null, 0);
                if (!itemState.isEmpty())
                {
                    final AABB bounds = itemState.getModelBoundingBox();
                    final boolean hasDepth = bounds.maxZ - bounds.minZ > 0.125f;
                    final Item item = stack.getItem();
                    state.renderAsBlock[slot] = hasDepth && !(item instanceof TridentItem || item instanceof JavelinItem || item instanceof ShieldItem);
                }
            }
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, net.minecraft.client.renderer.state.level.CameraRenderState camera)
    {
        for (int slot = 0; slot < state.items.length; slot++)
        {
            final boolean custom = state.customModel[slot];
            final ItemStackRenderState item = state.items[slot];
            final BlockModelRenderState blockModel = state.blockModels[slot];
            if (!custom && item.isEmpty() || custom && blockModel.isEmpty())
            {
                continue;
            }

            final boolean large = state.large;
            final int slotX = slot % 2 == 0 ? 1 : 0;
            final int slotZ = slot < 2 ? 1 : 0;

            poseStack.pushPose();
            if (custom)
            {
                if (!large)
                {
                    poseStack.translate(slotX * 0.5, 0, slotZ * 0.5);
                }
                poseStack.translate(0, -0.0001, 0);
                blockModel.submitMultiLayer(poseStack, collector, state.lightCoords, 0, 0);
            }
            else
            {
                final boolean renderAsBlock = state.renderAsBlock[slot];
                if (large)
                {
                    poseStack.translate(0.5, renderAsBlock ? 0.25 : 0.03125, 0.5);
                    poseStack.translate(0, state.heightAdjust, 0);
                }
                else
                {
                    poseStack.translate(0.25 + slotX * 0.5, renderAsBlock ? 0.125 : 0.03125, 0.25 + slotZ * 0.5);
                    poseStack.scale(0.5f, 0.5f, 0.5f);
                    poseStack.translate(0, slot * -0.0001f, 0);
                }

                if (renderAsBlock)
                {
                    poseStack.rotate(Axis.YP.rotationDegrees(state.rotations[slot]));
                }
                else
                {
                    poseStack.rotate(Axis.XP.rotationDegrees(90f));
                    poseStack.rotate(Axis.ZP.rotationDegrees(state.rotations[slot]));
                }

                item.submit(poseStack, collector, state.lightCoords, 0, 0);
            }
            poseStack.popPose();
        }
    }

    @Override
    public int getViewDistance()
    {
        return 24;
    }

    public record Provider(Identifier model, RenderType renderType, StandaloneModelKey<BlockStateModelPart> key) {}

    public static class RenderState extends BlockEntityRenderState
    {
        public boolean shouldRender = true;
        private final ItemStackRenderState[] items = createItemStates();
        private final BlockModelRenderState[] blockModels = createBlockModelStates();
        private final boolean[] customModel = new boolean[4];
        private final boolean[] renderAsBlock = new boolean[4];
        private final float[] rotations = new float[4];
        private int inventorySize;
        private boolean large;
        private float heightAdjust;

        private static ItemStackRenderState[] createItemStates()
        {
            final ItemStackRenderState[] states = new ItemStackRenderState[4];
            for (int i = 0; i < states.length; i++)
            {
                states[i] = new ItemStackRenderState();
            }
            return states;
        }

        private static BlockModelRenderState[] createBlockModelStates()
        {
            final BlockModelRenderState[] states = new BlockModelRenderState[4];
            for (int i = 0; i < states.length; i++)
            {
                states[i] = new BlockModelRenderState();
            }
            return states;
        }
    }
}
