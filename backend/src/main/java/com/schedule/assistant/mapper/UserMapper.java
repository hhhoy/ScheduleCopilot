// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/mapper/UserMapper.java ====================
package com.schedule.assistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schedule.assistant.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户 Mapper
 * <p>
 * 继承 BaseMapper 获得用户表的基础 CRUD，
 * 额外提供用户名和邮箱查询方法。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询用户（逻辑删除过滤）
     *
     * @param username 用户名
     * @return 用户实体，不存在返回 null
     */
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0")
    User selectByUsername(@Param("username") String username);

    /**
     * 根据邮箱查询用户（逻辑删除过滤）
     *
     * @param email 邮箱地址
     * @return 用户实体，不存在返回 null
     */
    @Select("SELECT * FROM sys_user WHERE email = #{email} AND deleted = 0")
    User selectByEmail(@Param("email") String email);
}
