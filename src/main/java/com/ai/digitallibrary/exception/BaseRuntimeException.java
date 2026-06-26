package com.ai.digitallibrary.exception;

import org.springframework.util.StringUtils;

import java.text.MessageFormat;

public abstract class BaseRuntimeException extends RuntimeException {
    String param;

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
