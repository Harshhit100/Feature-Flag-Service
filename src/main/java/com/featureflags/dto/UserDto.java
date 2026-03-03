package com.featureflags.dto;

import com.featureflags.enums.UserRole;
import lombok.*;

public final class UserDto {

    private UserDto() {}

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private String id;
        private String username;
        private String email;
        private UserRole role;
        private String apiKey;
        private boolean active;
        private String createdAt;
    }
}
