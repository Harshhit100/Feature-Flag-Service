package com.featureflags.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

public final class EnvironmentDto {

    private EnvironmentDto() {}

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank
        @Size(max = 100)
        @Pattern(regexp = "^[a-z][a-z0-9_-]*$",
                message = "Environment name must be lowercase, start with a letter, and contain only letters, numbers, underscores, and hyphens")
        private String name;

        @Size(max = 500)
        private String description;

        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Color must be a valid hex color code")
        private String color;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private String id;
        private String name;
        private String description;
        private String color;
        private boolean active;
        private String createdAt;
    }
}
