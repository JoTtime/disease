package com.example.disease.dto;

import com.example.disease.dto.CoordinatesResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerResponse {
    private Long id;
    private String fullName;
    private String phoneNumber;
    private String location;
    private String language;
    private Double areaHa;
    private Double allocatedArea;
    private Double remainingArea;
    private String status;
    private String qrCode;
    private CoordinatesResponse coordinates;
    private Long cooperativeId;
    private String cooperativeName;
    private List<ProjectResponse> projects;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isActive;
}