package com.gms.backend.hr.attendance.entity;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FlexibleLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {
    
    @Override
    public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getValueAsString();
        if (value == null || value.trim().isEmpty() || "--".equals(value)) {
            return null;
        }
        try {
            String trimmed = value.trim();
            String uppercase = trimmed.toUpperCase();

            // 1. Handle AM/PM format (e.g., "09:01 AM", "9:01 AM", "12:00 PM")
            if (uppercase.contains("AM") || uppercase.contains("PM")) {
                String timePart = uppercase.replaceAll("\\s*(AM|PM)", "").trim();
                String ampmPart = uppercase.contains("PM") ? "PM" : "AM";
                
                if (timePart.matches("^\\d:\\d{2}$")) {
                    timePart = "0" + timePart;
                }
                
                LocalTime time;
                if (timePart.length() == 5) {
                    time = LocalTime.parse(timePart + " " + ampmPart, DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH));
                } else {
                    time = LocalTime.parse(timePart + " " + ampmPart, DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH));
                }
                return LocalDateTime.of(LocalDate.now(), time);
            }

            // 2. Full ISO datetime with 'T' (e.g. 2026-06-30T09:00:00)
            if (trimmed.contains("T")) {
                return LocalDateTime.parse(trimmed);
            }
            // 3. Space separated datetime (e.g. 2026-06-30 09:00:00)
            if (trimmed.contains(" ")) {
                return LocalDateTime.parse(trimmed, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            }
            // 4. Just a date (e.g. 2026-06-30)
            if (trimmed.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
                return LocalDate.parse(trimmed).atStartOfDay();
            }
            // 5. Just a time (e.g. 09:00 or 9:00 or 09:00:00)
            if (trimmed.matches("^\\d{1,2}:\\d{2}$") || trimmed.matches("^\\d{1,2}:\\d{2}:\\d{2}$")) {
                String timeStr = trimmed;
                if (timeStr.matches("^\\d:\\d{2}$")) {
                    timeStr = "0" + timeStr;
                }
                if (timeStr.length() == 5) {
                    timeStr += ":00";
                }
                LocalTime time = LocalTime.parse(timeStr);
                return LocalDateTime.of(LocalDate.now(), time);
            }
            return LocalDateTime.parse(trimmed);
        } catch (Exception e) {
            return null;
        }
    }
}
