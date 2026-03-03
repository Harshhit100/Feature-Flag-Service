package com.featureflags.dto;

import com.featureflags.enums.FlagType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

public final class FlagDto {

    private FlagDto() {}

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {

        @NotBlank(message = "Flag key is required")
        @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9_\\-.]*$",
                message = "Flag key must start with a letter and contain only letters, numbers, underscores, hyphens, and dots")
        @Size(max = 255, message = "Flag key must not exceed 255 characters")
        private String key;

        @NotBlank(message = "Flag name is required")
        @Size(max = 255, message = "Flag name must not exceed 255 characters")
        private String name;

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        private String description;

        @NotNull(message = "Flag type is required")
        private FlagType flagType;

        private List<String> tags;

        @Size(max = 100, message = "Project name must not exceed 100 characters")
        private String project;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {

        @Size(max = 255, message = "Flag name must not exceed 255 characters")
        private String name;

        @Size(max = 2000)
        private String description;

        private List<String> tags;

        @Size(max = 100)
        private String project;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private String id;
        private String key;
        private String name;
        private String description;
        private FlagType flagType;
        private List<String> tags;
        private String project;
        private String ownerUsername;
        private boolean archived;
        private String createdAt;
        private String updatedAt;
        private List<FlagEnvironmentDto.Response> environments;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryResponse {
        private String id;
        private String key;
        private String name;
        private FlagType flagType;
        private List<String> tags;
        private String project;
        private boolean archived;
        private String createdAt;
    }
}
