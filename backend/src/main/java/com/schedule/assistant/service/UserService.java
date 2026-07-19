package com.schedule.assistant.service;

import com.schedule.assistant.dto.LoginVO;
import com.schedule.assistant.entity.User;
import com.schedule.assistant.exception.BusinessException;
import com.schedule.assistant.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public User register(String username, String email, String password) {
        if (userMapper.selectByUsername(username) != null) {
            throw new BusinessException(409, "Username already exists");
        }
        if (userMapper.selectByEmail(email) != null) {
            throw new BusinessException(409, "Email already registered");
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        userMapper.insert(user);
        log.info("User registered: id={}, username={}", user.getId(), username);
        return user;
    }

    public LoginVO login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        log.info("Login attempt: username={}", username);
        boolean matched = passwordEncoder.matches(password, user.getPassword());
        if (user == null || !matched) {
            throw new BusinessException(401, "Incorrect username or password");
        }
        String token = UUID.randomUUID().toString();
        return new LoginVO(user.getId(), user.getUsername(), token, user.getAvatar());
    }
}
