package com.schedule.assistant.service;

import com.schedule.assistant.entity.ChatHistory;
import com.schedule.assistant.entity.UserPreference;
import com.schedule.assistant.mapper.ChatHistoryMapper;
import com.schedule.assistant.mapper.UserPreferenceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemoryService {

    private final ChatHistoryMapper chatHistoryMapper;
    private final UserPreferenceMapper userPreferenceMapper;

    public String buildContext(Long userId) {
        StringBuilder ctx = new StringBuilder();

        List<UserPreference> prefs = userPreferenceMapper.selectByUserId(userId);
        if (!prefs.isEmpty()) {
            ctx.append("User preferences:n");
            for (UserPreference p : prefs) {
                ctx.append("- ").append(p.getPreferenceKey()).append(": ").append(p.getPreferenceValue()).append("\n");
            }
            ctx.append("\n");
        }

        List<ChatHistory> recent = chatHistoryMapper.selectRecentByUserId(userId);
        if (!recent.isEmpty()) {
            ctx.append("\n");
            for (ChatHistory ch : recent) {
                ctx.append(ch.getRole()).append(": ").append(ch.getContent()).append("\n");
            }
        }

        String result = ctx.toString().trim();
        log.debug("? userId={}, length={}", userId, result.length());
        return result;
    }

    @Transactional
    public void saveChat(Long userId, String userMsg, String aiMsg) {
        ChatHistory userChat = new ChatHistory();
        userChat.setUserId(userId);
        userChat.setRole("user");
        userChat.setContent(userMsg);
        userChat.setCreatedAt(LocalDateTime.now());
        chatHistoryMapper.insert(userChat);

        ChatHistory aiChat = new ChatHistory();
        aiChat.setUserId(userId);
        aiChat.setRole("assistant");
        aiChat.setContent(aiMsg);
        aiChat.setCreatedAt(LocalDateTime.now());
        chatHistoryMapper.insert(aiChat);

        log.debug("? userId={}", userId);
    }

    public void extractAndSavePreferences(Long userId, String content) {
        Pattern p1 = Pattern.compile("(?:|||?.*?(\\d+)[]");
        Matcher m1 = p1.matcher(content);
        while (m1.find()) {
            savePreference(userId, "preferred_time", m1.group(1) + ":00");
        }

        Pattern p2 = Pattern.compile("(\\d+)[].*(?:|?");
        Matcher m2 = p2.matcher(content);
        while (m2.find()) {
            savePreference(userId, "meeting_time", m2.group(1) + ":00");
        }
    }

    public void savePreference(Long userId, String key, String value) {
        UserPreference existing = userPreferenceMapper.selectByKey(userId, key);
        if (existing != null) {
            existing.setPreferenceValue(value);
            userPreferenceMapper.updateById(existing);
        } else {
            UserPreference pref = new UserPreference();
            pref.setUserId(userId);
            pref.setPreferenceKey(key);
            pref.setPreferenceValue(value);
            userPreferenceMapper.insert(pref);
        }
        log.debug("? key={}, value={}", key, value);
    }

    public String searchHistory(Long userId, String keyword) {
        List<ChatHistory> results = chatHistoryMapper.searchByKeyword(userId, keyword);
        if (results.isEmpty()) return null;
        StringBuilder sb = new StringBuilder("Found history records:n");
        for (ChatHistory ch : results) {
            sb.append(ch.getRole()).append(": ").append(ch.getContent()).append("\n");
        }
        return sb.toString();
    }

    public String buildContextWithHistorySearch(Long userId, String userMessage) {
        String context = buildContext(userId);
        if (userMessage.matches(".*(?:|||||).*")) {
            String history = searchHistory(userId, userMessage);
            if (history != null) {
                context = (context.isEmpty() ? "" : context + "\n\n") + "n" + history;
            }
        }
        // ?        if (userMessage.matches(".*(?:||||).*")) {
            String lastSuggestion = getLastAISuggestion(userId);
            if (lastSuggestion != null) {
                context = (context.isEmpty() ? "" : context + "\\n\\n") +
                        "\n" + lastSuggestion +
                        "\\n?;
            }
        }
        return context;
    }

    public String getLastAISuggestion(Long userId) {
        java.util.List<ChatHistory> recent = chatHistoryMapper.selectRecentByUserId(userId);
        for (ChatHistory ch : recent) {
            if ("assistant".equals(ch.getRole())) {
                String c = ch.getContent();
                if (c.contains("?) || c.contains("?) || c.contains("")) {
                    return c;
                }
            }
        }
        return null;
    }
}
