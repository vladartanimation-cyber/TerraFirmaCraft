/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.entity;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.client.model.entity.JavelinModel;
import net.dries007.tfc.common.blocks.rock.RockCategory;
import net.dries007.tfc.common.entities.misc.ThrownJavelin;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.Metal;

public class ThrownJavelinRenderer extends EntityRenderer<ThrownJavelin, ThrownJavelinRenderer.RenderState>
{
    public static final Identifier DEFAULT_TEXTURE = Helpers.identifier("textures/entity/projectiles/stone_javelin.png");
    public static final Map<Item, Identifier> JAVELIN_TEXTURES = createJavelinTextures();

    private final JavelinModel model;

    public ThrownJavelinRenderer(EntityRendererProvider.Context context)
    {
        super(context);
        this.model = new JavelinModel(context.bakeLayer(RenderHelpers.layerId("javelin")));
    }

    private static Map<Item, Identifier> createJavelinTextures()
    {
        final Map<Item, Identifier> textures = new HashMap<>();
        TFCItems.ROCK_TOOLS.forEach((rock, items) ->
            textures.put(items.get(RockCategory.ItemType.JAVELIN).get(), DEFAULT_TEXTURE)
        );
        textures.put(TFCItems.OBSIDIAN_JAVELIN.get(), Helpers.identifier("textures/entity/projectiles/obsidian_javelin.png"));
        TFCItems.METAL_ITEMS.forEach((metal, items) -> {
            final var javelin = items.get(Metal.ItemType.JAVELIN);
            if (javelin != null)
            {
                textures.put(javelin.get(), Helpers.identifier("textures/entity/projectiles/" + metal.getSerializedName() + "_javelin.png"));
            }
        });
        return Map.copyOf(textures);
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(ThrownJavelin javelin, RenderState state, float partialTick)
    {
        super.extractRenderState(javelin, state, partialTick);

        state.yaw = Mth.lerp(partialTick, javelin.yRotO, javelin.getYRot()) - 90.0F;
        state.pitch = Mth.lerp(partialTick, javelin.xRotO, javelin.getXRot()) + 90.0F;
        state.texture = JAVELIN_TEXTURES.getOrDefault(javelin.getItem().getItem(), DEFAULT_TEXTURE);
        state.glowing = javelin.isEnchantGlowing();
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(state.yaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees(state.pitch));

        model.setupAnim(state);
        collector.submitModel(model, state, poseStack, model.renderType(state.texture), state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        if (state.glowing)
        {
            collector.submitModel(model, state, poseStack, RenderTypes.entitySolidGlint(state.texture), state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        }

        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    public static class RenderState extends net.minecraft.client.renderer.entity.state.EntityRenderState
    {
        public Identifier texture = DEFAULT_TEXTURE;
        public float yaw;
        public float pitch;
        public boolean glowing;
    }
}
