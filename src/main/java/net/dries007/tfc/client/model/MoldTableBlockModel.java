/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.MapCodec;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.model.data.ModelProperty;

import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.items.TFCItems;

/**
 * Adds the currently installed mold as an additional model part on the mold table.
 */
public final class MoldTableBlockModel extends DelegateBlockStateModel
{
    private static final Map<Identifier, StandaloneModelKey<BlockStateModel>> MOLD_MODEL_KEYS = new HashMap<>();

    private MoldTableBlockStateModel(BlockStateModel delegate)
    {
        super(delegate);
    }

    /**
     * Registers the mold meshes as standalone models. They are looked up by their item registry id
     * when the block entity builds its model data.
     */
    public static void registerStandaloneModels(ModelEvent.RegisterStandalone event)
    {
        TFCItems.MOLDS.values().forEach(itemId -> registerStandaloneModel(event, itemId.get()));
        registerStandaloneModel(event, TFCItems.BELL_MOLD.get());
        registerStandaloneModel(event, TFCItems.FIRE_INGOT_MOLD.get());
    }

    private static void registerStandaloneModel(ModelEvent.RegisterStandalone event, Item item)
    {
        final Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
        final Identifier modelId = Identifier.fromNamespaceAndPath(itemId.getNamespace(), "block/mold/" + itemId.getPath());
        final StandaloneModelKey<BlockStateModel> key = MOLD_MODEL_KEYS.computeIfAbsent(itemId,
            ignored -> new StandaloneModelKey<>(modelId::toString));
        event.register(key, SimpleUnbakedStandaloneModel.blockStateModel(modelId));
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts)
    {
        super.collectParts(level, pos, state, random, parts);

        final MoldModelData moldData = level.getModelData(pos).get(MoldModelData.PROPERTY);
        if (moldData != null && moldData.model() != null)
        {
            moldData.model().collectParts(level, pos, state, random, parts);
        }
    }

    public record MoldModelData(@Nullable BlockStateModel model)
    {
        public static final ModelProperty<MoldModelData> PROPERTY = new ModelProperty<>();
    }

    public static MoldModelData getMoldModelData(ItemStack stack)
    {
        if (!stack.isEmpty())
        {
            final Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
            final StandaloneModelKey<BlockStateModel> key = MOLD_MODEL_KEYS.get(itemId);
            if (key != null)
            {
                final ModelManager modelManager = Minecraft.getInstance().getModelManager();
                return new MoldModelData(modelManager.getStandaloneModel(key));
            }
        }
        return new MoldModelData(null);
    }

    public record Unbaked(SingleVariant.Unbaked model) implements CustomUnbakedBlockStateModel
    {
        public static final MapCodec<Unbaked> CODEC = SingleVariant.Unbaked.MAP_CODEC.xmap(Unbaked::new, Unbaked::model);

        @Override
        public void resolveDependencies(Resolver resolver)
        {
            model.resolveDependencies(resolver);
        }

        @Override
        public BlockStateModel bake(ModelBaker baker)
        {
            return new MoldTableBlockModel(model.bake(baker));
        }

        @Override
        public MapCodec<? extends CustomUnbakedBlockStateModel> codec()
        {
            return CODEC;
        }
    }
}
