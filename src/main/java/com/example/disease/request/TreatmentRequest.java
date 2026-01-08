package com.example.disease.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TreatmentRequest {

    @NotBlank(message = "Treatment name is required")
    @Size(min = 2, max = 100, message = "Treatment name must be between 2 and 100 characters")
    private String name;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @Size(max = 50, message = "Application method cannot exceed 50 characters")
    private String applicationMethod;

    @Size(max = 50, message = "Dosage cannot exceed 50 characters")
    private String dosage;

    @Size(max = 50, message = "Frequency cannot exceed 50 characters")
    private String frequency;

    @Size(max = 50, message = "Duration cannot exceed 50 characters")
    private String duration;

    @Size(max = 200, message = "Precautions cannot exceed 200 characters")
    private String precautions;

    private Double costEstimate;

    @Size(max = 100, message = "Recommended by cannot exceed 100 characters")
    private String recommendedBy;
}