package com.featureflags.enums;

public enum EvaluationReason {
    FLAG_NOT_FOUND,
    FLAG_ARCHIVED,
    FLAG_DISABLED,
    TARGETING_RULE_MATCH,
    ROLLOUT_MATCH,
    ROLLOUT_NO_MATCH,
    DEFAULT_VALUE,
    ERROR
}
