package com.ai.digitallibrary.exception.resolver;

import com.ai.digitallibrary.exception.BadRequestException;
import com.ai.digitallibrary.exception.NotFoundException;
import com.ai.digitallibrary.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @Value("${spring.application.name}")
    private String serviceName;

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionDetails> handleValidation(MethodArgumentNotValidException ex, WebRequest request) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .toList();

        if (errors.isEmpty()) {
            errors = ex.getBindingResult()
                    .getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toList();
        }

        return buildResponse(HttpStatus.BAD_REQUEST, errors.getFirst(), ex.getMessage(), "request", request);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ExceptionDetails> handleBadRequest(BadRequestException ex, WebRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), ex.getLocalizedMessage(), ex.getParam(), request);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ExceptionDetails> handleNotFound(NotFoundException ex, WebRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), ex.getLocalizedMessage(), "resource", request);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ExceptionDetails> handleUnauthorized(Exception ex, WebRequest request) {
        return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage(), ex.getLocalizedMessage(), "Authorization", request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ExceptionDetails> handleForbidden(AccessDeniedException ex, WebRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage(), ex.getLocalizedMessage(), "Authorization", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionDetails> handleUnhandled(Exception ex, WebRequest request) {
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Something went wrong, please retry.",
                ex.getMessage(),
                "server",
                request
        );
    }

    private ResponseEntity<ExceptionDetails> buildResponse(
            HttpStatus status,
            String message,
            String details,
            String param,
            WebRequest request
    ) {
        ExceptionDetails exceptionDetails = ExceptionDetails.of(
                status.value(),
                message,
                details,
                request.getContextPath(),
                request.getDescription(false),
                param,
                serviceName
        );
        return ResponseEntity.status(status).body(exceptionDetails);
    }
}


