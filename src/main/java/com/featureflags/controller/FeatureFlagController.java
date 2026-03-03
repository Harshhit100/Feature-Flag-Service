package com.featureflags.controller;

import com.featureflags.dto.*;
import com.featureflags.service.AuditService;
import com.featureflags.service.FeatureFlagService;
import com.featureflags.repository.FeatureFlagRepository;
import com.featureflags.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/flags")
@RequiredArgsConstructor
@Tag(name = "Feature Flags", description = "Feature flag management")
@SecurityRequirement(name = "bearerAuth")
public class FeatureFlagController {

    private final FeatureFlagService flagService;
    private final AuditService auditService;
    private final FeatureFlagRepository flagRepository;

    @PostMapping
    @Operation(summary = "Create a new feature flag")
    public ResponseEntity<ApiResponse<FlagDto.Response>> createFlag(
            @Valid @RequestBody FlagDto.CreateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(flagService.createFlag(request, userDetails.getUsername()));
    }

    @GetMapping
    @Operation(summary = "Get all feature flags with filtering and pagination")
    public ResponseEntity<ApiResponse<PageResponse<FlagDto.SummaryResponse>>> getAllFlags(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String project,
            @RequestParam(required = false) Boolean archived,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        return ResponseEntity.ok(
                flagService.getAllFlags(search, project, archived, PageRequest.of(page, size, sort)));
    }

    @GetMapping("/{key}")
    @Operation(summary = "Get a feature flag by key")
    public ResponseEntity<ApiResponse<FlagDto.Response>> getFlag(@PathVariable String key) {
        return ResponseEntity.ok(flagService.getFlag(key));
    }

    @PutMapping("/{key}")
    @Operation(summary = "Update a feature flag")
    public ResponseEntity<ApiResponse<FlagDto.Response>> updateFlag(
            @PathVariable String key,
            @Valid @RequestBody FlagDto.UpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(flagService.updateFlag(key, request, userDetails.getUsername()));
    }

    @PostMapping("/{key}/archive")
    @Operation(summary = "Archive a feature flag")
    public ResponseEntity<ApiResponse<Void>> archiveFlag(
            @PathVariable String key,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(flagService.archiveFlag(key, userDetails.getUsername()));
    }

    @PostMapping("/{key}/unarchive")
    @Operation(summary = "Unarchive a feature flag")
    public ResponseEntity<ApiResponse<Void>> unarchiveFlag(
            @PathVariable String key,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(flagService.unarchiveFlag(key, userDetails.getUsername()));
    }

    @DeleteMapping("/{key}")
    @Operation(summary = "Delete a feature flag (must be archived first)")
    public ResponseEntity<ApiResponse<Void>> deleteFlag(
            @PathVariable String key,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(flagService.deleteFlag(key, userDetails.getUsername()));
    }

    @PatchMapping("/{key}/environments/{environment}")
    @Operation(summary = "Update flag state for a specific environment")
    public ResponseEntity<ApiResponse<FlagEnvironmentDto.Response>> updateFlagEnvironment(
            @PathVariable String key,
            @PathVariable String environment,
            @Valid @RequestBody FlagEnvironmentDto.UpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                flagService.updateFlagEnvironment(key, environment, request, userDetails.getUsername()));
    }

    @GetMapping("/{key}/environments/{environment}")
    @Operation(summary = "Get flag state for a specific environment")
    public ResponseEntity<ApiResponse<FlagEnvironmentDto.Response>> getFlagEnvironment(
            @PathVariable String key,
            @PathVariable String environment) {
        return ResponseEntity.ok(flagService.getFlagEnvironment(key, environment));
    }

    @GetMapping("/{key}/audit")
    @Operation(summary = "Get audit log for a feature flag")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogDto.Response>>> getFlagAuditLog(
            @PathVariable String key,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        UUID flagId = flagRepository.findByKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("Flag not found: " + key))
                .getId();

        return ResponseEntity.ok(
                auditService.getFlagAuditLogs(flagId, action, from, to, PageRequest.of(page, size)));
    }
}
