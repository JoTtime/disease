
package com.example.disease.client;

import com.example.disease.dto.ApiResponse;
import com.example.disease.dto.ProjectResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Feign client for Project operations
 */
@FeignClient(
        name = "project-service",
        url = "${farmer.service.url}",
        path = "/v1/cooperatives/{cooperativeId}/farmers/{farmerId}/projects"
)
public interface ProjectClient {

    /**
     * Get all projects for a farmer
     * Endpoint: GET /api/v1/cooperatives/{cooperativeId}/farmers/{farmerId}/projects
     */
    @GetMapping
    ApiResponse<List<ProjectResponse>> getProjectsByFarmer(
            @PathVariable("cooperativeId") Long cooperativeId,
            @PathVariable("farmerId") Long farmerId
    );

    /**
     * Get a specific project by ID
     * Endpoint: GET /api/v1/cooperatives/{cooperativeId}/farmers/{farmerId}/projects/{projectId}
     */
    @GetMapping("/{projectId}")
    ApiResponse<ProjectResponse> getProjectById(
            @PathVariable("cooperativeId") Long cooperativeId,
            @PathVariable("farmerId") Long farmerId,
            @PathVariable("projectId") Long projectId
    );
}