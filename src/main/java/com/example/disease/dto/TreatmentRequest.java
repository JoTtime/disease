package com.example.disease.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TreatmentRequest {

    @NotBlank(message = "Treatment name is required")
    @Size(max = 200, message = "Treatment name must not exceed 200 characters")
    private String name;

    private String description;

    private String applicationMethod;

    private String dosage;

    private String frequency;

    private String duration;

    private String precautions;

    @DecimalMin(value = "0.0", message = "Cost must be non-negative")
    private Double costEstimate;

    private String recommendedBy;
}
