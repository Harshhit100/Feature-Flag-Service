package com.featureflags.dto;

import com.featureflags.enums.AuditAction;
import lombok.*;

public final class AuditLogDto {

    private AuditLogDto() {}

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private String id;
        private String flagKey;
        private String flagName;
        private String environmentName;
        private String username;
        private AuditAction action;
        private String oldValue;
        private String newValue;
        private String comment;
        private String createdAt;
    }
}
