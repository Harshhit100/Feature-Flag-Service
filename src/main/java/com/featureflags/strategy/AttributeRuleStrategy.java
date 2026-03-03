package com.featureflags.strategy;

import com.featureflags.entity.TargetingRule;
import com.featureflags.enums.RuleOperator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

@Slf4j
@Component
public class AttributeRuleStrategy implements RuleEvaluationStrategy {

    @Override
    public boolean supports(String ruleType) {
        return "ATTRIBUTE".equalsIgnoreCase(ruleType);
    }

    @Override
    public boolean evaluate(TargetingRule rule, EvaluationContext context) {
        if (rule.getAttribute() == null || rule.getOperator() == null) {
            log.warn("Rule {} has null attribute or operator, skipping", rule.getId());
            return false;
        }

        Object attributeValue = context.getAttribute(rule.getAttribute());
        if (attributeValue == null) {
            return false;
        }

        String value = attributeValue.toString();
        List<String> ruleValues = rule.getValues() != null ? Arrays.asList(rule.getValues()) : List.of();

        return switch (rule.getOperator()) {
            case EQUALS -> ruleValues.stream().anyMatch(v -> v.equalsIgnoreCase(value));
            case NOT_EQUALS -> ruleValues.stream().noneMatch(v -> v.equalsIgnoreCase(value));
            case CONTAINS -> ruleValues.stream().anyMatch(value::contains);
            case NOT_CONTAINS -> ruleValues.stream().noneMatch(value::contains);
            case STARTS_WITH -> ruleValues.stream().anyMatch(value::startsWith);
            case ENDS_WITH -> ruleValues.stream().anyMatch(value::endsWith);
            case IN -> ruleValues.contains(value);
            case NOT_IN -> !ruleValues.contains(value);
            case GREATER_THAN -> compareNumeric(value, ruleValues, RuleOperator.GREATER_THAN);
            case LESS_THAN -> compareNumeric(value, ruleValues, RuleOperator.LESS_THAN);
            case GREATER_THAN_OR_EQUAL -> compareNumeric(value, ruleValues, RuleOperator.GREATER_THAN_OR_EQUAL);
            case LESS_THAN_OR_EQUAL -> compareNumeric(value, ruleValues, RuleOperator.LESS_THAN_OR_EQUAL);
            case REGEX_MATCH -> matchesRegex(value, ruleValues);
            case SEMVER_EQUAL, SEMVER_GREATER_THAN, SEMVER_LESS_THAN -> compareSemver(value, ruleValues, rule.getOperator());
        };
    }

    private boolean compareNumeric(String value, List<String> ruleValues, RuleOperator operator) {
        if (ruleValues.isEmpty()) return false;
        try {
            double dValue = Double.parseDouble(value);
            double dRuleValue = Double.parseDouble(ruleValues.get(0));
            return switch (operator) {
                case GREATER_THAN -> dValue > dRuleValue;
                case LESS_THAN -> dValue < dRuleValue;
                case GREATER_THAN_OR_EQUAL -> dValue >= dRuleValue;
                case LESS_THAN_OR_EQUAL -> dValue <= dRuleValue;
                default -> false;
            };
        } catch (NumberFormatException e) {
            log.debug("Cannot compare non-numeric value: {}", value);
            return false;
        }
    }

    private boolean matchesRegex(String value, List<String> ruleValues) {
        if (ruleValues.isEmpty()) return false;
        try {
            return Pattern.compile(ruleValues.get(0)).matcher(value).find();
        } catch (PatternSyntaxException e) {
            log.warn("Invalid regex pattern: {}", ruleValues.get(0));
            return false;
        }
    }

    private boolean compareSemver(String value, List<String> ruleValues, RuleOperator operator) {
        if (ruleValues.isEmpty()) return false;
        try {
            int[] v1 = parseSemver(value);
            int[] v2 = parseSemver(ruleValues.get(0));
            int comparison = compareSemverArrays(v1, v2);
            return switch (operator) {
                case SEMVER_EQUAL -> comparison == 0;
                case SEMVER_GREATER_THAN -> comparison > 0;
                case SEMVER_LESS_THAN -> comparison < 0;
                default -> false;
            };
        } catch (Exception e) {
            log.debug("Cannot compare semver values: {} vs {}", value, ruleValues.get(0));
            return false;
        }
    }

    private int[] parseSemver(String version) {
        String[] parts = version.replaceAll("[^0-9.]", "").split("\\.");
        return new int[]{
                parts.length > 0 ? Integer.parseInt(parts[0]) : 0,
                parts.length > 1 ? Integer.parseInt(parts[1]) : 0,
                parts.length > 2 ? Integer.parseInt(parts[2]) : 0
        };
    }

    private int compareSemverArrays(int[] v1, int[] v2) {
        for (int i = 0; i < 3; i++) {
            if (v1[i] != v2[i]) return Integer.compare(v1[i], v2[i]);
        }
        return 0;
    }
}
