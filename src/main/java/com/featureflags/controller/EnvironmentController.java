package com.featureflags.controller;

import com.featureflags.dto.ApiResponse;
import com.featureflags.dto.EnvironmentDto;
import com.featureflags.service.impl.EnvironmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/environments")
@RequiredArgsConstructor
@Tag(name = "Environments", description = "Environment management")
public class EnvironmentController {

    private final EnvironmentService environmentService;

    @GetMapping
    @Operation(summary = "Get all active environments")
    public ResponseEntity<ApiResponse<List<EnvironmentDto.Response>>> getAllEnvironments() {
        return ResponseEntity.ok(environmentService.getAllEnvironments());
    }

    @PostMapping
    @Operation(summary = "Create a new environment")
    public ResponseEntity<ApiResponse<EnvironmentDto.Response>> createEnvironment(
            @Valid @RequestBody EnvironmentDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(environmentService.createEnvironment(request));
    }

    @DeleteMapping("/{name}")
    @Operation(summary = "Deactivate an environment")
    public ResponseEntity<ApiResponse<Void>> deactivateEnvironment(@PathVariable String name) {
        return ResponseEntity.ok(environmentService.deactivateEnvironment(name));
    }
}
