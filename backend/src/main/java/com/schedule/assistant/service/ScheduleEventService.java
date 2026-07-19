// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/service/ScheduleEventService.java ====================
package com.schedule.assistant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.assistant.dto.EventQueryDTO;
import com.schedule.assistant.dto.EventStatsDTO;
import com.schedule.assistant.dto.EventStatsDTO.TimeHeatmapDTO;
import com.schedule.assistant.dto.EventStatsDTO.WeeklyTrendDTO;
import com.schedule.assistant.entity.ScheduleEvent;
import com.schedule.assistant.exception.BusinessException;
import com.schedule.assistant.mapper.AiAnalysisRecordMapper;
import com.schedule.assistant.mapper.ScheduleEventMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 日程事件服务
 * <p>
 * 继承 MyBatis-Plus ServiceImpl，提供动态条件查询、统计分析和批量操作能力。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleEventService extends ServiceImpl<ScheduleEventMapper, ScheduleEvent> {

    private final AiAnalysisRecordMapper aiAnalysisRecordMapper;

    // ==================== 动态条件查询 ====================

    /**
     * 动态查询日程列表
     * <p>
     * 使用 LambdaQueryWrapper 根据 DTO 中的非空字段动态拼接 WHERE 条件。
     *
     * @param dto 查询参数
     * @return 符合条件的日程列表
     */
    public List<ScheduleEvent> queryEvents(EventQueryDTO dto) {
        LambdaQueryWrapper<ScheduleEvent> wrapper = new LambdaQueryWrapper<>();

        // userId 必传条件
        wrapper.eq(dto.getUserId() != null, ScheduleEvent::getUserId, dto.getUserId());

        // 日期范围
        if (dto.getStartDate() != null && dto.getEndDate() != null) {
            wrapper.between(ScheduleEvent::getEventDate, dto.getStartDate(), dto.getEndDate());
        } else if (dto.getStartDate() != null) {
            wrapper.ge(ScheduleEvent::getEventDate, dto.getStartDate());
        } else if (dto.getEndDate() != null) {
            wrapper.le(ScheduleEvent::getEventDate, dto.getEndDate());
        }

        // 事件类型筛选
        wrapper.eq(StringUtils.isNotBlank(dto.getEventType()),
                ScheduleEvent::getEventType, dto.getEventType());

        // 优先级筛选
        wrapper.eq(dto.getPriority() != null, ScheduleEvent::getPriority, dto.getPriority());

        // 关键词搜索（模糊匹配标题或描述）
        if (StringUtils.isNotBlank(dto.getKeyword())) {
            wrapper.and(w -> w.like(ScheduleEvent::getTitle, dto.getKeyword())
                    .or()
                    .like(ScheduleEvent::getDescription, dto.getKeyword()));
        }

        // 仅未完成
        if (Boolean.TRUE.equals(dto.getUncompletedOnly())) {
            wrapper.eq(ScheduleEvent::getCompleted, false);
        }

        // AI 生成事件筛选：null-不限制，true-仅AI生成，false-排除AI生成
        if (dto.getIncludeAiGenerated() != null) {
            wrapper.eq(ScheduleEvent::getAiGenerated, dto.getIncludeAiGenerated());
        }

        // 排序：日期升序 → 开始时间升序
        wrapper.orderByAsc(ScheduleEvent::getEventDate)
                .orderByAsc(ScheduleEvent::getStartTime);

        return list(wrapper);
    }

    // ==================== 统计分析 ====================

    /**
     * 获取日程统计信息
     * <p>
     * 基于日期范围内的所有日程，使用 Stream API 聚合计算：
     * 完成率、类型分布、每周趋势、时间段热力图和 AI 采纳率。
     *
     * @param userId    用户ID
     * @param startDate 统计开始日期
     * @param endDate   统计结束日期
     * @return 统计结果 DTO
     */
    public EventStatsDTO getEventStats(Long userId, LocalDate startDate, LocalDate endDate) {
        // 查询指定日期范围内的所有日程
        List<ScheduleEvent> events = lambdaQuery()
                .eq(ScheduleEvent::getUserId, userId)
                .between(startDate != null && endDate != null,
                        ScheduleEvent::getEventDate, startDate, endDate)
                .list();

        EventStatsDTO stats = new EventStatsDTO();

        // ---- 总体完成情况 ----
        stats.setTotalEvents(events.size());
        long completedCount = events.stream()
                .filter(e -> Boolean.TRUE.equals(e.getCompleted()))
                .count();
        stats.setCompletedEvents((int) completedCount);
        stats.setCompletionRate(events.isEmpty() ? 0.0 : (double) completedCount / events.size());

        // ---- 按事件类型分布 ----
        Map<String, Integer> typeDistribution = events.stream()
                .filter(e -> e.getEventType() != null)
                .collect(Collectors.groupingBy(
                        ScheduleEvent::getEventType,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));
        stats.setTypeDistribution(typeDistribution);

        // ---- 每周趋势 ----
        // 按 ISO 周分组（如 "2026-W28"）
        Map<String, List<ScheduleEvent>> weeklyGroups = events.stream()
                .collect(Collectors.groupingBy(
                        e -> String.format("%d-W%02d",
                                e.getEventDate().get(IsoFields.WEEK_BASED_YEAR),
                                e.getEventDate().get(IsoFields.WEEK_OF_WEEK_BASED_YEAR))
                ));

        List<WeeklyTrendDTO> weeklyTrend = weeklyGroups.entrySet().stream()
                .map(entry -> {
                    WeeklyTrendDTO dto = new WeeklyTrendDTO();
                    dto.setWeekLabel(entry.getKey());
                    dto.setEventCount(entry.getValue().size());
                    dto.setCompletedCount((int) entry.getValue().stream()
                            .filter(e -> Boolean.TRUE.equals(e.getCompleted()))
                            .count());
                    return dto;
                })
                .sorted(Comparator.comparing(WeeklyTrendDTO::getWeekLabel))
                .collect(Collectors.toList());
        stats.setWeeklyTrend(weeklyTrend);

        // ---- 时间段热力图 ----
        // 按 (星期几, 小时段) 二维分组聚合
        Map<String, Long> heatmapRaw = events.stream()
                .filter(e -> e.getStartTime() != null)
                .collect(Collectors.groupingBy(
                        e -> {
                            String day = e.getEventDate().getDayOfWeek().name();
                            int hour = e.getStartTime().getHour();
                            String slot = String.format("%02d:00-%02d:00", hour, hour + 1);
                            return day + "|" + slot;
                        },
                        Collectors.counting()
                ));

        // 计算最大计数值用于强度归一化（0-100）
        long maxCount = heatmapRaw.values().stream().max(Long::compare).orElse(1L);

        List<TimeHeatmapDTO> timeHeatmap = heatmapRaw.entrySet().stream()
                .map(entry -> {
                    String[] parts = entry.getKey().split("\\|");
                    TimeHeatmapDTO dto = new TimeHeatmapDTO();
                    dto.setDayOfWeek(parts[0]);
                    dto.setHourSlot(parts[1]);
                    // 归一化到 0-100
                    dto.setIntensity((int) Math.round(entry.getValue().doubleValue() / maxCount * 100));
                    return dto;
                })
                .sorted(Comparator.comparing(TimeHeatmapDTO::getDayOfWeek)
                        .thenComparing(TimeHeatmapDTO::getHourSlot))
                .collect(Collectors.toList());
        stats.setTimeHeatmap(timeHeatmap);

        // ---- AI 建议采纳率 ----
        Double rate = aiAnalysisRecordMapper.selectAdoptionRateByUserId(userId);
        stats.setAiAdoptionRate(rate != null ? rate : 0.0);

        return stats;
    }

    // ==================== 批量操作 ====================

    /**
     * 批量标记日程为已完成
     * <p>
     * 事务控制：任一更新失败则整体回滚。
     *
     * @param eventIds 需要完成的事件ID列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchComplete(List<Long> eventIds, Long userId) {
        if (eventIds == null || eventIds.isEmpty()) {
            return;
        }
        long count = lambdaQuery()
                .in(ScheduleEvent::getId, eventIds)
                .eq(ScheduleEvent::getUserId, userId)
                .count();
        if (count != eventIds.size()) {
            throw new BusinessException(403, "无权操作部分日程");
        }
        lambdaUpdate()
                .in(ScheduleEvent::getId, eventIds)
                .set(ScheduleEvent::getCompleted, true)
                .update();

        log.info("批量完成日程: {} 个事件已标记完成", eventIds.size());
    }
}