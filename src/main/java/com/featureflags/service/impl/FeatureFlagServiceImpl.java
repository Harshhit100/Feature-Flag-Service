package com.featureflags.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.featureflags.cache.FlagCacheService;
import com.featureflags.dto.*;
import com.featureflags.entity.*;
import com.featureflags.enums.AuditAction;
import com.featureflags.exception.*;
import com.featureflags.repository.*;
import com.featureflags.service.AuditService;
import com.featureflags.service.FeatureFlagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeatureFlagServiceImpl implements FeatureFlagService {

    private final FeatureFlagRepository flagRepository;
    private final EnvironmentRepository environmentRepository;
    private final FlagEnvironmentRepository flagEnvRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final FlagCacheService cacheService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public ApiResponse<FlagDto.Response> createFlag(FlagDto.CreateRequest request, String username) {
        if (flagRepository.existsByKey(request.getKey())) {
            throw new ConflictException("Feature flag with key '" + request.getKey() + "' already exists");
        }

        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        FeatureFlag flag = FeatureFlag.builder()
                .key(request.getKey())
                .name(request.getName())
                .description(request.getDescription())
                .flagType(request.getFlagType())
                .tags(request.getTags() != null ? request.getTags().stream().toList() : null)
                .project(request.getProject())
                .owner(owner)
                .archived(false)
                .build();

        flag = flagRepository.save(flag);

        // Create FlagEnvironment entries for all active environments
        List<Environment> environments = environmentRepository.findAllByActiveTrueOrderByNameAsc();
        for (Environment env : environments) {
            FlagEnvironment flagEnv = FlagEnvironment.builder()
                    .flag(flag)
                    .environment(env)
                    .enabled(false)
                    .rolloutPercentage(0)
                    .build();
            flagEnvRepository.save(flagEnv);
        }

        auditService.log(flag, null, owner, AuditAction.FLAG_CREATED, null, toJson(flag), null);

        log.info("Feature flag created: {} by {}", request.getKey(), username);
        return ApiResponse.success(mapToResponse(flag), "Feature flag created successfully");
    }

    @Override
    public ApiResponse<FlagDto.Response> getFlag(String key) {
        FeatureFlag flag = flagRepository.findByKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("Feature flag not found: " + key));
        return ApiResponse.success(mapToResponse(flag));
    }

    @Override
    public ApiResponse<PageResponse<FlagDto.SummaryResponse>> getAllFlags(
            String search, String project, Boolean archived, Pageable pageable) {
        Page<FeatureFlag> page = flagRepository.findAllWithFilters(search, project, archived, pageable);
        Page<FlagDto.SummaryResponse> mappedPage = page.map(this::mapToSummary);
        return ApiResponse.success(PageResponse.of(mappedPage));
    }

    @Override
    @Transactional
    public ApiResponse<FlagDto.Response> updateFlag(String key, FlagDto.UpdateRequest request, String username) {
        FeatureFlag flag = flagRepository.findByKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("Feature flag not found: " + key));

        String oldJson = toJson(flag);

        if (request.getName() != null) flag.setName(request.getName());
        if (request.getDescription() != null) flag.setDescription(request.getDescription());
        if (request.getTags() != null) flag.setTags(request.getTags().stream().toList());
        if (request.getProject() != null) flag.setProject(request.getProject());

        flag = flagRepository.save(flag);
        cacheService.evictFlagCache(key);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        auditService.log(flag, null, user, AuditAction.FLAG_UPDATED, oldJson, toJson(flag), null);

        return ApiResponse.success(mapToResponse(flag), "Feature flag updated successfully");
    }

    @Override
    @Transactional
    public ApiResponse<Void> archiveFlag(String key, String username) {
        FeatureFlag flag = flagRepository.findByKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("Feature flag not found: " + key));

        if (flag.isArchived()) {
            throw new BusinessRuleException("Flag is already archived");
        }

        flag.setArchived(true);
        flagRepository.save(flag);
        cacheService.evictFlagCache(key);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        auditService.log(flag, null, user, AuditAction.FLAG_ARCHIVED, null, null, null);

        return ApiResponse.success(null, "Feature flag archived successfully");
    }

    @Override
    @Transactional
    public ApiResponse<Void> unarchiveFlag(String key, String username) {
        FeatureFlag flag = flagRepository.findByKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("Feature flag not found: " + key));

        if (!flag.isArchived()) {
            throw new BusinessRuleException("Flag is not archived");
        }

        flag.setArchived(false);
        flagRepository.save(flag);
        cacheService.evictFlagCache(key);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        auditService.log(flag, null, user, AuditAction.FLAG_UNARCHIVED, null, null, null);

        return ApiResponse.success(null, "Feature flag unarchived successfully");
    }

    @Override
    @Transactional
    public ApiResponse<Void> deleteFlag(String key, String username) {
        FeatureFlag flag = flagRepository.findByKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("Feature flag not found: " + key));

        if (!flag.isArchived()) {
            throw new BusinessRuleException("Flag must be archived before deletion");
        }

        flagRepository.delete(flag);
        cacheService.evictFlagCache(key);

        log.info("Feature flag deleted: {} by {}", key, username);
        return ApiResponse.success(null, "Feature flag deleted successfully");
    }

    @Override
    @Transactional
    public ApiResponse<FlagEnvironmentDto.Response> updateFlagEnvironment(
            String key, String environment, FlagEnvironmentDto.UpdateRequest request, String username) {

        FeatureFlag flag = flagRepository.findByKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("Feature flag not found: " + key));

        if (flag.isArchived()) {
            throw new BusinessRuleException("Cannot update archived flag");
        }

        Environment env = environmentRepository.findByName(environment)
                .orElseThrow(() -> new ResourceNotFoundException("Environment not found: " + environment));

        FlagEnvironment flagEnv = flagEnvRepository.findByFlagIdAndEnvironmentId(flag.getId(), env.getId())
                .orElseGet(() -> FlagEnvironment.builder()
                        .flag(flag)
                        .environment(env)
                        .enabled(false)
                        .rolloutPercentage(0)
                        .build());

        String oldJson = toJson(flagEnv);
        AuditAction auditAction = null;

        if (request.getEnabled() != null) {
            flagEnv.setEnabled(request.getEnabled());
            auditAction = request.getEnabled() ? AuditAction.FLAG_ENABLED : AuditAction.FLAG_DISABLED;
        }
        if (request.getRolloutPercentage() != null) {
            flagEnv.setRolloutPercentage(request.getRolloutPercentage());
            auditAction = AuditAction.ROLLOUT_UPDATED;
        }
        if (request.getVariantValue() != null) {
            flagEnv.setVariantValue(request.getVariantValue());
            auditAction = AuditAction.VARIANT_UPDATED;
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        flagEnv.setUpdatedBy(user);

        // Replace rules if provided
        if (request.getRules() != null) {
            flagEnv.getRules().clear();
            request.getRules().forEach(ruleReq -> {
                TargetingRule rule = TargetingRule.builder()
                        .flagEnvironment(flagEnv)
                        .name(ruleReq.getName())
                        .priority(ruleReq.getPriority())
                        .ruleType(ruleReq.getRuleType())
                        .attribute(ruleReq.getAttribute())
                        .operator(ruleReq.getOperator())
                        .values(ruleReq.getValues() != null ? ruleReq.getValues().toArray(new String[0]) : null)
                        .variantValue(ruleReq.getVariantValue())
                        .enabled(ruleReq.isEnabled())
                        .build();
                flagEnv.getRules().add(rule);
            });
            auditAction = AuditAction.RULE_UPDATED;
        }

        FlagEnvironment saved = flagEnvRepository.save(flagEnv);
        cacheService.evictFlagEnvironmentCache(key, environment);

        if (auditAction != null) {
            auditService.log(flag, env, user, auditAction, oldJson, toJson(saved), request.getComment());
        }

        return ApiResponse.success(mapToEnvResponse(saved), "Flag environment updated successfully");
    }

    @Override
    public ApiResponse<FlagEnvironmentDto.Response> getFlagEnvironment(String key, String environment) {
        FlagEnvironment flagEnv = flagEnvRepository.findByFlagKeyAndEnvironmentName(key, environment)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Flag environment not found for flag: " + key + ", environment: " + environment));
        return ApiResponse.success(mapToEnvResponse(flagEnv));
    }

    // --- Mapping helpers ---

    private FlagDto.Response mapToResponse(FeatureFlag flag) {
        List<FlagEnvironment> envs = flagEnvRepository.findAllByFlagIdWithRules(flag.getId());
        return FlagDto.Response.builder()
                .id(flag.getId().toString())
                .key(flag.getKey())
                .name(flag.getName())
                .description(flag.getDescription())
                .flagType(flag.getFlagType())
                .tags(flag.getTags() != null ? flag.getTags() : List.of())
                .project(flag.getProject())
                .ownerUsername(flag.getOwner() != null ? flag.getOwner().getUsername() : null)
                .archived(flag.isArchived())
                .createdAt(flag.getCreatedAt() != null ? flag.getCreatedAt().toString() : null)
                .updatedAt(flag.getUpdatedAt() != null ? flag.getUpdatedAt().toString() : null)
                .environments(envs.stream().map(this::mapToEnvResponse).collect(Collectors.toList()))
                .build();
    }

    private FlagDto.SummaryResponse mapToSummary(FeatureFlag flag) {
        return FlagDto.SummaryResponse.builder()
                .id(flag.getId().toString())
                .key(flag.getKey())
                .name(flag.getName())
                .flagType(flag.getFlagType())
                .tags(flag.getTags() != null ? flag.getTags() : List.of())
                .project(flag.getProject())
                .archived(flag.isArchived())
                .createdAt(flag.getCreatedAt() != null ? flag.getCreatedAt().toString() : null)
                .build();
    }

    private FlagEnvironmentDto.Response mapToEnvResponse(FlagEnvironment fe) {
        return FlagEnvironmentDto.Response.builder()
                .id(fe.getId().toString())
                .environmentId(fe.getEnvironment().getId().toString())
                .environmentName(fe.getEnvironment().getName())
                .environmentColor(fe.getEnvironment().getColor())
                .enabled(fe.isEnabled())
                .rolloutPercentage(fe.getRolloutPercentage())
                .variantValue(fe.getVariantValue())
                .rules(fe.getRules().stream().map(this::mapToRuleResponse).collect(Collectors.toList()))
                .updatedAt(fe.getUpdatedAt() != null ? fe.getUpdatedAt().toString() : null)
                .updatedByUsername(fe.getUpdatedBy() != null ? fe.getUpdatedBy().getUsername() : null)
                .build();
    }

    private TargetingRuleDto.Response mapToRuleResponse(TargetingRule rule) {
        return TargetingRuleDto.Response.builder()
                .id(rule.getId().toString())
                .name(rule.getName())
                .priority(rule.getPriority())
                .ruleType(rule.getRuleType())
                .attribute(rule.getAttribute())
                .operator(rule.getOperator())
                .values(rule.getValues() != null ? Arrays.asList(rule.getValues()) : List.of())
                .variantValue(rule.getVariantValue())
                .enabled(rule.isEnabled())
                .createdAt(rule.getCreatedAt() != null ? rule.getCreatedAt().toString() : null)
                .build();
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
