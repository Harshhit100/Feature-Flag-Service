package com.featureflags.dto;

import com.featureflags.enums.EvaluationReason;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.List;
import java.util.Map;

public final class EvaluationDto {

    private EvaluationDto() {}

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private Map<String, Object> context;
        private boolean track = false;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private String flagKey;
        private boolean enabled;
        private String variant;
        private EvaluationReason reason;
        private String evaluatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkRequest {
        @NotBlank
        private String environment;
        private Map<String, Object> context;
        private boolean track = false;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkResponse {
        private String environment;
        private Map<String, Response> flags;
        private String evaluatedAt;
    }
}
