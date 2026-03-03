package com.featureflags.service.impl;

import com.featureflags.cache.FlagCacheService;
import com.featureflags.dto.EvaluationDto;
import com.featureflags.entity.FlagEnvironment;
import com.featureflags.entity.TargetingRule;
import com.featureflags.enums.EvaluationReason;
import com.featureflags.repository.EnvironmentRepository;
import com.featureflags.repository.FlagEnvironmentRepository;
import com.featureflags.service.EvaluationService;
import com.featureflags.strategy.EvaluationContext;
import com.featureflags.strategy.RuleEvaluationStrategyRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EvaluationServiceImpl implements EvaluationService {

    private final FlagEnvironmentRepository flagEnvRepository;
    private final EnvironmentRepository environmentRepository;
    private final RuleEvaluationStrategyRegistry strategyRegistry;
    private final FlagCacheService cacheService;

    @Override
    public EvaluationDto.Response evaluateFlag(
            String flagKey, String environment, Map<String, Object> context, boolean track) {

        try {
            FlagEnvironment flagEnv = flagEnvRepository
                    .findByFlagKeyAndEnvironmentName(flagKey, environment)
                    .orElse(null);

            if (flagEnv == null) {
                return buildResponse(flagKey, false, null, EvaluationReason.FLAG_NOT_FOUND);
            }

            if (flagEnv.getFlag().isArchived()) {
                return buildResponse(flagKey, false, null, EvaluationReason.FLAG_ARCHIVED);
            }

            if (!flagEnv.isEnabled()) {
                return buildResponse(flagKey, false, null, EvaluationReason.FLAG_DISABLED);
            }

            EvaluationContext evalContext = EvaluationContext.fromMap(context);

            // 1. Check targeting rules (in priority order)
            List<TargetingRule> activeRules = flagEnv.getRules().stream()
                    .filter(TargetingRule::isEnabled)
                    .toList();

            for (TargetingRule rule : activeRules) {
                if (strategyRegistry.evaluate(rule, evalContext)) {
                    log.debug("Flag {} matched rule '{}' for context", flagKey, rule.getName());
                    String variant = rule.getVariantValue() != null
                            ? rule.getVariantValue()
                            : flagEnv.getVariantValue();
                    return buildResponse(flagKey, true, variant, EvaluationReason.TARGETING_RULE_MATCH);
                }
            }

            // 2. Rollout percentage evaluation (deterministic based on userId if available)
            if (flagEnv.getRolloutPercentage() > 0) {
                boolean inRollout = isInRollout(flagKey, evalContext, flagEnv.getRolloutPercentage());
                if (inRollout) {
                    return buildResponse(flagKey, true, flagEnv.getVariantValue(), EvaluationReason.ROLLOUT_MATCH);
                } else if (flagEnv.getRolloutPercentage() < 100) {
                    return buildResponse(flagKey, false, null, EvaluationReason.ROLLOUT_NO_MATCH);
                }
            }

            // 3. Full rollout (100%)
            if (flagEnv.getRolloutPercentage() == 100) {
                return buildResponse(flagKey, true, flagEnv.getVariantValue(), EvaluationReason.ROLLOUT_MATCH);
            }

            return buildResponse(flagKey, false, null, EvaluationReason.DEFAULT_VALUE);

        } catch (Exception e) {
            log.error("Error evaluating flag {} in environment {}: {}", flagKey, environment, e.getMessage(), e);
            return buildResponse(flagKey, false, null, EvaluationReason.ERROR);
        }
    }

    @Override
    public EvaluationDto.BulkResponse evaluateAllFlags(
            String environment, Map<String, Object> context, boolean track) {

        if (!environmentRepository.existsByName(environment)) {
            return EvaluationDto.BulkResponse.builder()
                    .environment(environment)
                    .flags(Map.of())
                    .evaluatedAt(Instant.now().toString())
                    .build();
        }

        List<FlagEnvironment> flagEnvs = flagEnvRepository.findAllEnabledByEnvironmentName(environment);

        Map<String, EvaluationDto.Response> results = new HashMap<>();
        for (FlagEnvironment flagEnv : flagEnvs) {
            String key = flagEnv.getFlag().getKey();
            EvaluationDto.Response response = evaluateFlag(key, environment, context, track);
            results.put(key, response);
        }

        return EvaluationDto.BulkResponse.builder()
                .environment(environment)
                .flags(results)
                .evaluatedAt(Instant.now().toString())
                .build();
    }

    /**
     * Deterministic rollout based on a hash of flagKey + userId.
     * Same user always gets same result for the same flag.
     */
    private boolean isInRollout(String flagKey, EvaluationContext context, int percentage) {
        if (context.getUserId() != null && !context.getUserId().isBlank()) {
            // Deterministic hash-based bucket assignment
            String hashInput = flagKey + ":" + context.getUserId();
            int hash = Math.abs(hashInput.hashCode());
            int bucket = hash % 100;
            return bucket < percentage;
        }
        // Random for anonymous users
        return ThreadLocalRandom.current().nextInt(100) < percentage;
    }

    private EvaluationDto.Response buildResponse(String flagKey, boolean enabled, String variant, EvaluationReason reason) {
        return EvaluationDto.Response.builder()
                .flagKey(flagKey)
                .enabled(enabled)
                .variant(variant)
                .reason(reason)
                .evaluatedAt(Instant.now().toString())
                .build();
    }
}
