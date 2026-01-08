package com.example.disease.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectResponse {
    private Long id;
    private String cropName;
    private Double areaHa;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate plantingDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expectedHarvestDate;

    private String notes;
    private Long farmerId;
    private String farmerName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}