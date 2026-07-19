// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/controller/ScheduleEventController.java ====================
package com.schedule.assistant.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.schedule.assistant.common.Result;
import com.schedule.assistant.config.TokenService;
import com.schedule.assistant.dto.EventQueryDTO;
import com.schedule.assistant.dto.EventStatsDTO;
import com.schedule.assistant.entity.ScheduleEvent;
import com.schedule.assistant.service.ScheduleEventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ScheduleEventController {

    private final ScheduleEventService scheduleEventService;
    private final TokenService tokenService;

    @GetMapping
    public Result<List<ScheduleEvent>> list(EventQueryDTO queryDTO) {
        queryDTO.setUserId(tokenService.getCurrentUserId());
        List<ScheduleEvent> events = scheduleEventService.queryEvents(queryDTO);
        return Result.success(events);
    }

    @GetMapping("/{id}")
    public Result<ScheduleEvent> getById(@PathVariable Long id) {
        Long userId = tokenService.getCurrentUserId();
        ScheduleEvent event = scheduleEventService.lambdaQuery()
                .eq(ScheduleEvent::getId, id)
                .eq(ScheduleEvent::getUserId, userId)
                .one();
        if (event == null) return Result.error(404, "日程不存在");
        return Result.success(event);
    }

    @PostMapping
    public Result<ScheduleEvent> create(@RequestBody @Validated ScheduleEvent event) {
        event.setUserId(tokenService.getCurrentUserId());
        boolean saved = scheduleEventService.save(event);
        if (!saved) return Result.error("创建日程失败");
        log.info("创建日程成功: id={}, title={}", event.getId(), event.getTitle());
        return Result.success("创建成功", event);
    }

    @PutMapping("/{id}")
    public Result<ScheduleEvent> update(@PathVariable Long id, @RequestBody ScheduleEvent event) {
        Long userId = tokenService.getCurrentUserId();
        ScheduleEvent existing = scheduleEventService.getById(id);
        if (existing == null || !userId.equals(existing.getUserId())) {
            return Result.error(404, "日程不存在或无权修改");
        }
        event.setId(id);
        event.setUserId(userId);
        scheduleEventService.updateById(event);
        return Result.success("更新成功", event);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = tokenService.getCurrentUserId();
        boolean removed = scheduleEventService.remove(Wrappers.lambdaQuery(ScheduleEvent.class)
                .eq(ScheduleEvent::getId, id)
                .eq(ScheduleEvent::getUserId, userId));
        if (!removed) return Result.error(404, "日程不存在或已删除");
        log.info("删除日程成功: id={}", id);
        return Result.success("删除成功", null);
    }

    @PostMapping("/batch/complete")
    public Result<Void> batchComplete(@RequestBody List<Long> eventIds) {
        scheduleEventService.batchComplete(eventIds, tokenService.getCurrentUserId());
        return Result.success("批量完成操作成功", null);
    }

    @GetMapping("/stats")
    public Result<EventStatsDTO> getStats(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate) {
        Long userId = tokenService.getCurrentUserId();
        EventStatsDTO stats = scheduleEventService.getEventStats(userId, startDate, endDate);
        return Result.success(stats);
    }
}
