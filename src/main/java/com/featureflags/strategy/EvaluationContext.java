package com.featureflags.strategy;

import lombok.*;

import java.util.Collections;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationContext {

    private String userId;
    private String email;
    private String country;
    private String appVersion;
    private Map<String, Object> customAttributes;

    public Object getAttribute(String key) {
        return switch (key) {
            case "userId" -> userId;
            case "email" -> email;
            case "country" -> country;
            case "appVersion" -> appVersion;
            default -> customAttributes != null ? customAttributes.get(key) : null;
        };
    }

    public Map<String, Object> getCustomAttributes() {
        return customAttributes != null ? Collections.unmodifiableMap(customAttributes) : Collections.emptyMap();
    }

    public static EvaluationContext fromMap(Map<String, Object> map) {
        if (map == null) return new EvaluationContext();
        return EvaluationContext.builder()
                .userId(map.get("userId") != null ? map.get("userId").toString() : null)
                .email(map.get("email") != null ? map.get("email").toString() : null)
                .country(map.get("country") != null ? map.get("country").toString() : null)
                .appVersion(map.get("appVersion") != null ? map.get("appVersion").toString() : null)
                .customAttributes(map)
                .build();
    }
}
