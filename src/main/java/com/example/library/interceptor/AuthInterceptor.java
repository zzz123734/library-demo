package com.example.library.interceptor;

import com.example.library.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 拦截器示例：校验请求头 X-User-Id，模拟简单鉴权
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String ATTR_USER_ID = "currentUserId";

    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String userIdHeader = request.getHeader(HEADER_USER_ID);
        if (userIdHeader == null || userIdHeader.isBlank()) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED, 401, "缺少请求头 X-User-Id");
            return false;
        }
        try {
            long userId = Long.parseLong(userIdHeader.trim());
            if (userId <= 0) {
                writeError(response, HttpServletResponse.SC_BAD_REQUEST, 400, "X-User-Id 必须为正整数");
                return false;
            }
            request.setAttribute(ATTR_USER_ID, userId);
            return true;
        } catch (NumberFormatException e) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, 400, "X-User-Id 格式无效");
            return false;
        }
    }

    private void writeError(HttpServletResponse response, int httpStatus, int code, String message)
            throws Exception {
        response.setStatus(httpStatus);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.fail(code, message)));
    }
}
