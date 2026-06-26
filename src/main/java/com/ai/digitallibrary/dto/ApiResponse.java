package com.ai.digitallibrary.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@AllArgsConstructor
@Getter
@Builder
public class ApiResponse<T>{

    private T data;
    private String error;
}
