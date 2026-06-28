package com.ai.digitallibrary.security;

import com.ai.digitallibrary.exception.resolver.ExceptionDetails;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final String serviceName;

    public RestAuthenticationEntryPoint(@Value("${spring.application.name}") String serviceName) {
        this.serviceName = serviceName;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
            throws IOException, ServletException {
        ExceptionDetails details = ExceptionDetails.of(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                authException.getMessage(),
                request.getContextPath(),
                request.getRequestURI(),
                "Authorization",
                serviceName
        );

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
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


