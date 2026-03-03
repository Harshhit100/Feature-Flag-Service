package com.featureflags.dto;

import com.featureflags.enums.RuleOperator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

public final class TargetingRuleDto {

    private TargetingRuleDto() {}

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        private String name;

        private int priority;

        @NotBlank(message = "Rule type is required")
        private String ruleType;

        private String attribute;

        @NotNull(message = "Operator is required")
        private RuleOperator operator;

        private List<String> values;

        private String variantValue;

        private boolean enabled = true;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private String id;
        private String name;
        private int priority;
        private String ruleType;
        private String attribute;
        private RuleOperator operator;
        private List<String> values;
        private String variantValue;
        private boolean enabled;
        private String createdAt;
    }
}
