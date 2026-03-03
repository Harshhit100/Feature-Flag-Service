package com.featureflags.strategy;

import com.featureflags.entity.TargetingRule;

/**
 * Strategy interface for evaluating targeting rules.
 * Each implementation handles a specific type of rule evaluation.
 */
public interface RuleEvaluationStrategy {

    /**
     * Determine if this strategy supports the given rule type.
     */
    boolean supports(String ruleType);

    /**
     * Evaluate whether the rule matches for the given context.
     */
    boolean evaluate(TargetingRule rule, EvaluationContext context);
}
