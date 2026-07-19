// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/dto/EventQueryDTO.java ====================
package com.schedule.assistant.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 日程查询 DTO
 * <p>
 * 封装日程列表的查询条件，支持按日期范围、类型、优先级、关键词过滤，
 * 以及未完成/仅AI生成等特殊筛选。
 */
@Data
public class EventQueryDTO {

    /** 用户ID */
    private Long userId;

    /** 查询开始日期（包含） */
    private LocalDate startDate;

    /** 查询结束日期（包含） */
    private LocalDate endDate;

    /** 事件类型筛选（meeting/task/reminder/personal/work/ai_suggested） */
    private String eventType;

    /** 优先级筛选（1-低，2-中，3-高，4-紧急） */
    private Integer priority;

    /** 搜索关键词（模糊匹配标题和描述） */
    private String keyword;

    /** 是否只查询未完成的事件 */
    private Boolean uncompletedOnly;

    /** 是否包含 AI 自动生成的事件，null-不限制，true-仅AI生成，false-排除AI生成 */
    private Boolean includeAiGenerated;
}
