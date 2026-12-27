/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import java.util.Map;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.BowlBlockEntity;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.util.Helpers;

public class BowlBlockEntityRenderer implements BlockEntityRenderer<BowlBlockEntity, BowlBlockEntityRenderer.RenderState>
{
    private static final Identifier FALLBACK = Helpers.identifier("block/powder/salt");
    private static final Map<Item, Identifier> TEXTURES = RenderHelpers.mapOf(map -> {
        TFCItems.POWDERS.forEach((type, item) -> map.accept(item, item.getId().withPrefix("block/")));
        TFCItems.ORE_POWDERS.forEach((type, item) -> map.accept(item, item.getId().withPrefix("block/")));
        map.accept(() -> Items.REDSTONE, Helpers.identifier("block/powder/redstone"));
        map.accept(() -> Items.GLOWSTONE_DUST, Helpers.identifier("block/powder/glowstone"));
        map.accept(() -> Items.BLAZE_POWDER, Helpers.identifier("block/powder/blaze_powder"));
        map.accept(() -> Items.GUNPOWDER, Helpers.identifier("block/powder/gunpowder"));
    });

    /**
     * Associates an item with a texture in bowl blocks.
     * <p>
     * This function is safe to call during parallel mod loading, though care must be taken to so only on the client.
     */
    public static synchronized void addPowderTexture(Item item, Identifier texLoc)
    {
        TEXTURES.put(item, texLoc);
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(BowlBlockEntity bowl, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(bowl, state, partialTick, cameraPosition, breakProgress);
        final ItemStack item = bowl.getInventory().getStackInSlot(0);
        state.visible = !item.isEmpty();
        if (state.visible)
        {
            state.texture = TEXTURES.getOrDefault(item.getItem(), FALLBACK);
            state.height = Mth.map(item.getCount(), 0, BowlBlockEntity.MAX_POWDER, 0.5f, 2f) / 16f;
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, net.minecraft.client.renderer.state.level.CameraRenderState camera)
    {
        if (!state.visible || state.texture == null)
        {
            return;
        }

        final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(state.texture);
        collector.submitCustomGeometry(poseStack, RenderType.solid(), (pose, buffer) -> {
            buffer.addVertex(pose, 4f / 16, state.height, 4f / 16).setColor(0xFFFFFF).setUv(sprite.getU(4f / 16), sprite.getV(4f / 16)).setOverlay(0).setLight(state.lightCoords).setNormal(pose, 0, 1, 0);
            buffer.addVertex(pose, 4f / 16, state.height, 12f / 16).setColor(0xFFFFFF).setUv(sprite.getU(4f / 16), sprite.getV(12f / 16)).setOverlay(0).setLight(state.lightCoords).setNormal(pose, 0, 1, 0);
            buffer.addVertex(pose, 12f / 16, state.height, 12f / 16).setColor(0xFFFFFF).setUv(sprite.getU(12f / 16), sprite.getV(12f / 16)).setOverlay(0).setLight(state.lightCoords).setNormal(pose, 0, 1, 0);
            buffer.addVertex(pose, 12f / 16, state.height, 4f / 16).setColor(0xFFFFFF).setUv(sprite.getU(12f / 16), sprite.getV(4f / 16)).setOverlay(0).setLight(state.lightCoords).setNormal(pose, 0, 1, 0);
        });
    }

    public static class RenderState extends BlockEntityRenderState
    {
        @Nullable
        public Identifier texture;
        public float height;
        public boolean visible;
    }
}
