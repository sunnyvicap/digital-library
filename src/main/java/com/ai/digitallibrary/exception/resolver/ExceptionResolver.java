package com.ai.digitallibrary.exception.resolver;


import com.ai.digitallibrary.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;

import java.util.List;
import java.util.stream.Collectors;

@RestController
public class ExceptionResolver {

    @Value("${spring.application.name}")
    private String serviceName;

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex, WebRequest request) {
        ExceptionDetails exceptionDetails = buildExceptionDetails(HttpStatus.BAD_REQUEST, ex, request);
        return ResponseEntity.badRequest().body(exceptionDetails);
    }

    @ExceptionHandler(BadRequestException.class)
    public final ResponseEntity<ExceptionDetails> handleException(BadRequestException ex, WebRequest webRequest) {
        ExceptionDetails exceptionDetails = buildExceptionDetails(HttpStatus.BAD_REQUEST, ex, webRequest);
        return ResponseEntity.badRequest().body(exceptionDetails);
    }


    private <T> ExceptionDetails buildExceptionDetails(HttpStatus httpStatus, T ex, WebRequest webRequest) {

        List<String> errors = List.of();
        String prameters = null;
        String detailMessage = null;

        if (ex instanceof MethodArgumentNotValidException notValidException) {
            errors = notValidException.getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .collect(Collectors.toList());

            if (errors.isEmpty()) {

                errors = notValidException.getBindingResult()
                        .getAllErrors()
                        .stream()
                        .map(DefaultMessageSourceResolvable::getDefaultMessage)
                        .toList();
            }

            prameters = notValidException
                    .getParameter().getParameterName();
        } else if (ex instanceof BadRequestException badRequestException) {

            errors = List.of(badRequestException.getMessage());
            prameters = badRequestException.getParam();
            detailMessage = badRequestException.getLocalizedMessage();
            
        }

        return ExceptionDetails.of(
                httpStatus.value(),
                errors.isEmpty() ? "Something went wrong, Please retry." : errors.getFirst(),
                detailMessage,
                webRequest.getContextPath(),
                webRequest.getDescription(false),
                prameters,
                serviceName);

    }
}
