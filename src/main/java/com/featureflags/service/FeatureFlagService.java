package com.featureflags.service;

import com.featureflags.dto.*;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface FeatureFlagService {

    ApiResponse<FlagDto.Response> createFlag(FlagDto.CreateRequest request, String username);

    ApiResponse<FlagDto.Response> getFlag(String key);

    ApiResponse<PageResponse<FlagDto.SummaryResponse>> getAllFlags(
            String search, String project, Boolean archived, Pageable pageable);

    ApiResponse<FlagDto.Response> updateFlag(String key, FlagDto.UpdateRequest request, String username);

    ApiResponse<Void> archiveFlag(String key, String username);

    ApiResponse<Void> unarchiveFlag(String key, String username);

    ApiResponse<Void> deleteFlag(String key, String username);

    ApiResponse<FlagEnvironmentDto.Response> updateFlagEnvironment(
            String key, String environment, FlagEnvironmentDto.UpdateRequest request, String username);

    ApiResponse<FlagEnvironmentDto.Response> getFlagEnvironment(String key, String environment);
}
