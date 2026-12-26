/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.util.calendar;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import net.dries007.tfc.util.Helpers;

import static net.dries007.tfc.TerraFirmaCraft.*;

public class CalendarWorldData extends SavedData
{
    // Identifier.toDebugFileName() keeps the legacy data/tfc_calendar.dat filename.
    public static final SavedDataType<CalendarWorldData> TYPE = new SavedDataType<>(
        Helpers.identifier("calendar"),
        CalendarWorldData::new,
        Calendar.CODEC.fieldOf("calendar")
            .xmap(CalendarWorldData::new, data -> Calendars.SERVER)
            .codec()
    );

    public static CalendarWorldData get(net.minecraft.server.level.ServerLevel level)
    {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    private final Calendar calendar;

    public CalendarWorldData()
    {
        this(new Calendar());
    }

    private CalendarWorldData(Calendar calendar)
    {
        this.calendar = calendar;
    }

    public Calendar getCalendar()
    {
        return calendar;
    }
}
