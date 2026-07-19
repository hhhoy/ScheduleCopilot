package com.schedule.assistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schedule.assistant.entity.ChatHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChatHistoryMapper extends BaseMapper<ChatHistory> {

    @Select("SELECT * FROM chat_history WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT 10")
    List<ChatHistory> selectRecentByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM chat_history WHERE user_id = #{userId} AND content LIKE CONCAT('%', #{keyword}, '%') ORDER BY created_at DESC LIMIT 5")
    List<ChatHistory> searchByKeyword(@Param("userId") Long userId, @Param("keyword") String keyword);
}
