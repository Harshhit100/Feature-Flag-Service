package com.featureflags.service;

import com.featureflags.dto.EvaluationDto;

import java.util.Map;

public interface EvaluationService {

    EvaluationDto.Response evaluateFlag(String flagKey, String environment, Map<String, Object> context, boolean track);

    EvaluationDto.BulkResponse evaluateAllFlags(String environment, Map<String, Object> context, boolean track);
}
