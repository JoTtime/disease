package com.example.disease.dto;

import com.example.disease.Entity.DiseaseReport;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiseaseReportRequest {

    @NotNull(message = "Farmer ID is required")
    private Long farmerId;

    private Long projectId;

    @NotBlank(message = "Disease name is required")
    @Size(max = 100, message = "Disease name must not exceed 100 characters")
    private String diseaseName;

    @NotBlank(message = "Symptoms description is required")
    private String symptoms;

    @NotNull(message = "Severity is required")
    private DiseaseReport.Severity severity;

    @NotNull(message = "Affected area is required")
    @DecimalMin(value = "0.01", message = "Affected area must be greater than 0")
    private Double affectedArea;

    @NotBlank(message = "Location is required")
    private String location;

    private CoordinatesRequest coordinates;

    private String recommendations;

    private String preventiveMeasures;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateReported;
}