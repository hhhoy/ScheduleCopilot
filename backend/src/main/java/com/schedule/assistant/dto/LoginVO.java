// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/dto/LoginVO.java ====================
package com.schedule.assistant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录响应 VO
 */
@Data
@AllArgsConstructor
public class LoginVO {

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 认证令牌 */
    private String token;

    /** 头像URL */
    private String avatar;
}
