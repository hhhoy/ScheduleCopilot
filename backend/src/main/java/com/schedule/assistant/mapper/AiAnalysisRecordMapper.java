// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/mapper/AiAnalysisRecordMapper.java ====================
package com.schedule.assistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schedule.assistant.entity.AiAnalysisRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
@Mapper
/**
 * AI 分析记录 Mapper
 * <p>
 * 继承 BaseMapper 获得基础 CRUD，
 * 额外提供 AI 建议采纳率统计方法，用于评估 AI 服务效果。
 */
public interface AiAnalysisRecordMapper extends BaseMapper<AiAnalysisRecord> {

    /**
     * 统计指定用户的 AI 建议采纳率
     * <p>
     * 采纳率 = 用户已采纳次数 / 总 AI 分析次数。
     * 当没有分析记录时返回 0.0。
     *
     * @param userId 用户ID
     * @return 采纳率（0.0 ~ 1.0）
     */
    @Select("SELECT COALESCE(" +
            "  SUM(CASE WHEN user_adopted = 1 THEN 1 ELSE 0 END) * 1.0 / NULLIF(COUNT(*), 0), " +
            "  0" +
            ") " +
            "FROM ai_analysis_record " +
            "WHERE user_id = #{userId}")
    Double selectAdoptionRateByUserId(@Param("userId") Long userId);
}
