package com.schedule.assistant.config;

import com.schedule.assistant.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenService {
    private final ConcurrentHashMap<String, Long> tokenStore = new ConcurrentHashMap<>();

    public void store(String token, Long userId) {
        tokenStore.put(token, userId);
    }

    public void remove(String token) {
        tokenStore.remove(token);
    }

    public Long getCurrentUserId() {
        HttpServletRequest request = getRequest();
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new BusinessException(401, "鏈櫥褰?);
        }
        String token = auth.substring(7);
        Long userId = tokenStore.get(token);
        if (userId == null) {
            throw new BusinessException(401, "Login expired, please login again");
        }
        return userId;
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) throw new BusinessException(401, "Request context not available");
        return attrs.getRequest();
    }
}

