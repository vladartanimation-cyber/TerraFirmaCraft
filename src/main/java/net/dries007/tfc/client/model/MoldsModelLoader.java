/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model;

import java.io.StringReader;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;

import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.GsonHelper;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;
import net.neoforged.neoforge.client.model.UnbakedModelParser;
import org.joml.Vector3f;

/**
 * Builds the ceramic mold's 14x14 pixel-pattern geometry using the vanilla cuboid-model parser.
 *
 * The generated JSON deliberately retains the original texture slots and other top-level model
 * parameters. Only the custom pattern and loader fields are replaced with standard cuboid elements.
 */
public final class MoldsModelLoader implements UnbakedModelLoader<UnbakedModel>
{
    @Override
    public UnbakedModel read(JsonObject json, JsonDeserializationContext deserializationContext) throws JsonParseException
    {
        final JsonArray pattern = GsonHelper.getAsJsonArray(json, "pattern");
        final int height = pattern.size();
        if (height != 14)
        {
            throw new JsonSyntaxException("Invalid mold pattern: must have 14 rows (has " + height + ")");
        }

        final boolean[][] occupied = new boolean[14][14];
        for (int row = 0; row < 14; row++)
        {
            final String value = GsonHelper.convertToString(pattern.get(row), "pattern[" + row + "]");
            if (value.length() != 14)
            {
                throw new JsonSyntaxException("Invalid mold pattern: must have 14 columns (has " + value.length() + " in row " + row + ")");
            }

            for (int column = 0; column < 14; column++)
            {
                occupied[row][column] = value.charAt(column) != ' ';
            }
        }

        final JsonObject vanillaModel = json.deepCopy();
        vanillaModel.remove("loader");
        vanillaModel.remove("pattern");
        vanillaModel.add("elements", generateElements(occupied));

        return UnbakedModelParser.parse(new StringReader(vanillaModel.toString()));
    }

    private static JsonArray generateElements(boolean[][] pattern)
    {
        final JsonArray elements = new JsonArray();
        for (int row = 0; row < 14; row++)
        {
            final float fromX = row + 1;
            final float toX = row + 2;
            for (int column = 0; column < 14; column++)
            {
                if (!pattern[row][column])
                {
                    continue;
                }

                final Vector3f from = new Vector3f(fromX, 1, column + 1);
                final Vector3f to = new Vector3f(toX, 2, column + 2);
                final JsonObject element = new JsonObject();
                element.add("from", vector(from));
                element.add("to", vector(to));
                element.addProperty("shade", true);

                final JsonObject faces = new JsonObject();
                for (Direction direction : Direction.values())
                {
                    final JsonObject face = new JsonObject();
                    face.add("uv", uvArray(autoRelativeUV(direction, from, to)));
                    face.addProperty("texture", "#0");
                    face.addProperty("tintindex", -1);
                    faces.add(direction.getName(), face);
                }
                element.add("faces", faces);
                elements.add(element);
            }
        }
        return elements;
    }

    private static JsonArray vector(Vector3f vector)
    {
        final JsonArray result = new JsonArray();
        result.add(vector.x);
        result.add(vector.y);
        result.add(vector.z);
        return result;
    }

    private static JsonArray uvArray(float[] uv)
    {
        final JsonArray result = new JsonArray();
        for (float value : uv)
        {
            result.add(value);
        }
        return result;
    }

    private static float[] autoRelativeUV(Direction direction, Vector3f from, Vector3f to)
    {
        return switch (direction)
        {
            case NORTH -> new float[] {16 - to.x, 16 - to.y, 16 - from.x, 16 - from.y};
            case SOUTH -> new float[] {from.x, 16 - to.y, to.x, 16 - from.y};
            case WEST -> new float[] {from.z, 16 - to.y, to.z, 16 - from.y};
            case EAST -> new float[] {16 - to.z, 16 - to.y, 16 - from.z, 16 - from.y};
            case UP -> new float[] {from.x, from.z, to.x, to.z};
            case DOWN -> new float[] {from.x, 16 - to.z, to.x, 16 - from.z};
        };
    }
}
