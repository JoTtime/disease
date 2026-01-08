package com.example.disease.client;

import com.example.disease.dto.ApiResponse;
import com.example.disease.dto.FarmerResponse;
import com.example.disease.dto.ProjectResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Feign client for communicating with the Farmer microservice
 * URL: http://localhost:8080/api/cooperative/farmers
 */
@FeignClient(
        name = "farmer-service",
        url = "${farmer.service.url}",
        path = "/cooperative/farmers"
)
public interface FarmerClient {

    /**
     * Get a specific farmer by ID
     * Endpoint: GET /cooperative/farmers/microservice/{id}
     */
    @GetMapping("/microservice/{id}")
    FarmerResponse getFarmerById(@PathVariable("id") Long farmerId);

    /**
     * Get all farmers for a cooperative (non-paginated)
     * Endpoint: GET /cooperative/farmers/microservice/all?cooperativeId={cooperativeId}
     */
    @GetMapping("/microservice/all")
    List<FarmerResponse> getAllFarmers(@RequestParam("cooperativeId") Long cooperativeId);

    /**
     * Search farmers with multiple criteria
     * Endpoint: GET /cooperative/farmers/microservice/search
     */
    @GetMapping("/microservice/search")
    List<FarmerResponse> searchFarmers(
            @RequestParam("cooperativeId") Long cooperativeId,
            @RequestParam(value = "searchTerm", required = false) String searchTerm,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "status", required = false) String status
    );

    /**
     * Get farmers by location
     * Endpoint: GET /cooperative/farmers/by-location
     */
    @GetMapping("/by-location")
    List<FarmerResponse> getFarmersByLocation(
            @RequestParam("cooperativeId") Long cooperativeId,
            @RequestParam("location") String location
    );

    /**
     * Get multiple farmers by IDs (batch request)
     * Endpoint: POST /cooperative/farmers/batch
     * Header: X-Cooperative-Id
     */
    @PostMapping("/batch")
    List<FarmerResponse> getFarmersByIds(
            @RequestBody List<Long> farmerIds,
            @RequestHeader("X-Cooperative-Id") Long cooperativeId
    );
}
