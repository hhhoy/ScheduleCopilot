package com.schedule.assistant.service;

import com.schedule.assistant.dto.AiSuggestRequestDTO;
import com.schedule.assistant.dto.AiSuggestResponseDTO;
import com.schedule.assistant.entity.ScheduleEvent;
import com.schedule.assistant.mapper.ScheduleEventMapper;
import com.schedule.assistant.mapper.AiAnalysisRecordMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiAnalysisService {

    private final ScheduleEventMapper eventMapper;
    private final AiAnalysisRecordMapper aiAnalysisRecordMapper;
    private final MemoryService memoryService;
    private final ScheduleMemoryService scheduleMemoryService;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${qwen.api-key}")
    private String apiKey;

    @Value("${qwen.model:qwen-turbo}")
    private String model;

    @Value("${qwen.url}")
    private String apiUrl;

    private final Map<Long, SessionContext> sessionStore = new ConcurrentHashMap<>();

    @Data
    public static class SessionContext {
        private List<ScheduleEvent> lastQueriedEvents;
        private ScheduleEvent lastCreatedEvent;
    }

    // ====================  ====================

    public AiSuggestResponseDTO generateScheduleSuggestion(Long userId, AiSuggestRequestDTO request) {
        String userText = request.getUserIntent();
        log.info("AI: userId={}, text={}", userId, userText);
        @SuppressWarnings("unchecked")
        Map<String, Object> parsed = parseUserIntent(userText);
        String intent = (String) parsed.get("intent");
        Map<String, Object> params = (Map<String, Object>) parsed.getOrDefault("params", new HashMap<>());
        AiSuggestResponseDTO response = dispatchIntent(userId, intent, params);
        memoryService.saveChat(userId, userText,
                response.getSuggestedTitle() + " - " + response.getReason());
        if (response.getSuggestedDate() != null) {
            scheduleMemoryService.storeLastSuggestion(userId,
                    new ScheduleMemoryService.ScheduleMemory(null,
                            response.getSuggestedDate(), response.getSuggestedStartTime(),
                            response.getSuggestedEndTime(), response.getSuggestedTitle(),
                            null, null));
        }
        return response;
    }

    // ==================== LLM  ====================

    @SuppressWarnings("unchecked")
    public Map<String, Object> parseUserIntent(String userText) {
        if (userText == null || userText.isBlank()) {
            return Map.of("intent", "ASK", "params", Map.of("question", "Please describe your needs?));
        }
        try {
            String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss EEEE"));
            String prompt = buildSystemPrompt(now);
            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            Map<String, Object> input = new HashMap<>();
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", prompt));
            messages.add(Map.of("role", "user", "content", userText));
            input.put("messages", messages);
            body.put("input", input);
            body.put("parameters", Map.of("result_format", "message"));
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<Map<String, Object>> resp = restTemplate.exchange(
                    apiUrl, HttpMethod.POST, entity,
                    new org.springframework.core.ParameterizedTypeReference<Map<String, Object>>() {});
            Map<String, Object> respBody = resp.getBody();
            if (respBody == null || !respBody.containsKey("output")) {
                return Map.of("intent", "ASK", "params", Map.of("question", "System busy"));
            }
            Map<String, Object> output = (Map<String, Object>) respBody.get("output");
            List<Map<String, Object>> choices = (List<Map<String, Object>>) output.get("choices");
            if (choices == null || choices.isEmpty()) {
                return Map.of("intent", "ASK", "params", Map.of("question", "Please describe your needs in more detail?));
            }
            String raw = (String) ((Map<String, Object>) choices.get(0).get("message")).get("content");
            Map<String, Object> result;
            try {
                result = objectMapper.readValue(raw, Map.class);
            } catch (Exception e) {
                int s = raw.indexOf("{");
                int e2 = raw.lastIndexOf("}");
                if (s >= 0 && e2 > s) {
                    result = objectMapper.readValue(raw.substring(s, e2 + 1), Map.class);
                } else {
                    return Map.of("intent", "ASK", "params", Map.of("question", "Please describe your needs in more detail?));
                }
            }
            String intent = (String) result.getOrDefault("intent", "ASK");
            Map<String, Object> params = (Map<String, Object>) result.getOrDefault("params", new HashMap<>());
            log.info("LLM: intent={}, params={}", intent, params);
            return Map.of("intent", intent, "params", params);
        } catch (Exception e) {
            log.error("LLM: {}", e.getMessage());
            return Map.of("intent", "ASK", "params", Map.of("question", "System busy"));
        }
    }

    // ==================== System Prompt ====================

    private String buildSystemPrompt(String now) {
        StringBuilder sb = new StringBuilder();
        sb.append("").append(now).append("\n\n");
        sb.append("JSONn");
        sb.append("{\"intent\":\"CREATE|UPDATE|DELETE|QUERY|ASK\",\"params\":{...},\"reason\":\"...\"}\n\n");
        sb.append("##\n");
        sb.append("1. CREATE - arams: title, date(YYYY-MM-DD), start_time(HH:mm), end_time, event_type, priority\n");
        sb.append("2. UPDATE - arams: target_event_id, keyword, date, start_time, new_title, new_date, new_start_time, new_end_time\n");
        sb.append("3. DELETE - arams: target_event_id, keyword, date, start_time, event_type\n");
        sb.append("4. QUERY - arams: date_range(today/tomorrow/this_week/next_week/this_month), keyword\n");
        sb.append("5. ASK - arams: question\n\n");
        sb.append("##\n");
        sb.append("- ?/ > CREATE\n");
        sb.append("- ?/?/ > UPDATE\n");
        sb.append("- ?// > DELETE\n");
        sb.append("- ?// > QUERY\n");
        sb.append("- ").append(now).append("\n");
        sb.append("- UPDATEn");
        sb.append("- \"\"?8:00?3:59start_time?0:00\n");
        sb.append("- UPDATE ?DELETE  keyword + date \n");
        return sb.toString();
    }

    // ====================  ====================

    public AiSuggestResponseDTO dispatchIntent(Long userId, String intent, Map<String, Object> params) {
        AiSuggestResponseDTO resp;
        switch (intent) {
            case "CREATE": resp = executeCreate(userId, params); break;
            case "UPDATE": resp = executeUpdate(userId, params); break;
            case "DELETE": resp = executeDelete(userId, params); break;
            case "QUERY":  resp = executeQuery(userId, params); break;
            default:
                String q = (String) params.getOrDefault("question", "Please describe your needs?);
                resp = new AiSuggestResponseDTO();
                resp.setIntent("ASK");
                resp.setSuggestedTitle("?);
                resp.setReason(q);
                break;
        }
        return resp;
    }

    // ====================  ====================

    @SuppressWarnings("unchecked")
    private ScheduleEvent findTargetEvent(Long userId, Map<String, Object> params) {
        String targetIdStr = getArgAsString(params, "target_event_id", null);
        if (targetIdStr != null) {
            try {
                Long id = Long.parseLong(targetIdStr);
                ScheduleEvent e = eventMapper.selectById(id);
                if (e != null && e.getUserId().equals(userId)) return e;
            } catch (NumberFormatException ex) { log.warn("ID: {}", targetIdStr); }
        }
        String kw = getArgAsString(params, "keyword", null);
        String locDate = getArgAsString(params, "date", null);
        String locTime = getArgAsString(params, "start_time", null);
        String locType = getArgAsString(params, "event_type", null);
        if (kw != null || locDate != null || locTime != null || locType != null) {
            var wrapper = com.baomidou.mybatisplus.core.toolkit.Wrappers.<ScheduleEvent>lambdaQuery()
                    .eq(ScheduleEvent::getUserId, userId);
            if (locDate != null) try { wrapper.eq(ScheduleEvent::getEventDate, LocalDate.parse(locDate)); } catch (Exception e) {}
            if (locTime != null) try { wrapper.eq(ScheduleEvent::getStartTime, LocalTime.parse(locTime)); } catch (Exception e) {}
            if (kw != null) wrapper.like(ScheduleEvent::getTitle, kw);
            if (locType != null) wrapper.eq(ScheduleEvent::getEventType, locType);
            wrapper.last("LIMIT 1");
            ScheduleEvent result = eventMapper.selectOne(wrapper);
            if (result != null) return result;
        }
        // Phase 3: ?        if (kw == null && locDate == null && locTime == null && locType == null) {
            SessionContext ctx = sessionStore.get(userId);
            if (ctx != null && ctx.getLastCreatedEvent() != null) {
                ScheduleEvent e = ctx.getLastCreatedEvent();
                if (e.getUserId().equals(userId)) return e;
            }
        }
        return null;
    }

    // ==================== CREATE ====================

    @SuppressWarnings("unchecked")
    private AiSuggestResponseDTO executeCreate(Long userId, Map<String, Object> params) {
        String title = getArgAsString(params, "title", "?);
        String dateStr = getArgAsString(params, "date", LocalDate.now().plusDays(1).toString());
        String startStr = getArgAsString(params, "start_time", null);
        String endStr = getArgAsString(params, "end_time", null);
        String type = getArgAsString(params, "event_type", "task");
        Integer priority = getArgAsInteger(params, "priority", 2);
        LocalDate date = LocalDate.parse(dateStr);
        LocalTime start = startStr != null ? LocalTime.parse(startStr) : LocalTime.of(14, 0);
        LocalTime end = endStr != null ? LocalTime.parse(endStr) : start.plusMinutes(60);
        List<ScheduleEvent> conflicts = eventMapper.selectConflicts(userId, date, start.toString(), end.toString());
        if (!conflicts.isEmpty()) {
            AiSuggestResponseDTO r = buildErrorResponse("? + conflicts.get(0).getTitle());
            r.setIntent("CREATE");
            return r;
        }
        ScheduleEvent evt = new ScheduleEvent();
        evt.setUserId(userId);
        evt.setTitle(title);
        evt.setEventDate(date);
        evt.setStartTime(start);
        evt.setEndTime(end);
        evt.setEventType(type);
        evt.setPriority(priority);
        evt.setCompleted(false);
        evt.setAllDay(false);
        evt.setAiGenerated(false);
            // eventMapper.insert(evt);
            // log.info("? id={}, title={}, date={}", evt.getId(), title, date);
            saveAiRecord(userId, "schedule_optimize", title, "AI: " + title, true);
            // SessionContext ctx = sessionStore.computeIfAbsent(userId, k -> new SessionContext());
            // ctx.setLastCreatedEvent(evt);
        AiSuggestResponseDTO resp = new AiSuggestResponseDTO();
        resp.setIntent("CREATE");
            // resp.setTargetEventId(evt.getId());
        resp.setSuggestedTitle(title);
        resp.setSuggestedDate(date);
        resp.setSuggestedStartTime(start);
        resp.setSuggestedEndTime(end);
        resp.setReason("" + title);
        resp.setEfficiencyScore(calculateEfficiencyScore(start, date));
        return resp;
    }

    // ==================== UPDATE ====================

    @SuppressWarnings("unchecked")
    private AiSuggestResponseDTO executeUpdate(Long userId, Map<String, Object> params) {
        //  params ?start_time
        Map<String, Object> locateParams = new java.util.HashMap<>(params);
        locateParams.remove("start_time");
        ScheduleEvent target = findTargetEvent(userId, locateParams);
        if (target == null) {
            AiSuggestResponseDTO r = buildErrorResponse("?);
            r.setIntent("UPDATE");
            return r;
        }
        String newTitle = getArgAsString(params, "new_title", null);
        if (newTitle == null) newTitle = getArgAsString(params, "title", null);
        String newDateStr = getArgAsString(params, "new_date", null);
        if (newDateStr == null) newDateStr = getArgAsString(params, "date", null);
        String newStartStr = getArgAsString(params, "new_start_time", null);
        if (newStartStr == null) newStartStr = getArgAsString(params, "start_time", null);
        String newEndStr = getArgAsString(params, "new_end_time", null);
        if (newEndStr == null) newEndStr = getArgAsString(params, "end_time", null);
        LocalDate resultDate = newDateStr != null ? LocalDate.parse(newDateStr) : target.getEventDate();
        LocalTime resultStart = newStartStr != null ? LocalTime.parse(newStartStr) : target.getStartTime();
        LocalTime resultEnd;
        if (newEndStr != null) {
            resultEnd = LocalTime.parse(newEndStr);
        } else if (newStartStr != null && target.getStartTime() != null && target.getEndTime() != null) {
            long dur = Duration.between(target.getStartTime(), target.getEndTime()).toMinutes();
            resultEnd = resultStart.plusMinutes(dur > 0 ? dur : 60);
        } else {
            resultEnd = target.getEndTime();
        }
        List<ScheduleEvent> conflicts = eventMapper.selectConflicts(userId, resultDate, resultStart.toString(), resultEnd.toString());
        conflicts.removeIf(e -> e.getId().equals(target.getId()));
        if (!conflicts.isEmpty()) {
            AiSuggestResponseDTO r = buildErrorResponse("? + conflicts.get(0).getTitle());
            r.setIntent("UPDATE");
            return r;
        }
        target.setTitle(newTitle != null ? newTitle : target.getTitle());
        target.setEventDate(resultDate);
        target.setStartTime(resultStart);
        target.setEndTime(resultEnd);
        eventMapper.updateById(target);
        log.info("? id={}", target.getId());
        saveAiRecord(userId, "schedule_optimize", newTitle != null ? newTitle : target.getTitle(), "AI: " + (newTitle != null ? newTitle : target.getTitle()), true);
        AiSuggestResponseDTO resp = new AiSuggestResponseDTO();
        resp.setIntent("UPDATE");
        resp.setTargetEventId(target.getId());
        resp.setSuggestedTitle("?);
        resp.setSuggestedDate(resultDate);
        resp.setSuggestedStartTime(resultStart);
        resp.setSuggestedEndTime(resultEnd);
        resp.setReason("");
        return resp;
    }

    // ==================== DELETE ====================

    @SuppressWarnings("unchecked")
    private AiSuggestResponseDTO executeDelete(Long userId, Map<String, Object> params) {
        ScheduleEvent target = findTargetEvent(userId, params);
        if (target == null) {
            AiSuggestResponseDTO r = buildErrorResponse("?);
            r.setIntent("DELETE");
            return r;
        }
        eventMapper.deleteById(target.getId());
        log.info("? id={}, title={}", target.getId(), target.getTitle());
        saveAiRecord(userId, "schedule_optimize", target.getTitle(), "AI: " + target.getTitle(), true);
        AiSuggestResponseDTO resp = new AiSuggestResponseDTO();
        resp.setIntent("DELETE");
        resp.setTargetEventId(target.getId());
        resp.setSuggestedTitle("?);
        resp.setReason("" + target.getTitle());
        return resp;
    }

    // ==================== QUERY ====================

    @SuppressWarnings("unchecked")
    private AiSuggestResponseDTO executeQuery(Long userId, Map<String, Object> params) {
        String range = getArgAsString(params, "date_range", "today");
        String keyword = getArgAsString(params, "keyword", null);
        LocalDate today = LocalDate.now();
        LocalDate start;
        LocalDate end;
        String label;
        switch (range) {
            case "tomorrow": start = today.plusDays(1); end = start; label = ""; break;
            case "this_week": start = today.with(DayOfWeek.MONDAY); end = start.plusDays(6); label = ""; break;
            case "next_week": start = today.plusDays(7).with(DayOfWeek.MONDAY); end = start.plusDays(6); label = ""; break;
            case "this_month": start = today.withDayOfMonth(1); end = today.withDayOfMonth(today.lengthOfMonth()); label = ""; break;
            default: start = today; end = today; label = "";
        }
        var wrapper = com.baomidou.mybatisplus.core.toolkit.Wrappers.<ScheduleEvent>lambdaQuery()
                .eq(ScheduleEvent::getUserId, userId)
                .between(ScheduleEvent::getEventDate, start, end)
                .orderByAsc(ScheduleEvent::getEventDate)
                .orderByAsc(ScheduleEvent::getStartTime);
        if (keyword != null) wrapper.like(ScheduleEvent::getTitle, keyword);
        List<ScheduleEvent> events = eventMapper.selectList(wrapper);
        log.info(": range={}, count={}", range, events.size());
        SessionContext ctx = sessionStore.computeIfAbsent(userId, k -> new SessionContext());
        ctx.setLastQueriedEvents(events);
        if (events.size() == 1) ctx.setLastCreatedEvent(events.get(0));
        StringBuilder sb = new StringBuilder();
        sb.append("").append(label).append("?").append(events.size()).append(" ");
        for (ScheduleEvent e : events) {
            sb.append("\n- ");
            sb.append(e.getStartTime() != null ? e.getStartTime().toString() : "");
            sb.append(" ").append(e.getTitle());
            if (Boolean.TRUE.equals(e.getCompleted())) sb.append(" ?);
        }
        AiSuggestResponseDTO resp = new AiSuggestResponseDTO();
        resp.setIntent("QUERY");
        resp.setSuggestedTitle(label + "");
        resp.setSuggestedDate(start);
        resp.setReason(sb.toString());
        resp.setQueryResult(sb.toString());
        return resp;
    }

    // ====================  ====================

    private AiSuggestResponseDTO buildErrorResponse(String msg) {
        AiSuggestResponseDTO r = new AiSuggestResponseDTO();
        r.setError(true);
        r.setSuggestedTitle("");
        r.setReason(msg);
        return r;
    }

    private String getArgAsString(Map<String, Object> args, String key, String def) {
        Object v = args.get(key);
        if (v == null) return def;
        String s = v.toString().trim();
        return s.isEmpty() ? def : s;
    }

    private Integer getArgAsInteger(Map<String, Object> args, String key, Integer def) {
        Object v = args.get(key);
        if (v == null) return def;
        if (v instanceof Number) return ((Number) v).intValue();
        try { return Integer.parseInt(v.toString()); } catch (Exception e) { return def; }
    }

    private int calculateEfficiencyScore(LocalTime start, LocalDate date) {
        int s = 70;
        if (start.getHour() >= 6 && start.getHour() < 12) s += 15;
        if (start.getHour() >= 20) s -= 10;
        if (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY) s -= 5;
        return Math.max(0, Math.min(100, s));
    }


    // ==================== AI ====================

    private void saveAiRecord(Long userId, String analysisType, String inputSummary, String analysisResult, boolean adopted) {
        try {
            com.schedule.assistant.entity.AiAnalysisRecord record = new com.schedule.assistant.entity.AiAnalysisRecord();
            record.setUserId(userId);
            record.setAnalysisType(analysisType);
            record.setInputSummary(inputSummary);
            record.setAnalysisResult(analysisResult);
            record.setUserAdopted(adopted);
            record.setProcessTime(System.currentTimeMillis());
            aiAnalysisRecordMapper.insert(record);
            log.debug("AI? userId={}, type={}", userId, analysisType);
        } catch (Exception e) {
            log.warn("AI: {}", e.getMessage());
        }
    }

}
