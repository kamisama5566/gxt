package com.guangxi.guangxitravel.common;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiResponse<T> {

    private boolean success;
    private int code;
    private String message;
    private T data;

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, 200, "success", data);
    }

    public static ApiResponse<Void> success() {
        return new ApiResponse<>(true, 200, "success", null);
    }

    public static ApiResponse<Void> failure(int code, String message) {
        return new ApiResponse<>(false, code, message, null);
    }
}
