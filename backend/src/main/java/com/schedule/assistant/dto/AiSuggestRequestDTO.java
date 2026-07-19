// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/dto/AiSuggestRequestDTO.java ====================
package com.schedule.assistant.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * AI 建议请求 DTO
 * <p>
 * 用户向 AI 发起日程建议请求时提交的参数，支持自然语言描述 + 结构化约束。
 * userIntent 保留用户的原始意图描述，其他字段提供结构化辅助信息。
 */
@Data
public class AiSuggestRequestDTO {

    /** 用户自然语言描述（如"下周三下午安排团队会议，需要2小时"） */
    private String userIntent;

    /** 用户期望的日期 */
    private LocalDate preferredDate;

    /** 期望的时间段偏好（如 ["morning", "afternoon"]） */
    private List<String> preferredTimeSlots;

    /** 事件类型（meeting/task/reminder/personal/work/ai_suggested） */
    private String eventType;

    /** 预计时长（单位：分钟） */
    private Integer duration;

    /** 参与者用户ID列表 */
    private List<Long> participantIds;
}
