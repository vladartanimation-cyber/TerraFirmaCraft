/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import java.util.Map;
import java.util.function.Function;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import org.apache.commons.lang3.mutable.Mutable;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jetbrains.annotations.Nullable;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.client.model.entity.WindmillBladeLatticeModel;
import net.dries007.tfc.client.model.entity.WindmillBladeModel;
import net.dries007.tfc.client.model.entity.WindmillBladeRusticModel;
import net.dries007.tfc.common.blockentities.rotation.WindmillBlockEntity;
import net.dries007.tfc.common.blocks.rotation.WindmillBlock;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.util.Helpers;

public class WindmillBlockEntityRenderer implements BlockEntityRenderer<WindmillBlockEntity, WindmillBlockEntityRenderer.RenderState>
{
    public static final Map<Item, Provider<Function<BlockEntityRendererProvider.Context, WindmillBladeModel>>> BLADE_MODELS = RenderHelpers.mapOf(map -> {
        final Identifier defaultTexture = Helpers.identifier("textures/entity/misc/windmill_blade.png");
        final Function<BlockEntityRendererProvider.Context, WindmillBladeModel> defaultModel = defaultModelFactory();

        TFCItems.WINDMILL_BLADES.forEach((color, item) -> map.accept(item, new Provider<>(defaultTexture, color, defaultModel)));
        map.accept(TFCItems.LATTICE_WINDMILL_BLADE, new Provider<>(
            Helpers.identifier("textures/entity/misc/windmill_blade_lattice.png"),
            DyeColor.WHITE,
            context -> new WindmillBladeLatticeModel(context.bakeLayer(RenderHelpers.layerId("windmill_blade_lattice")))
        ));
        map.accept(TFCItems.RUSTIC_WINDMILL_BLADE, new Provider<>(
            Helpers.identifier("textures/entity/misc/windmill_blade_rustic.png"),
            DyeColor.WHITE,
            context -> new WindmillBladeRusticModel(context.bakeLayer(RenderHelpers.layerId("windmill_blade_rustic")))
        ));
    });

    private static Function<BlockEntityRendererProvider.Context, WindmillBladeModel> defaultModelFactory()
    {
        final Mutable<Pair<BlockEntityRendererProvider.Context, WindmillBladeModel>> cache = new MutableObject<>(null);
        return context -> {
            if (cache.getValue() != null && cache.getValue().getFirst() != context) cache.setValue(null);
            if (cache.getValue() == null) cache.setValue(Pair.of(context, new WindmillBladeModel(context.bakeLayer(RenderHelpers.layerId("windmill_blade")))));
            return cache.getValue().getSecond();
        };
    }

    private final Map<Item, Provider<WindmillBladeModel>> bladeModels;

    public WindmillBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.bladeModels = Helpers.mapValue(BLADE_MODELS, v -> new Provider<>(v.texture, v.color, v.model.apply(context)));
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(WindmillBlockEntity windmill, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderState.extractBase(windmill, state, breakProgress);
        state.visible = false;
        state.axleTexture = null;
        final var blockState = windmill.getBlockState();
        if (!(blockState.getBlock() instanceof WindmillBlock block) || windmill.getLevel() == null)
        {
            return;
        }

        state.visible = true;
        state.axis = blockState.getValue(WindmillBlock.AXIS);
        state.axisX = state.axis == Direction.Axis.X;
        state.bladeCount = blockState.getValue(WindmillBlock.COUNT);
        state.rotationAngle = windmill.getRotationAngle(partialTick);
        state.axleAngle = -state.rotationAngle;
        state.axleTexture = block.getAxleTextureLocation();

        ensureCapacity(state, state.bladeCount);
        state.hasFullIdenticalSet = state.bladeCount == 5;
        WindmillBladeModel firstModel = null;
        final float offsetAngle = Mth.TWO_PI / state.bladeCount;
        for (int i = 0; i < state.bladeCount; i++)
        {
            final ItemStack item = windmill.getInventory().getStackInSlot(i);
            final Provider<WindmillBladeModel> provider = item.isEmpty() ? null : bladeModels.get(item.getItem());
            state.models[i] = provider == null ? null : provider.model;
            state.textures[i] = provider == null ? null : provider.texture;
            state.colors[i] = provider == null ? -1 : provider.color == DyeColor.WHITE ? -1 : MapColor.DYE_TO_DEFAULT_COLOR.pick(provider.color).col;
            state.offsets[i] = offsetAngle * i;

            if (provider == null || (firstModel != null && firstModel != provider.model))
            {
                state.hasFullIdenticalSet = false;
            }
            else if (firstModel == null)
            {
                firstModel = provider.model;
            }
        }
        state.visible = state.visible && state.bladeCount > 0;
    }

    private static void ensureCapacity(RenderState state, int count)
    {
        if (state.models.length != count)
        {
            state.models = new WindmillBladeModel[count];
            state.textures = new Identifier[count];
            state.colors = new int[count];
            state.offsets = new float[count];
        }
    }

    @Override
    public void submit(RenderState state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (!state.visible)
        {
            return;
        }

        if (state.axleTexture != null)
        {
            final TextureAtlasSprite axleSprite = RenderHelpers.blockTexture(state.axleTexture);
            stack.pushPose();
            AxleBlockEntityRenderer.applyRotation(stack, state.axis, state.axleAngle);
            collector.submitCustomGeometry(stack, RenderTypes.cutoutMovingBlock(), (pose, buffer) ->
                RenderHelpers.renderTexturedCuboid(pose, buffer, axleSprite, state.lightCoords, 0,
                    6F / 16F, 6F / 16F, 0F, 10F / 16F, 10F / 16F, 1F, false));
            stack.popPose();
        }

        stack.pushPose();
        if (!state.axisX)
        {
            stack.rotate(Axis.YN.rotationDegrees(90F));
            stack.rotate(Axis.XN.rotationDegrees(90F));
        }
        else
        {
            stack.rotate(Axis.XN.rotationDegrees(90F));
        }
        stack.translate(0.5F, state.axisX ? -2F : -1F, 0.5F);

        for (int i = 0; i < state.bladeCount; i++)
        {
            final WindmillBladeModel model = state.models[i];
            final Identifier texture = state.textures[i];
            if (model == null || texture == null)
            {
                continue;
            }

            stack.pushPose();
            stack.translate(0.0001F * i, 0.0001F * i, 0.0001F * i);
            state.bladeOffsetAngle = state.offsets[i];
            model.setupAnim(state);
            collector.submitModel(model, state, stack, texture, state.lightCoords, 0, state.colors[i]);
            stack.popPose();
        }
        stack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen()
    {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(WindmillBlockEntity blockEntity)
    {
        return AABB.INFINITE;
    }

    public record Provider<T>(Identifier texture, DyeColor color, T model) {}

    public static class RenderState extends BlockEntityRenderState
    {
        public WindmillBladeModel[] models = new WindmillBladeModel[0];
        public Identifier[] textures = new Identifier[0];
        public int[] colors = new int[0];
        public float[] offsets = new float[0];
        @Nullable public Identifier axleTexture;
        public Direction.Axis axis = Direction.Axis.Y;
        public int bladeCount;
        public int colorsUnused;
        public float rotationAngle;
        public float axleAngle;
        public float bladeOffsetAngle;
        public boolean axisX;
        public boolean visible;
        public boolean hasFullIdenticalSet;
    }
}
