package com.ai.digitallibrary.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class NotFoundException extends BaseRuntimeException {
    public NotFoundException(String message, String param, String... messageParamArray) {
        super(message, param, messageParamArray);
    }
}
