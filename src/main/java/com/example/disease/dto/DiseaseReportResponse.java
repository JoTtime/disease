package com.example.disease.dto;

import com.example.disease.Entity.DiseaseReport;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiseaseReportResponse {
    private Long id;
    private Long farmerId;
    private String farmerName;
    private Long projectId;
    private String projectName;
    private String diseaseName;
    private String symptoms;
    private DiseaseReport.Severity severity;
    private Double affectedArea;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateReported;

    private String location;
    private CoordinatesResponse coordinates;
    private DiseaseReport.Status status;
    private String recommendations;
    private String preventiveMeasures;

    private List<DiseaseImageResponse> images;
    private List<TreatmentResponse> treatments;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
