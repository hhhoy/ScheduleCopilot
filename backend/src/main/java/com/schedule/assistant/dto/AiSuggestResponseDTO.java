// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/dto/AiSuggestResponseDTO.java ====================
package com.schedule.assistant.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * AI 建议响应 DTO（核心）
 * <p>
 * AI 分析完成后返回的完整建议结果，包含：
 * <ul>
 *   <li>推荐的标题、日期与起止时间</li>
 *   <li>推荐理由与冲突检测信息</li>
 *   <li>备选时间段列表</li>
 *   <li>效率评分（1-100）辅助用户决策</li>
 * </ul>
 */
@Data
public class AiSuggestResponseDTO {

    /** AI 建议的日程标题 */
    private String suggestedTitle;

    /** AI 建议的事件日期 */
    private LocalDate suggestedDate;

    /** AI 建议的开始时间 */
    private LocalTime suggestedStartTime;

    /** AI 建议的结束时间 */
    private LocalTime suggestedEndTime;

    /** AI 推荐理由（为何推荐这个时间段） */
    private String reason;

    /** 操作类型（CREATE/UPDATE/DELETE/QUERY/ASK） */
    private String intent;

    /** 是否存在时间冲突 */
    private Boolean hasConflict;

    /** 冲突事件列表 */
    private List<ConflictInfoDTO> conflicts;

    /** 备选时间段列表 */
    private List<AlternativeTimeDTO> alternatives;

    /** 效率评分（1-100，越高代表当前时间段越合理） */
    private Integer efficiencyScore;

    /** 操作的目标事件ID（UPDATE/DELETE时返回） */
    private Long targetEventId;

    /** 是否发生错误 */
    private boolean error;

    /** 查询结果文本 */
    private String queryResult;

    // ==================== 内部类 ====================

    /**
     * 冲突事件信息
     */
    @Data
    public static class ConflictInfoDTO {
        /** 冲突事件的ID */
        private Long eventId;
        /** 冲突事件的标题 */
        private String eventTitle;
        /** 冲突类型（TIME_OVERLAP-时间重叠, LOCATION_CONFLICT-地点冲突） */
        private String conflictType;
    }

    /**
     * 备选时间段信息
     */
    @Data
    public static class AlternativeTimeDTO {
        /** 备选日期 */
        private LocalDate date;
        /** 备选开始时间 */
        private LocalTime startTime;
        /** 备选结束时间 */
        private LocalTime endTime;
        /** 推荐理由 */
        private String reason;

    /** 操作类型（CREATE/UPDATE/DELETE/QUERY/ASK） */
    private String intent;
    }
}
