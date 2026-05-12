package com.example.aichat.interceptor;

import com.example.aichat.exception.RateLimitException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final int MAX_REQUESTS_PER_MINUTE = 5;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Assume user id is parsed from JWT in the future, for now we can limit by IP or a mock user
        // Let's use IP address for rate limiting if user is not available, or JWT user id
        String ip = request.getRemoteAddr();
        String userId = (String) request.getAttribute("userId"); // Will be set by AuthInterceptor
        String key = "ratelimit:chat:" + (userId != null ? userId : ip);

        Long currentCount = redisTemplate.opsForValue().increment(key);
        if (currentCount == null) {
            currentCount = 1L;
        }

        if (currentCount == 1) {
            redisTemplate.expire(key, 1, TimeUnit.MINUTES);
        }

        if (currentCount > MAX_REQUESTS_PER_MINUTE) {
            throw new RateLimitException("请求过于频繁，请稍后再试");
        }

        return true;
    }
}
