package com.schedule.assistant.controller;

import com.schedule.assistant.common.Result;
import com.schedule.assistant.config.TokenService;
import com.schedule.assistant.entity.AiAnalysisRecord;
import com.schedule.assistant.entity.ScheduleEvent;
import com.schedule.assistant.mapper.AiAnalysisRecordMapper;
import com.schedule.assistant.mapper.ScheduleEventMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class NotificationController {

    private final ScheduleEventMapper scheduleEventMapper;
    private final AiAnalysisRecordMapper aiAnalysisRecordMapper;
    private final TokenService tokenService;

    @GetMapping
    public Result<List<Map<String, Object>>> getNotifications() {
        Long userId = tokenService.getCurrentUserId();
        List<Map<String, Object>> list = new ArrayList<>();
        LocalDate today = LocalDate.now();
        int id = 0;

        // 1. Today's events ?schedule reminder
        List<ScheduleEvent> todayEvents = scheduleEventMapper.selectList(
                Wrappers.<ScheduleEvent>lambdaQuery()
                        .eq(ScheduleEvent::getUserId, userId)
                        .eq(ScheduleEvent::getEventDate, today)
                        .eq(ScheduleEvent::getDeleted, 0));

        for (ScheduleEvent e : todayEvents) {
            Map<String, Object> n = new HashMap<>();
            n.put("id", --id);
            n.put("type", "schedule");
            n.put("title", e.getAllDay() != null && e.getAllDay() ? "All Day Event" : "Schedule Reminder");
            String timeInfo = (e.getStartTime() != null && !e.getAllDay())
                    ? "at ?" + e.getStartTime().toString().substring(0, 5) + "?
                    : "(All day)";
            n.put("content", e.getTitle() + " " + timeInfo);
            n.put("time", formatRelative(e.getCreateTime(), today));
            n.put("read", false);
            n.put("relatedEventId", e.getId());
            n.put("link", "/calendar");
            n.put("linkId", e.getId());
            n.put("linkType", "schedule");
            list.add(n);
        }

        // 2. Past uncompleted events ?todo expired reminder
        List<ScheduleEvent> pastEvents = scheduleEventMapper.selectList(
                Wrappers.<ScheduleEvent>lambdaQuery()
                        .eq(ScheduleEvent::getUserId, userId)
                        .lt(ScheduleEvent::getEventDate, today)
                        .eq(ScheduleEvent::getCompleted, 0)
                        .eq(ScheduleEvent::getDeleted, 0)
                        .orderByDesc(ScheduleEvent::getEventDate)
                        .last("LIMIT 5"));

        for (ScheduleEvent e : pastEvents) {
            Map<String, Object> n = new HashMap<>();
            n.put("id", --id);
            n.put("type", "reminder");
            long daysOverdue = ChronoUnit.DAYS.between(e.getEventDate(), today);
            n.put("title", "Task Overdue");
            n.put("content", e.getTitle() + "  overdue by ?" + daysOverdue + " days?);
            n.put("time", formatRelative(e.getCreateTime(), today));
            n.put("read", false);
            n.put("relatedEventId", e.getId());
            n.put("link", "/calendar");
            n.put("linkId", e.getId());
                        n.put("linkType", "reminder"); list.add(n);
        }

        // 3. Time conflicts among today's events (non-all-day events with overlaps)
        List<ScheduleEvent> nonAllDay = todayEvents.stream()
                .filter(e -> e.getAllDay() == null || !e.getAllDay())
                .filter(e -> e.getStartTime() != null && e.getEndTime() != null)
                .toList();

        for (int i = 0; i < nonAllDay.size(); i++) {
            ScheduleEvent a = nonAllDay.get(i);
            for (int j = i + 1; j < nonAllDay.size(); j++) {
                ScheduleEvent b = nonAllDay.get(j);
                if (a.getStartTime().isBefore(b.getEndTime()) && a.getEndTime().isAfter(b.getStartTime())) {
                    Map<String, Object> n = new HashMap<>();
                    n.put("id", --id);
                    n.put("type", "schedule");
                    n.put("title", "Schedule Conflict");
                    n.put("content", a.getTitle() + " ?" + b.getTitle() + " ");
                    n.put("time", "Just now");
                    n.put("read", false);
                    n.put("relatedEventId", a.getId());
                    n.put("link", "/events");
                    n.put("linkId", a.getId());
                    n.put("linkType", "conflict");
                    list.add(n);
                    break;
                }
            }
        }

        // 4. Recent AI analysis records ?ai_suggested
        List<AiAnalysisRecord> records = aiAnalysisRecordMapper.selectList(
                Wrappers.<AiAnalysisRecord>lambdaQuery()
                        .eq(AiAnalysisRecord::getUserId, userId)
                        .orderByDesc(AiAnalysisRecord::getCreateTime)
                        .last("LIMIT 5"));

        for (AiAnalysisRecord r : records) {
            Map<String, Object> n = new HashMap<>();
            n.put("id", --id);
            n.put("type", "ai_suggested");
            n.put("title", "AI Suggestion");
            n.put("content", r.getInputSummary() != null ? r.getInputSummary() : "AI Analysis Result");
            n.put("time", formatRelative(r.getCreateTime(), today));
            n.put("read", false);
            n.put("relatedEventId", null);
            n.put("link", "/ai-assistant");
            n.put("linkId", null);
            n.put("linkType", "ai_suggested");
            list.add(n);
        }

        // Sort: unread first
        list.sort((a, b) -> {
            boolean aRead = (boolean) a.get("read");
            boolean bRead = (boolean) b.get("read");
            return aRead == bRead ? 0 : (aRead ? 1 : -1);
        });

        return Result.success(list);
    }

    private String formatRelative(LocalDateTime time, LocalDate today) {
        if (time == null) return "Just now";
        long minutes = ChronoUnit.MINUTES.between(time, LocalDateTime.now());
        if (minutes < 1) return "Just now";
        if (minutes < 60) return minutes + " min ago?;
        long hours = ChronoUnit.HOURS.between(time, LocalDateTime.now());
        if (hours < 24) return hours + " hr ago?;
        long days = ChronoUnit.DAYS.between(time.toLocalDate(), today);
        return days + " days ago";
    }
}
