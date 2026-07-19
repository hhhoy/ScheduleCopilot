// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/entity/User.java ====================
package com.schedule.assistant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户实体
 * <p>
 * 存储用户账号信息与个性化偏好配置，支持逻辑删除。
 * preferences 字段以 JSON 格式存储用户的个性化设置（如主题色、默认视图、通知偏好等）。
 */
@Data
@TableName("sys_user")
public class User {

    /** 主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名，非空 */
    private String username;

    /** 密码（BCrypt加密存储），非空 */
    private String password;

    /** 邮箱地址 */
    private String email;

    /** 头像URL */
    private String avatar;

    /** 手机号 */
    private String phone;

    /** 用户偏好（JSON格式，如 {"theme":"dark","defaultView":"week","notificationEnabled":true}） */
    private String preferences;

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
