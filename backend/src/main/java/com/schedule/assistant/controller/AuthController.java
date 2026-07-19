// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/controller/AuthController.java ====================
package com.schedule.assistant.controller;

import com.schedule.assistant.common.Result;
import com.schedule.assistant.dto.LoginRequestDTO;
import com.schedule.assistant.dto.LoginVO;
import com.schedule.assistant.dto.RegisterRequestDTO;
import com.schedule.assistant.entity.User;
import com.schedule.assistant.config.TokenService;
import com.schedule.assistant.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final TokenService tokenService;

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@Valid @RequestBody RegisterRequestDTO request) {
        log.info("用户注册请求: username={}, email={}", request.getUsername(), request.getEmail());
        User user = userService.register(request.getUsername(), request.getEmail(), request.getPassword());
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getId());
        return Result.success("注册成功", data);
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequestDTO request) {
        log.info("用户登录请求: username={}", request.getUsername());
        LoginVO vo = userService.login(request.getUsername(), request.getPassword());
        tokenService.store(vo.getToken(), vo.getUserId());
        return Result.success("登录成功", vo);
    }

}