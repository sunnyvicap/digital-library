package com.ai.digitallibrary.exception;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class UnauthorizedException extends BaseRuntimeException {
    public UnauthorizedException(String message, String param, String... messageParamArray) {
        super(message, param, messageParamArray);
    }
}
