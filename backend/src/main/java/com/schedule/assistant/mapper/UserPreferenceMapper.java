package com.schedule.assistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schedule.assistant.entity.UserPreference;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserPreferenceMapper extends BaseMapper<UserPreference> {

    @Select("SELECT * FROM user_preferences WHERE user_id = #{userId}")
    List<UserPreference> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM user_preferences WHERE user_id = #{userId} AND preference_key = #{key}")
    UserPreference selectByKey(@Param("userId") Long userId, @Param("key") String key);
}
