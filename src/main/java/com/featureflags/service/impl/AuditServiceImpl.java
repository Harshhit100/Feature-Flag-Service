package com.featureflags.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.featureflags.dto.ApiResponse;
import com.featureflags.dto.AuditLogDto;
import com.featureflags.dto.PageResponse;
import com.featureflags.entity.*;
import com.featureflags.enums.AuditAction;
import com.featureflags.repository.FlagAuditLogRepository;
import com.featureflags.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final FlagAuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(FeatureFlag flag, Environment environment, User user,
                    AuditAction action, Object oldValue, Object newValue, String comment) {
        try {
            FlagAuditLog auditLog = FlagAuditLog.builder()
                    .flag(flag)
                    .environment(environment)
                    .user(user)
                    .action(action)
                    .oldValue(toJson(oldValue))
                    .newValue(toJson(newValue))
                    .comment(comment)
                    .build();

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to save audit log for flag {} action {}: {}", flag.getKey(), action, e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<PageResponse<AuditLogDto.Response>> getFlagAuditLogs(
            UUID flagId, String action, Instant from, Instant to, Pageable pageable) {

        AuditAction auditAction = null;
        if (action != null) {
            try {
                auditAction = AuditAction.valueOf(action.toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Unknown audit action filter: {}", action);
            }
        }

        Page<FlagAuditLog> logs = auditLogRepository.findByFlagIdWithFilters(flagId, auditAction, from, to, pageable);
        Page<AuditLogDto.Response> mapped = logs.map(this::mapToResponse);
        return ApiResponse.success(PageResponse.of(mapped));
    }

    private AuditLogDto.Response mapToResponse(FlagAuditLog log) {
        return AuditLogDto.Response.builder()
                .id(log.getId().toString())
                .flagKey(log.getFlag().getKey())
                .flagName(log.getFlag().getName())
                .environmentName(log.getEnvironment() != null ? log.getEnvironment().getName() : null)
                .username(log.getUser() != null ? log.getUser().getUsername() : "system")
                .action(log.getAction())
                .oldValue(log.getOldValue())
                .newValue(log.getNewValue())
                .comment(log.getComment())
                .createdAt(log.getCreatedAt().toString())
                .build();
    }

    private String toJson(Object obj) {
        if (obj == null) return null;
        if (obj instanceof String s) return s;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
