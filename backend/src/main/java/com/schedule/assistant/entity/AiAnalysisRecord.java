// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/entity/AiAnalysisRecord.java ====================
package com.schedule.assistant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 分析记录实体
 * <p>
 * 持久化存储每一次 AI 分析任务的输入、输出及用户反馈，用于：
 * <ul>
 *   <li>追踪 AI 建议的准确性与采纳率</li>
 *   <li>收集用户反馈以持续优化分析模型</li>
 *   <li>分析处理耗时，监控 AI 服务性能</li>
 * </ul>
 */
@Data
@TableName("ai_analysis_record")
public class AiAnalysisRecord {

    /** 主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发起分析的用户ID */
    private Long userId;

    /** 分析类型（schedule_optimize-日程优化, conflict_detect-冲突检测, time_suggest-时间建议, priority_sort-优先级排序） */
    private String analysisType;

    /** 输入摘要（简要描述提交给 AI 的内容或上下文） */
    private String inputSummary;

    /** AI 分析结果（完整的分析返回内容） */
    private String analysisResult;

    /** 用户是否采纳了 AI 建议（true-已采纳，false-未采纳） */
    private Boolean userAdopted;

    /** 用户反馈文本（如未采纳的原因、改进建议等） */
    private String userFeedback;

    /** AI 处理耗时（单位：毫秒） */
    private Long processTime;

    /** 创建时间，插入时自动填充 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
