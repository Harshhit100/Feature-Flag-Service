package com.featureflags.strategy;

import com.featureflags.entity.TargetingRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * Handles targeting rules of type "SEGMENT".
 * Allows targeting specific lists of user IDs or emails.
 */
@Slf4j
@Component
public class SegmentRuleStrategy implements RuleEvaluationStrategy {

    @Override
    public boolean supports(String ruleType) {
        return "SEGMENT".equalsIgnoreCase(ruleType);
    }

    @Override
    public boolean evaluate(TargetingRule rule, EvaluationContext context) {
        if (rule.getValues() == null || rule.getValues().length == 0) {
            return false;
        }

        List<String> segment = Arrays.asList(rule.getValues());

        // Check userId first
        if (context.getUserId() != null && segment.contains(context.getUserId())) {
            return true;
        }

        // Check email
        if (context.getEmail() != null && segment.contains(context.getEmail())) {
            return true;
        }

        return false;
    }
}
