package com.featureflags.strategy;

import com.featureflags.entity.TargetingRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Registry that delegates evaluation to the appropriate strategy.
 * Uses Chain of Responsibility to find the first matching strategy.
 */
@Slf4j
@Component
public class RuleEvaluationStrategyRegistry {

    private final List<RuleEvaluationStrategy> strategies;

    public RuleEvaluationStrategyRegistry(List<RuleEvaluationStrategy> strategies) {
        this.strategies = strategies;
    }

    public boolean evaluate(TargetingRule rule, EvaluationContext context) {
        return strategies.stream()
                .filter(strategy -> strategy.supports(rule.getRuleType()))
                .findFirst()
                .map(strategy -> {
                    try {
                        return strategy.evaluate(rule, context);
                    } catch (Exception e) {
                        log.error("Error evaluating rule {} with strategy {}: {}",
                                rule.getId(), strategy.getClass().getSimpleName(), e.getMessage());
                        return false;
                    }
                })
                .orElseGet(() -> {
                    log.warn("No strategy found for rule type: {}", rule.getRuleType());
                    return false;
                });
    }
}
