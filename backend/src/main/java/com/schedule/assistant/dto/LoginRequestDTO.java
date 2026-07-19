// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/dto/LoginRequestDTO.java ====================
package com.schedule.assistant.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户登录请求 DTO
 */
@Data
public class LoginRequestDTO {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
