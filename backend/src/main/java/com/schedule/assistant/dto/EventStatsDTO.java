// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/dto/EventStatsDTO.java ====================
package com.schedule.assistant.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 日程统计 DTO
 * <p>
 * 封装用户日程的统计分析结果，涵盖：
 * <ul>
 *   <li>总体完成情况与完成率</li>
 *   <li>按事件类型的分布统计</li>
 *   <li>每周趋势数据（用于折线图）</li>
 *   <li>时间段热力图数据（用于直观展示忙碌程度）</li>
 *   <li>AI 建议采纳率</li>
 * </ul>
 */
@Data
public class EventStatsDTO {

    /** 日程总数 */
    private Integer totalEvents;

    /** 已完成的日程数 */
    private Integer completedEvents;

    /** 完成率（0.0 ~ 1.0） */
    private Double completionRate;

    /** 按事件类型的分布统计（key-事件类型，value-数量） */
    private Map<String, Integer> typeDistribution;

    /** 每周趋势数据，用于折线图展示 */
    private List<WeeklyTrendDTO> weeklyTrend;

    /** 时间段热力图数据，用于直观展示各时段忙碌程度 */
    private List<TimeHeatmapDTO> timeHeatmap;

    /** AI 建议采纳率（0.0 ~ 1.0） */
    private Double aiAdoptionRate;

    // ==================== 内部类 ====================

    /**
     * 每周趋势数据点
     */
    @Data
    public static class WeeklyTrendDTO {
        /** 周标签（如 "2026-W28" 或 "第28周"） */
        private String weekLabel;
        /** 该周日程总数 */
        private Integer eventCount;
        /** 该周已完成数 */
        private Integer completedCount;
    }

    /**
     * 时间段热力图数据点
     */
    @Data
    public static class TimeHeatmapDTO {
        /** 星期几（如 "Monday"、"周二"） */
        private String dayOfWeek;
        /** 时间段（如 "09:00-10:00"） */
        private String hourSlot;
        /** 忙碌强度（0-100，越高代表该时段事件越多） */
        private Integer intensity;
    }
}
