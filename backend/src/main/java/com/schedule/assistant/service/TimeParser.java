package com.schedule.assistant.service;

import java.time.LocalTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TimeParser {
    public static LocalTime extractTime(String text) {
        try {
            Pattern p1 = Pattern.compile("(\\d{1,2})[:时点](\\d{1,2})?(?:分)?");
            Matcher m1 = p1.matcher(text);
            if (m1.find()) {
                int hour = Integer.parseInt(m1.group(1));
                int min = m1.group(2) != null ? Integer.parseInt(m1.group(2)) : 0;
                if ((text.contains("下午") || text.contains("晚上") || text.contains("傍晚")) && hour < 12) hour += 12;
                if (text.contains("半")) min = 30;
                return LocalTime.of(Math.min(hour, 23), Math.min(min, 59));
            }
            Pattern p2 = Pattern.compile("(\\d{1,2})(?:点|时)");
            Matcher m2 = p2.matcher(text);
            if (m2.find()) {
                int hour = Integer.parseInt(m2.group(1));
                if ((text.contains("下午") || text.contains("晚上") || text.contains("傍晚")) && hour < 12) hour += 12;
                return LocalTime.of(Math.min(hour, 23), text.contains("半") ? 30 : 0);
            }
        } catch (Exception ignored) {}
        return null;
    }
    public static int extractDuration(String text) {
        try {
            Matcher m = Pattern.compile("(\\d+)\\s*(?:小时|h|个钟)").matcher(text);
            if (m.find()) return Integer.parseInt(m.group(1)) * 60;
            m = Pattern.compile("(\\d+)\\s*(?:分钟|min)").matcher(text);
            if (m.find()) return Integer.parseInt(m.group(1));
        } catch (Exception ignored) {}
        return 60;
    }
}
