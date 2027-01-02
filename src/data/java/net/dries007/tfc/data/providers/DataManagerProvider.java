/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.data.providers;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

import net.dries007.tfc.TerraFirmaCraft;
import net.dries007.tfc.data.Accessors;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.data.DataManager;

public abstract class DataManagerProvider<T> implements DataProvider, Accessors
{
    private final DataManager<T> manager;
    private final CompletableFuture<HolderLookup.Provider> lookup;
    private final ImmutableMap.Builder<Identifier, T> elements;
    private final PackOutput.PathProvider path;
    protected final CompletableFuture<?> contentDone;
    private HolderGetter<Item> itemLookup;

    protected DataManagerProvider(DataManager<T> manager, PackOutput output, CompletableFuture<HolderLookup.Provider> lookup)
    {
        this.manager = manager;
        this.lookup = lookup;
        this.elements = ImmutableMap.builder();
        this.path = output.createPathProvider(PackOutput.Target.DATA_PACK, TerraFirmaCraft.MOD_ID + "/" + manager.getName());
        this.contentDone = new CompletableFuture<>();
    }

    public void run(HolderLookup.Provider lookup)
    {
        bindItemLookup(lookup);
        addData(lookup);
        manager.bindValues(elements.buildOrThrow());
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output)
    {
        return beforeRun().thenCompose(provider -> {
            bindItemLookup(provider);
            addData(provider);
            final Map<Identifier, T> map = elements.buildOrThrow();
            manager.bindValues(map);
            contentDone.complete(null);
            return CompletableFuture.allOf(map.entrySet()
                .stream()
                .map(e -> DataProvider.saveStable(output, provider, manager.codec(), e.getValue(), path.json(e.getKey())))
                .toArray(CompletableFuture[]::new));
        });
    }

    public CompletableFuture<?> output()
    {
        return contentDone;
    }

    private void bindItemLookup(HolderLookup.Provider provider)
    {
        itemLookup = provider.lookupOrThrow(Registries.ITEM);
    }

    @Override
    public Ingredient ingredientOf(TagKey<Item> tag)
    {
        return Ingredient.of(itemLookup.getOrThrow(tag));
    }

    @Override
    public final String getName()
    {
        return "Data Manager (" + manager.getName() + ")";
    }

    protected final void add(String name, T value)
    {
        add(Helpers.identifier(name.toLowerCase(Locale.ROOT)), value);
    }

    protected final void add(Identifier name, T value)
    {
        elements.put(name, value);
    }

    protected final void add(DataManager.Reference<T> reference, T value)
    {
        elements.put(reference.id(), value);
    }

    protected CompletableFuture<HolderLookup.Provider> beforeRun()
    {
        return lookup;
    }

    protected abstract void addData(HolderLookup.Provider provider);
}
