package com.schedule.assistant.service;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ScheduleMemoryService {
    private final ConcurrentHashMap<Long, ScheduleMemory> store = new ConcurrentHashMap<>();

    private final ConcurrentHashMap<Long, ScheduleMemory> pendingStore = new ConcurrentHashMap<>();

    public void storePendingSchedule(Long userId, ScheduleMemory memory) { pendingStore.put(userId, memory); }
    public ScheduleMemory getPendingSchedule(Long userId) { return pendingStore.get(userId); }
    public void clearPending(Long userId) { pendingStore.remove(userId); }

    public void storeLastSuggestion(Long userId, ScheduleMemory memory) {
        store.put(userId, memory);
    }

    public ScheduleMemory getLastSuggestion(Long userId) {
        return store.get(userId);
    }

    public void clear(Long userId) {
        store.remove(userId);
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ScheduleMemory {
        private Long eventId;
        private LocalDate date;
        private LocalTime startTime;
        private LocalTime endTime;
        private String title;
        private String eventType;
        private Integer priority;
    }
}