// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/entity/ScheduleEvent.java ====================
package com.schedule.assistant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 日程事件实体（核心业务实体）
 * <p>
 * 设计亮点：
 * <ul>
 *   <li>支持 allDay 全天事件标记，全天事件无需指定起止时间</li>
 *   <li>eventType 枚举化设计，涵盖会议、任务、提醒、个人、工作以及 AI 建议六种类型</li>
 *   <li>priority 四级优先级（1-低，2-中，3-高，4-紧急）</li>
 *   <li>AI 相关字段（aiAnalysis / aiSuggestedTime / aiGenerated）记录 AI 智能分析结果，辅助用户决策</li>
 *   <li>repeatRule 以 JSON 格式存储重复规则，支持灵活扩展（每日/每周/自定义）</li>
 * </ul>
 */
@Data
@TableName("schedule_event")
public class ScheduleEvent {

    /** 主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属用户ID，非空 */
    private Long userId;

    /** 日程标题，非空 */
    private String title;

    /** 日程描述/备注 */
    private String description;

    /** 事件类型（meeting/task/reminder/personal/work/ai_suggested） */
    private String eventType;

    /** 事件日期，非空 */
    private LocalDate eventDate;

    /** 开始时间 */
    private LocalTime startTime;

    /** 结束时间 */
    private LocalTime endTime;

    /** 全天事件标记（true-全天，false-非全天），默认 false */
    private Boolean allDay;

    /** 优先级（1-低，2-中，3-高，4-紧急），默认 2 */
    private Integer priority;

    /** 地点/位置 */
    private String location;

    /** 完成状态（true-已完成，false-未完成），默认 false */
    private Boolean completed;

    /** 重复规则（JSON格式，如 {"type":"weekly","interval":1,"days":[1,3,5],"endDate":"2026-12-31"}） */
    private String repeatRule;

    /** 标签（逗号分隔，如 "重要,客户,项目A"） */
    private String tags;

    /** AI 分析结果（文本摘要、建议内容等） */
    private String aiAnalysis;

    /** AI 建议的最佳时间 */
    private String aiSuggestedTime;

    /** 是否由 AI 自动生成，默认 false */
    private Boolean aiGenerated;

    /** 创建时间，插入时自动填充 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间，插入和更新时自动填充 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除标志（0-未删除，1-已删除），插入时默认 0 */
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;
}
