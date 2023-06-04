package edu.wgu.d387_sample_code.convertor;

import edu.wgu.d387_sample_code.util.TimeConverter;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class PresentationTime {

        public static String displayPresentationTime(LocalDateTime presentationTime, ZoneId originalTimeZone) {
            String etTime = TimeConverter.convertTimeZone(presentationTime, originalTimeZone, ZoneId.of("America/New_York"));
            String mtTime = TimeConverter.convertTimeZone(presentationTime, originalTimeZone, ZoneId.of("America/Denver"));
            String utcTime = TimeConverter.convertTimeZone(presentationTime, originalTimeZone, ZoneId.of("UTC"));

            return "Online live presentation at Landon Hotel will be held at:\n" +
                    "Eastern Time (ET): " + etTime + "\n" +
                    "Mountain Time (MT): " + mtTime + "\n" +
                    "Coordinated Universal Time (UTC): " + utcTime;
        }
    }
