package com.ai.digitallibrary.exception.resolver;


import java.sql.Timestamp;


public record ExceptionDetails(

        Timestamp timestamp,
        int statusCode,
        String message,
        String detailMessage,
        String basePath,
        String details,
        String param,
        String serviceName

){
    public static ExceptionDetails of(
            int statusCode,
            String message,
            String detailMessage,
            String basePath,
            String details,
            String param,
            String serviceName
    ) {
        return new ExceptionDetails(
                new Timestamp(System.currentTimeMillis()),
                statusCode,
                message,
                detailMessage,
                basePath,
                details,
                param,
                serviceName
        );
    }
}
