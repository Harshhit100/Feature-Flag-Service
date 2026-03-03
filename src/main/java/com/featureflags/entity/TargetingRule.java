package com.featureflags.entity;

import com.featureflags.enums.RuleOperator;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "targeting_rules")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TargetingRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flag_environment_id", nullable = false)
    private FlagEnvironment flagEnvironment;

    @Column(length = 255)
    private String name;

    @Column(nullable = false)
    private int priority = 0;

    @Column(name = "rule_type", nullable = false, length = 50)
    private String ruleType;

    @Column(length = 255)
    private String attribute;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private RuleOperator operator;

    @Column(columnDefinition = "TEXT[]")
    private String[] values;

    @Column(name = "variant_value", columnDefinition = "TEXT")
    private String variantValue;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }
}
