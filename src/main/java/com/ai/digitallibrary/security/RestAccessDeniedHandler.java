package com.ai.digitallibrary.security;

import com.ai.digitallibrary.exception.resolver.ExceptionDetails;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final String serviceName;

    public RestAccessDeniedHandler(@Value("${spring.application.name}") String serviceName) {
        this.serviceName = serviceName;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException)
            throws IOException, ServletException {
        ExceptionDetails details = ExceptionDetails.of(
                HttpStatus.FORBIDDEN.value(),
                "Forbidden",
                accessDeniedException.getMessage(),
                request.getContextPath(),
                request.getRequestURI(),
                "Authorization",
                serviceName
        );

        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(toJson(details));
    }

    private String toJson(ExceptionDetails details) {
        return String.format(
                "{\"statusCode\":%d,\"message\":\"%s\",\"detailMessage\":\"%s\",\"serviceName\":\"%s\"}",
                details.statusCode(),
                sanitize(details.message()),
                sanitize(details.detailMessage()),
                sanitize(details.serviceName())
        );
    }

    private String sanitize(String value) {
        return value == null ? "" : value.replace("\"", "\\\"");
    }
}


