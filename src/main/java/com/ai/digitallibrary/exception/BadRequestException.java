package com.ai.digitallibrary.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
@Getter
public class BadRequestException extends BaseRuntimeException {

    String param;

    public BadRequestException(String message, String param, String... messageParamArray) {
        super(message, param, messageParamArray);
        this.param = param;
    }
}
