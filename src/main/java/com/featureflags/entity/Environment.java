package com.featureflags.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "environments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Environment extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 10)
    private String color;

    @Column(nullable = false)
    private boolean active = true;
}
