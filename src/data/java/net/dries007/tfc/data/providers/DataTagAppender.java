/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.data.providers;

import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagKey;

/**
 * Compatibility adapter for the 26.4 TagAppender interface. It centralizes the
 * builder delegation while allowing the providers to keep their domain helpers.
 */
abstract class DataTagAppender<T> implements TagAppender<T>
{
    private final TagAppender<T> delegate;

    protected DataTagAppender(TagBuilder builder)
    {
        this.delegate = TagAppender.forBuilder(builder);
    }

    @Override
    public TagAppender<T> add(ResourceKey<T> element)
    {
        delegate.add(element);
        return this;
    }

    @Override
    public TagAppender<T> addOptional(ResourceKey<T> element)
    {
        delegate.addOptional(element);
        return this;
    }

    @Override
    public TagAppender<T> addOptionalTag(TagKey<T> tag)
    {
        delegate.addOptionalTag(tag);
        return this;
    }

    @Override
    public TagAppender<T> addTag(TagKey<T> tag)
    {
        delegate.addTag(tag);
        return this;
    }

    @Override
    public TagAppender<T> add(TagEntry entry)
    {
        delegate.add(entry);
        return this;
    }

    @Override
    public TagAppender<T> remove(ResourceKey<T> element)
    {
        delegate.remove(element);
        return this;
    }

    @Override
    public TagAppender<T> remove(TagKey<T> tag)
    {
        delegate.remove(tag);
        return this;
    }

    @Override
    public TagAppender<T> replace(boolean value)
    {
        delegate.replace(value);
        return this;
    }
}
