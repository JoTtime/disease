package com.example.disease.request;

import com.example.disease.dto.CoordinatesRequest;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiseaseReportRequest {

    @NotNull(message = "Farmer ID is required")
    private Long farmerId;

    private Long projectId;

    @NotBlank(message = "Disease name is required")
    @Size(min = 2, max = 100, message = "Disease name must be between 2 and 100 characters")
    private String diseaseName;

    @NotBlank(message = "Symptoms description is required")
    @Size(min = 10, max = 1000, message = "Symptoms must be between 10 and 1000 characters")
    private String symptoms;

    @NotBlank(message = "Severity level is required")
    private String severity; // low, medium, high, critical

    @NotNull(message = "Affected area is required")
    @Min(value = 0, message = "Affected area must be greater than 0")
    private Double affectedArea;

    private LocalDateTime dateReported;

    @NotBlank(message = "Location is required")
    @Size(max = 200, message = "Location cannot exceed 200 characters")
    private String location;

    private CoordinatesRequest coordinates;

    private String status;

    @Size(max = 500, message = "Recommendations cannot exceed 500 characters")
    private String recommendations;

    @Size(max = 500, message = "Preventive measures cannot exceed 500 characters")
    private String preventiveMeasures;
}