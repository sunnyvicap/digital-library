package com.ai.digitallibrary.exception;

import lombok.Getter;
import org.springframework.util.StringUtils;

import java.text.MessageFormat;

@Getter
public abstract class BaseRuntimeException extends RuntimeException {
    private final String param;

    public BaseRuntimeException(String message, String param, String[] messageParamArray) {
        super((messageParamArray != null && messageParamArray.length > 0)
                ?
                MessageFormat.format(
                        StringUtils.replace(message, "'", "''"),
                        (Object[]) messageParamArray)
                :
                message
        );
        this.param = param;
    }
}
