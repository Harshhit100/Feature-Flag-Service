package com.featureflags.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.util.List;

public final class FlagEnvironmentDto {

    private FlagEnvironmentDto() {}

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private Boolean enabled;

        @Min(value = 0, message = "Rollout percentage must be between 0 and 100")
        @Max(value = 100, message = "Rollout percentage must be between 0 and 100")
        private Integer rolloutPercentage;

        private String variantValue;

        @Valid
        private List<TargetingRuleDto.Request> rules;

        private String comment;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private String id;
        private String environmentId;
        private String environmentName;
        private String environmentColor;
        private boolean enabled;
        private int rolloutPercentage;
        private String variantValue;
        private List<TargetingRuleDto.Response> rules;
        private String updatedAt;
        private String updatedByUsername;
    }
}
