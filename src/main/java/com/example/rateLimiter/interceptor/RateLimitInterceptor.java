package com.example.rateLimiter.interceptor;

import com.example.rateLimiter.annotation.RateLimit;
import com.example.rateLimiter.service.RateLimiterService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import java.util.Map;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {
    private final RateLimiterService rateLimiterService;

    public RateLimitInterceptor(RateLimiterService rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if(!(handler instanceof HandlerMethod handlerMethod)){
            return true;
        }

        RateLimit rateLimit = handlerMethod.getMethodAnnotation(RateLimit.class);
        System.out.println("Annotation found: " + (rateLimit != null));
        if(rateLimit == null)
            return true; // No rate Limit applied

        int limit = rateLimit.request();
        int duration = rateLimit.duration();

        String userId = extractUserId(request);
        System.out.println("Extracted ID: '" + userId + "'");

        String key = buildKey(userId, request);

        boolean allowed = rateLimiterService.allowRequest(key, limit, duration);

        if(!allowed){
            response.setStatus(429);
            response.getWriter().write("Too many requests");
            return false;
        }

        return true;
    }

    private String extractUserId(HttpServletRequest request){
        Map<String, String> pathVariables = (Map<String, String>) request
                .getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);

        if (pathVariables != null && pathVariables.containsKey("id")) {
            return pathVariables.get("id");
        }

        return "";
    }

    private String buildKey(String userId, HttpServletRequest request){
        return "rate_limit:user:" + userId + ":" + request.getRequestURI();
    }
}
