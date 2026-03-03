package com.featureflags.enums;

public enum RuleOperator {
    EQUALS,
    NOT_EQUALS,
    CONTAINS,
    NOT_CONTAINS,
    STARTS_WITH,
    ENDS_WITH,
    IN,
    NOT_IN,
    GREATER_THAN,
    LESS_THAN,
    GREATER_THAN_OR_EQUAL,
    LESS_THAN_OR_EQUAL,
    REGEX_MATCH,
    SEMVER_EQUAL,
    SEMVER_GREATER_THAN,
    SEMVER_LESS_THAN
}
