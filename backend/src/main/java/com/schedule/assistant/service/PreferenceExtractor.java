package com.schedule.assistant.service;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PreferenceExtractor {

    public static PreferenceResult extract(String text) {
        boolean hasPrefKeyword = text.matches(".*(?:habit|prefer|preference|tendoften).*");
        boolean hasActionKeyword = text.matches(".*(?:arrange|create|set|add|book|set|).*");
        if (!hasPrefKeyword || hasActionKeyword) {
            return new PreferenceResult(false, null, null, null);
        }

        Pattern timeP = Pattern.compile("(?:afternoon|evening|morning|morning|noon).*(?:meetingmeeting|?");
        Matcher tm = timeP.matcher(text);
        if (tm.find()) {
            String period = text.contains("afternoon") ? "afternoon" : text.contains("evening") ? "evening" :
                           text.contains("morning") || text.contains("morning") ? "morning" : "noon";
            String display = text.contains("afternoon") ? "afternoon" : text.contains("evening") ? "evening" :
                            text.contains("morning") || text.contains("morning") ? "morning" : "noon";
            return new PreferenceResult(true, "preferred_time", period,
                "? + display + "meeting? + display + "?);
        }

        if (text.contains("Tencentmeeting") || text.contains("Tencent")) {
            return new PreferenceResult(true, "preferred_tool", "tencent",
                "?);
        }
        if (text.contains("Feishu")) {
            return new PreferenceResult(true, "preferred_tool", "feishu",
                "?);
        }

        Pattern genTime = Pattern.compile("(?:afternoon|evening|morning|morning|noon)");
        Matcher gm = genTime.matcher(text);
        if (gm.find()) {
            String period = text.contains("afternoon") ? "afternoon" : text.contains("evening") ? "evening" :
                           text.contains("morning") || text.contains("morning") ? "morning" : "noon";
            String display = text.contains("afternoon") ? "afternoon" : text.contains("evening") ? "evening" :
                            text.contains("morning") || text.contains("morning") ? "morning" : "noon";
            return new PreferenceResult(true, "preferred_time", period,
                "? + display + "?);
        }

        return new PreferenceResult(false, null, null, null);
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PreferenceResult {
        private boolean found;
        private String key;
        private String value;
        private String displayMessage;
    }
}

