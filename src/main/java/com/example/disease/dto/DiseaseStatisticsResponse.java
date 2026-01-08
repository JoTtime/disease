package com.example.disease.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiseaseStatisticsResponse {
    private Long totalReports;
    private Long reportsByStatusReported;
    private Long reportsByStatusDiagnosed;
    private Long reportsByStatusTreated;
    private Long reportsByStatusResolved;
    private Long reportsByStatusMonitoring;

    private Long reportsBySeverityLow;
    private Long reportsBySeverityMedium;
    private Long reportsBySeverityHigh;
    private Long reportsBySeverityCritical;

    private List<DiseaseCount> topDiseases;
    private Double totalAffectedArea;
    private Double avgAffectedArea;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DiseaseCount {
        private String diseaseName;
        private Long count;
    }
}