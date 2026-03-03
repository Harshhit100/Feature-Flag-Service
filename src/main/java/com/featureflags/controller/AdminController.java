package com.featureflags.controller;

import com.featureflags.cache.FlagCacheService;
import com.featureflags.dto.ApiResponse;
import com.featureflags.dto.UserDto;
import com.featureflags.service.impl.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Admin-only operations")
public class AdminController {

    private final FlagCacheService cacheService;
    private final AuthService authService;

    @PostMapping("/cache/clear")
    @Operation(summary = "Clear all feature flag caches")
    public ResponseEntity<ApiResponse<Void>> clearCache() {
        cacheService.evictAllCaches();
        return ResponseEntity.ok(ApiResponse.success(null, "All caches cleared successfully"));
    }

    @GetMapping("/users")
    @Operation(summary = "Get all users")
    public ResponseEntity<ApiResponse<List<UserDto.Response>>> getAllUsers() {
        return ResponseEntity.ok(authService.getAllUsers());
    }

    @GetMapping("/stats")
    @Operation(summary = "Get system statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        Map<String, Object> stats = Map.of(
                "status", "operational",
                "timestamp", java.time.Instant.now().toString()
        );
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
