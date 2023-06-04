package edu.wgu.d387_sample_code.util;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class TimeConverter {

    private static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

    public static String convertTimeZone(LocalDateTime time, ZoneId originalZoneId, ZoneId targetZoneId) {
        ZonedDateTime originalDateTime = time.atZone(originalZoneId);
        ZonedDateTime targetDateTime = originalDateTime.withZoneSameInstant(targetZoneId);
        return targetDateTime.format(formatter);
    }
}