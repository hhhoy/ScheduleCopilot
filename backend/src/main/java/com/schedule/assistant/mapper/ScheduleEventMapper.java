// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/mapper/ScheduleEventMapper.java ====================
package com.schedule.assistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schedule.assistant.entity.ScheduleEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 日程事件 Mapper
 * <p>
 * 继承 MyBatis-Plus 的 BaseMapper 获得基础 CRUD，
 * 额外提供日期范围查询、数量统计和时间冲突检测等业务方法。
 */
@Mapper
public interface ScheduleEventMapper extends BaseMapper<ScheduleEvent> {

    /**
     * 按日期范围查询用户日程（含排序）
     *
     * @param userId    用户ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 日程列表，按事件日期和开始时间升序排列
     */
    @Select("SELECT * FROM schedule_event " +
            "WHERE user_id = #{userId} " +
            "  AND event_date BETWEEN #{startDate} AND #{endDate} " +
            "  AND deleted = 0 " +
            "ORDER BY event_date ASC, start_time ASC")
    List<ScheduleEvent> selectByDateRange(@Param("userId") Long userId,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);

    /**
     * 统计用户在指定日期的日程数量
     *
     * @param userId 用户ID
     * @param date   日期
     * @return 日程数量
     */
    @Select("SELECT COUNT(*) FROM schedule_event " +
            "WHERE user_id = #{userId} " +
            "  AND event_date = #{date} " +
            "  AND deleted = 0")
    Integer countByDate(@Param("userId") Long userId,
                        @Param("date") LocalDate date);

    /**
     * 检测时间冲突
     * <p>
     * 查询指定日期内与给定时间段存在重叠的日程，
     * 包含全天事件（全天事件覆盖全天，视为与任何时间段冲突）。
     *
     * @param userId   用户ID
     * @param date     目标日期
     * @param startTime 待检测的开始时间（HH:mm 格式）
     * @param endTime   待检测的结束时间（HH:mm 格式）
     * @return 冲突的日程列表
     */
    @Select("SELECT * FROM schedule_event " +
            "WHERE user_id = #{userId} " +
            "  AND event_date = #{date} " +
            "  AND deleted = 0 " +
            "  AND (all_day = 1 OR (start_time < #{endTime} AND end_time > #{startTime}))")
    List<ScheduleEvent> selectConflicts(@Param("userId") Long userId,
                                        @Param("date") LocalDate date,
                                        @Param("startTime") String startTime,
                                        @Param("endTime") String endTime);
}
