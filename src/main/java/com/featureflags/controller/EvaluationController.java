package com.featureflags.controller;

import com.featureflags.dto.ApiResponse;
import com.featureflags.dto.EvaluationDto;
import com.featureflags.service.EvaluationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/evaluate")
@RequiredArgsConstructor
@Tag(name = "Evaluation", description = "Feature flag evaluation (SDK endpoint)")
public class EvaluationController {

    private final EvaluationService evaluationService;

    @PostMapping("/{environment}/{flagKey}")
    @Operation(summary = "Evaluate a single feature flag for a given context")
    public ResponseEntity<ApiResponse<EvaluationDto.Response>> evaluate(
            @PathVariable String environment,
            @PathVariable String flagKey,
            @RequestBody(required = false) EvaluationDto.Request request) {

        var req = request != null ? request : new EvaluationDto.Request();
        EvaluationDto.Response result = evaluationService.evaluateFlag(
                flagKey, environment, req.getContext(), req.isTrack());

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping("/{environment}")
    @Operation(summary = "Evaluate all feature flags for a given environment and context")
    public ResponseEntity<ApiResponse<EvaluationDto.BulkResponse>> evaluateAll(
            @PathVariable String environment,
            @Valid @RequestBody EvaluationDto.BulkRequest request) {

        EvaluationDto.BulkResponse result = evaluationService.evaluateAllFlags(
                environment, request.getContext(), request.isTrack());

        return ResponseEntity.ok(ApiResponse.success(result));
    }
}
