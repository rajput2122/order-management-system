package com.example.demo.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@Builder
public class ApiResponse<T> {

    private T data;
    private ErrorBody error;
    private MetaBody meta;

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .data(data)
                .meta(MetaBody.now())
                .build();
    }

    public static <T> ApiResponse<T> error(String code, String message) {
        return ApiResponse.<T>builder()
                .error(ErrorBody.of(code, message))
                .meta(MetaBody.now())
                .build();
    }

    @Data
    @Builder
    public static class ErrorBody {
        private String code;
        private String message;
        private List<FieldError> details;

        public static ErrorBody of(String code, String message) {
            return ErrorBody.builder().code(code).message(message).build();
        }
    }

    @Data
    @Builder
    public static class FieldError {
        private String field;
        private String message;
    }

    @Data
    @Builder
    public static class MetaBody {
        private Instant timestamp;

        public static MetaBody now() {
            return MetaBody.builder().timestamp(Instant.now()).build();
        }
    }
}
