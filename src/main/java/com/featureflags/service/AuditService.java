package com.featureflags.service;

import com.featureflags.dto.ApiResponse;
import com.featureflags.dto.AuditLogDto;
import com.featureflags.dto.PageResponse;
import com.featureflags.entity.FeatureFlag;
import com.featureflags.entity.User;
import com.featureflags.entity.Environment;
import com.featureflags.enums.AuditAction;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.UUID;

public interface AuditService {

    void log(FeatureFlag flag, Environment environment, User user,
             AuditAction action, Object oldValue, Object newValue, String comment);

    ApiResponse<PageResponse<AuditLogDto.Response>> getFlagAuditLogs(
            UUID flagId, String action, Instant from, Instant to, Pageable pageable);
}
