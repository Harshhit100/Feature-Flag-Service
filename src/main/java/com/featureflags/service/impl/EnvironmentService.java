package com.featureflags.service.impl;

import com.featureflags.dto.ApiResponse;
import com.featureflags.dto.EnvironmentDto;
import com.featureflags.entity.Environment;
import com.featureflags.exception.ConflictException;
import com.featureflags.exception.ResourceNotFoundException;
import com.featureflags.repository.EnvironmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnvironmentService {

    private final EnvironmentRepository environmentRepository;

    public ApiResponse<List<EnvironmentDto.Response>> getAllEnvironments() {
        List<EnvironmentDto.Response> envs = environmentRepository.findAllByActiveTrueOrderByNameAsc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ApiResponse.success(envs);
    }

    @Transactional
    public ApiResponse<EnvironmentDto.Response> createEnvironment(EnvironmentDto.CreateRequest request) {
        if (environmentRepository.existsByName(request.getName())) {
            throw new ConflictException("Environment already exists: " + request.getName());
        }

        Environment env = Environment.builder()
                .name(request.getName().toLowerCase())
                .description(request.getDescription())
                .color(request.getColor() != null ? request.getColor() : "#007bff")
                .active(true)
                .build();

        env = environmentRepository.save(env);
        return ApiResponse.success(mapToResponse(env), "Environment created successfully");
    }

    @Transactional
    public ApiResponse<Void> deactivateEnvironment(String name) {
        Environment env = environmentRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Environment not found: " + name));
        env.setActive(false);
        environmentRepository.save(env);
        return ApiResponse.success(null, "Environment deactivated");
    }

    private EnvironmentDto.Response mapToResponse(Environment env) {
        return EnvironmentDto.Response.builder()
                .id(env.getId().toString())
                .name(env.getName())
                .description(env.getDescription())
                .color(env.getColor())
                .active(env.isActive())
                .createdAt(env.getCreatedAt() != null ? env.getCreatedAt().toString() : null)
                .build();
    }
}
