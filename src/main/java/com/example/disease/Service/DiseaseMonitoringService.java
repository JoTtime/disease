package com.example.disease.Service;

import com.example.disease.client.FarmerClient;
import com.example.disease.client.ProjectClient;
import com.example.disease.dto.*;
import com.example.disease.Entity.Coordinates;
import com.example.disease.Entity.DiseaseImage;
import com.example.disease.Entity.DiseaseReport;
import com.example.disease.Entity.Treatment;
import com.example.disease.exception.BadRequestException;
import com.example.disease.exception.ResourceNotFoundException;
import com.example.disease.Repository.DiseaseImageRepository;
import com.example.disease.Repository.DiseaseReportRepository;
import com.example.disease.Repository.TreatmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DiseaseMonitoringService {

    private final DiseaseReportRepository diseaseReportRepository;
    private final DiseaseImageRepository diseaseImageRepository;
    private final TreatmentRepository treatmentRepository;
    private final FileStorageService fileStorageService;
    private final FarmerClient farmerClient;
    private final ProjectClient projectClient;

    // ==================== DISEASE REPORT METHODS ====================

    /**
     * Get all disease reports with pagination and filters
     */
    @Transactional(readOnly = true)
    public PagedResponse<DiseaseReportResponse> getAllDiseaseReports(
            Long cooperativeId,
            int page,
            int size,
            String sortBy,
            String sortOrder,
            String status,
            String severity,
            String search) {

        log.info("Fetching disease reports for cooperative: {}", cooperativeId);

        // Create sort
        Sort sort = Sort.by(
                sortOrder.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC,
                mapSortField(sortBy)
        );

        // Create pageable
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), sort);

        // Fetch reports based on filters
        Page<DiseaseReport> reportPage;

        DiseaseReport.Status statusEnum = parseStatus(status);
        DiseaseReport.Severity severityEnum = parseSeverity(severity);

        if ((search != null && !search.trim().isEmpty()) || statusEnum != null || severityEnum != null) {
            // Use search query with filters
            reportPage = diseaseReportRepository.searchReports(
                    cooperativeId, search, statusEnum, severityEnum, pageable);
        } else {
            // Get all for cooperative
            reportPage = diseaseReportRepository.findByCooperativeId(cooperativeId, pageable);
        }

        // Map to response DTOs
        List<DiseaseReportResponse> responses = reportPage.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PagedResponse.<DiseaseReportResponse>builder()
                .content(responses)
                .pageNumber(reportPage.getNumber())
                .pageSize(reportPage.getSize())
                .totalElements(reportPage.getTotalElements())
                .totalPages(reportPage.getTotalPages())
                .last(reportPage.isLast())
                .first(reportPage.isFirst())
                .build();
    }

    /**
     * Get a specific disease report by ID
     */
    @Transactional(readOnly = true)
    public DiseaseReportResponse getDiseaseReportById(Long reportId, Long cooperativeId) {
        log.info("Fetching disease report: {} for cooperative: {}", reportId, cooperativeId);

        DiseaseReport report = diseaseReportRepository
                .findByIdAndCooperativeId(reportId, cooperativeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Disease report not found with ID: " + reportId));

        return mapToResponse(report);
    }

    /**
     * Create a new disease report
     */
    public DiseaseReportResponse createDiseaseReport(
            DiseaseReportRequest request, Long cooperativeId) {

        log.info("Creating disease report for farmer: {} in cooperative: {}",
                request.getFarmerId(), cooperativeId);

        // Fetch farmer details from Farmer microservice
        FarmerResponse farmer;
        try {
            farmer = farmerClient.getFarmerById(request.getFarmerId());

            // Verify farmer belongs to the cooperative
            if (!farmer.getCooperativeId().equals(cooperativeId)) {
                throw new BadRequestException(
                        "Farmer does not belong to your cooperative");
            }
        } catch (Exception e) {
            log.error("Failed to fetch farmer details", e);
            throw new BadRequestException("Failed to fetch farmer details: " + e.getMessage());
        }

        // Fetch project details if projectId is provided
        String projectName = null;
        if (request.getProjectId() != null) {
            try {
                ApiResponse<ProjectResponse> projectResponse = projectClient.getProjectById(
                        cooperativeId, request.getFarmerId(), request.getProjectId());

                if (projectResponse.getSuccess() && projectResponse.getData() != null) {
                    projectName = projectResponse.getData().getCropName();
                }
            } catch (Exception e) {
                log.warn("Failed to fetch project details: {}", e.getMessage());
            }
        }

        // Create coordinates if provided
        Coordinates coordinates = null;
        if (request.getCoordinates() != null) {
            coordinates = Coordinates.builder()
                    .latitude(request.getCoordinates().getLatitude())
                    .longitude(request.getCoordinates().getLongitude())
                    .address(request.getCoordinates().getAddress())
                    .build();
        } else if (farmer.getCoordinates() != null) {
            // Use farmer's coordinates if not provided
            coordinates = Coordinates.builder()
                    .latitude(farmer.getCoordinates().getLatitude())
                    .longitude(farmer.getCoordinates().getLongitude())
                    .address(farmer.getCoordinates().getAddress())
                    .build();
        }

        // Create disease report
        DiseaseReport report = DiseaseReport.builder()
                .farmerId(farmer.getId())
                .farmerName(farmer.getFullName())
                .projectId(request.getProjectId())
                .projectName(projectName)
                .cooperativeId(cooperativeId)
                .diseaseName(request.getDiseaseName())
                .symptoms(request.getSymptoms())
                .severity(request.getSeverity())
                .affectedArea(request.getAffectedArea())
                .dateReported(request.getDateReported() != null ?
                        request.getDateReported() : LocalDate.now())
                .location(request.getLocation() != null ?
                        request.getLocation() : farmer.getLocation())
                .coordinates(coordinates)
                .status(DiseaseReport.Status.REPORTED)
                .recommendations(request.getRecommendations())
                .preventiveMeasures(request.getPreventiveMeasures())
                .build();

        DiseaseReport savedReport = diseaseReportRepository.save(report);
        log.info("Disease report created successfully with ID: {}", savedReport.getId());

        return mapToResponse(savedReport);
    }

    /**
     * Update an existing disease report
     */
    public DiseaseReportResponse updateDiseaseReport(
            Long reportId, DiseaseReportRequest request, Long cooperativeId) {

        log.info("Updating disease report: {} for cooperative: {}", reportId, cooperativeId);

        DiseaseReport report = diseaseReportRepository
                .findByIdAndCooperativeId(reportId, cooperativeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Disease report not found with ID: " + reportId));

        // Update fields
        report.setDiseaseName(request.getDiseaseName());
        report.setSymptoms(request.getSymptoms());
        report.setSeverity(request.getSeverity());
        report.setAffectedArea(request.getAffectedArea());
        report.setLocation(request.getLocation());
        report.setRecommendations(request.getRecommendations());
        report.setPreventiveMeasures(request.getPreventiveMeasures());

        // Update coordinates if provided
        if (request.getCoordinates() != null) {
            Coordinates coordinates = Coordinates.builder()
                    .latitude(request.getCoordinates().getLatitude())
                    .longitude(request.getCoordinates().getLongitude())
                    .address(request.getCoordinates().getAddress())
                    .build();
            report.setCoordinates(coordinates);
        }

        DiseaseReport updatedReport = diseaseReportRepository.save(report);
        log.info("Disease report updated successfully");

        return mapToResponse(updatedReport);
    }

    /**
     * Delete a disease report
     */
    public void deleteDiseaseReport(Long reportId, Long cooperativeId) {
        log.info("Deleting disease report: {} for cooperative: {}", reportId, cooperativeId);

        DiseaseReport report = diseaseReportRepository
                .findByIdAndCooperativeId(reportId, cooperativeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Disease report not found with ID: " + reportId));

        // Delete associated images from filesystem
        report.getImages().forEach(image -> {
            try {
                fileStorageService.deleteFile(image.getFileName());
            } catch (Exception e) {
                log.warn("Failed to delete image file: {}", image.getFileName());
            }
        });

        diseaseReportRepository.delete(report);
        log.info("Disease report deleted successfully");
    }

    /**
     * Update disease report status
     */
    public DiseaseReportResponse updateReportStatus(
            Long reportId, String status, Long cooperativeId) {

        log.info("Updating status of disease report: {} to: {}", reportId, status);

        DiseaseReport report = diseaseReportRepository
                .findByIdAndCooperativeId(reportId, cooperativeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Disease report not found with ID: " + reportId));

        DiseaseReport.Status newStatus = parseStatus(status);
        if (newStatus == null) {
            throw new BadRequestException("Invalid status: " + status);
        }

        report.setStatus(newStatus);
        DiseaseReport updatedReport = diseaseReportRepository.save(report);

        return mapToResponse(updatedReport);
    }

    /**
     * Get disease reports by farmer
     */
    @Transactional(readOnly = true)
    public List<DiseaseReportResponse> getDiseaseReportsByFarmer(
            Long farmerId, Long cooperativeId) {

        log.info("Fetching disease reports for farmer: {}", farmerId);

        List<DiseaseReport> reports = diseaseReportRepository
                .findByCooperativeIdAndFarmerId(cooperativeId, farmerId);

        return reports.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get disease reports by project
     */
    @Transactional(readOnly = true)
    public List<DiseaseReportResponse> getDiseaseReportsByProject(
            Long projectId, Long cooperativeId) {

        log.info("Fetching disease reports for project: {}", projectId);

        List<DiseaseReport> reports = diseaseReportRepository
                .findByCooperativeIdAndProjectId(cooperativeId, projectId);

        return reports.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get active disease reports (not resolved)
     */
    @Transactional(readOnly = true)
    public List<DiseaseReportResponse> getActiveDiseaseReports(Long cooperativeId) {
        log.info("Fetching active disease reports for cooperative: {}", cooperativeId);

        List<DiseaseReport> reports = diseaseReportRepository.findActiveReports(cooperativeId);

        return reports.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ==================== IMAGE METHODS ====================

    /**
     * Upload a disease image
     */
    public DiseaseImageResponse uploadDiseaseImage(
            Long reportId, MultipartFile file, Long cooperativeId) {

        log.info("Uploading image for disease report: {}", reportId);

        // Verify report exists and belongs to cooperative
        DiseaseReport report = diseaseReportRepository
                .findByIdAndCooperativeId(reportId, cooperativeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Disease report not found with ID: " + reportId));

        // Store file
        String fileName = fileStorageService.storeFile(file);
        String filePath = fileStorageService.getFilePath(fileName);

        // Check if this is the first image (set as main)
        boolean isMainImage = report.getImages().isEmpty();

        // Create image entity
        DiseaseImage image = DiseaseImage.builder()
                .diseaseReport(report)
                .fileName(fileName)
                .filePath(filePath)
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .isMainImage(isMainImage)
                .build();

        DiseaseImage savedImage = diseaseImageRepository.save(image);
        log.info("Image uploaded successfully with ID: {}", savedImage.getId());

        return mapImageToResponse(savedImage);
    }

    /**
     * Get images for a disease report
     */
    @Transactional(readOnly = true)
    public List<DiseaseImageResponse> getDiseaseReportImages(
            Long reportId, Long cooperativeId) {

        log.info("Fetching images for disease report: {}", reportId);

        // Verify report exists and belongs to cooperative
        diseaseReportRepository.findByIdAndCooperativeId(reportId, cooperativeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Disease report not found with ID: " + reportId));

        List<DiseaseImage> images = diseaseImageRepository.findByDiseaseReportId(reportId);

        return images.stream()
                .map(this::mapImageToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Delete a disease image
     */
    public void deleteDiseaseImage(Long imageId, Long cooperativeId) {
        log.info("Deleting disease image: {}", imageId);

        DiseaseImage image = diseaseImageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Image not found with ID: " + imageId));

        // Verify report belongs to cooperative
        diseaseReportRepository.findByIdAndCooperativeId(
                        image.getDiseaseReport().getId(), cooperativeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Disease report not found"));

        // Delete file from filesystem
        try {
            fileStorageService.deleteFile(image.getFileName());
        } catch (Exception e) {
            log.warn("Failed to delete image file: {}", image.getFileName());
        }

        // If this was the main image, set another image as main
        if (image.getIsMainImage()) {
            List<DiseaseImage> otherImages = diseaseImageRepository
                    .findByDiseaseReportId(image.getDiseaseReport().getId())
                    .stream()
                    .filter(img -> !img.getId().equals(imageId))
                    .collect(Collectors.toList());

            if (!otherImages.isEmpty()) {
                DiseaseImage newMainImage = otherImages.get(0);
                newMainImage.setIsMainImage(true);
                diseaseImageRepository.save(newMainImage);
            }
        }

        diseaseImageRepository.delete(image);
        log.info("Disease image deleted successfully");
    }

    /**
     * Set main image for a disease report
     */
    public DiseaseImageResponse setMainImage(Long imageId, Long cooperativeId) {
        log.info("Setting main image: {}", imageId);

        DiseaseImage image = diseaseImageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Image not found with ID: " + imageId));

        // Verify report belongs to cooperative
        DiseaseReport report = diseaseReportRepository
                .findByIdAndCooperativeId(image.getDiseaseReport().getId(), cooperativeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Disease report not found"));

        // Unset current main image
        diseaseImageRepository.findByDiseaseReportIdAndIsMainImageTrue(report.getId())
                .ifPresent(mainImage -> {
                    mainImage.setIsMainImage(false);
                    diseaseImageRepository.save(mainImage);
                });

        // Set new main image
        image.setIsMainImage(true);
        DiseaseImage updatedImage = diseaseImageRepository.save(image);

        return mapImageToResponse(updatedImage);
    }

    // ==================== TREATMENT METHODS ====================

    /**
     * Add a treatment to a disease report
     */
    public TreatmentResponse addTreatment(
            Long reportId, TreatmentRequest request, Long cooperativeId) {

        log.info("Adding treatment to disease report: {}", reportId);

        // Verify report exists and belongs to cooperative
        DiseaseReport report = diseaseReportRepository
                .findByIdAndCooperativeId(reportId, cooperativeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Disease report not found with ID: " + reportId));

        // Create treatment
        Treatment treatment = Treatment.builder()
                .diseaseReport(report)
                .name(request.getName())
                .description(request.getDescription())
                .applicationMethod(request.getApplicationMethod())
                .dosage(request.getDosage())
                .frequency(request.getFrequency())
                .duration(request.getDuration())
                .precautions(request.getPrecautions())
                .costEstimate(request.getCostEstimate())
                .recommendedBy(request.getRecommendedBy())
                .build();

        Treatment savedTreatment = treatmentRepository.save(treatment);
        log.info("Treatment added successfully with ID: {}", savedTreatment.getId());

        return mapTreatmentToResponse(savedTreatment);
    }

    /**
     * Update a treatment
     */
    public TreatmentResponse updateTreatment(
            Long treatmentId, TreatmentRequest request, Long cooperativeId) {

        log.info("Updating treatment: {}", treatmentId);

        Treatment treatment = treatmentRepository.findById(treatmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Treatment not found with ID: " + treatmentId));

        // Verify report belongs to cooperative
        diseaseReportRepository.findByIdAndCooperativeId(
                        treatment.getDiseaseReport().getId(), cooperativeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Disease report not found"));

        // Update treatment
        treatment.setName(request.getName());
        treatment.setDescription(request.getDescription());
        treatment.setApplicationMethod(request.getApplicationMethod());
        treatment.setDosage(request.getDosage());
        treatment.setFrequency(request.getFrequency());
        treatment.setDuration(request.getDuration());
        treatment.setPrecautions(request.getPrecautions());
        treatment.setCostEstimate(request.getCostEstimate());
        treatment.setRecommendedBy(request.getRecommendedBy());

        Treatment updatedTreatment = treatmentRepository.save(treatment);

        return mapTreatmentToResponse(updatedTreatment);
    }

    /**
     * Delete a treatment
     */
    public void deleteTreatment(Long treatmentId, Long cooperativeId) {
        log.info("Deleting treatment: {}", treatmentId);

        Treatment treatment = treatmentRepository.findById(treatmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Treatment not found with ID: " + treatmentId));

        // Verify report belongs to cooperative
        diseaseReportRepository.findByIdAndCooperativeId(
                        treatment.getDiseaseReport().getId(), cooperativeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Disease report not found"));

        treatmentRepository.delete(treatment);
        log.info("Treatment deleted successfully");
    }

    /**
     * Get treatments for a disease report
     */
    @Transactional(readOnly = true)
    public List<TreatmentResponse> getDiseaseReportTreatments(
            Long reportId, Long cooperativeId) {

        log.info("Fetching treatments for disease report: {}", reportId);

        // Verify report exists and belongs to cooperative
        diseaseReportRepository.findByIdAndCooperativeId(reportId, cooperativeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Disease report not found with ID: " + reportId));

        List<Treatment> treatments = treatmentRepository.findByDiseaseReportId(reportId);

        return treatments.stream()
                .map(this::mapTreatmentToResponse)
                .collect(Collectors.toList());
    }

    // ==================== STATISTICS METHODS ====================

    /**
     * Get disease statistics for a cooperative
     */
    @Transactional(readOnly = true)
    public DiseaseStatisticsResponse getDiseaseStatistics(Long cooperativeId) {
        log.info("Fetching disease statistics for cooperative: {}", cooperativeId);

        Long totalReports = diseaseReportRepository.countByCooperativeId(cooperativeId);

        // Count by status
        Long reported = diseaseReportRepository.countByCooperativeIdAndStatus(
                cooperativeId, DiseaseReport.Status.REPORTED);
        Long diagnosed = diseaseReportRepository.countByCooperativeIdAndStatus(
                cooperativeId, DiseaseReport.Status.DIAGNOSED);
        Long treated = diseaseReportRepository.countByCooperativeIdAndStatus(
                cooperativeId, DiseaseReport.Status.TREATED);
        Long resolved = diseaseReportRepository.countByCooperativeIdAndStatus(
                cooperativeId, DiseaseReport.Status.RESOLVED);
        Long monitoring = diseaseReportRepository.countByCooperativeIdAndStatus(
                cooperativeId, DiseaseReport.Status.MONITORING);

        // Count by severity
        Long low = diseaseReportRepository.countByCooperativeIdAndSeverity(
                cooperativeId, DiseaseReport.Severity.LOW);
        Long medium = diseaseReportRepository.countByCooperativeIdAndSeverity(
                cooperativeId, DiseaseReport.Severity.MEDIUM);
        Long high = diseaseReportRepository.countByCooperativeIdAndSeverity(
                cooperativeId, DiseaseReport.Severity.HIGH);
        Long critical = diseaseReportRepository.countByCooperativeIdAndSeverity(
                cooperativeId, DiseaseReport.Severity.CRITICAL);

        // Top diseases
        List<Object[]> topDiseasesData = diseaseReportRepository.findTopDiseases(cooperativeId);
        List<DiseaseStatisticsResponse.DiseaseCount> topDiseases = topDiseasesData.stream()
                .limit(10)
                .map(data -> DiseaseStatisticsResponse.DiseaseCount.builder()
                        .diseaseName((String) data[0])
                        .count((Long) data[1])
                        .build())
                .collect(Collectors.toList());

        // Area statistics
        Double totalAffectedArea = diseaseReportRepository
                .sumAffectedAreaByCooperativeId(cooperativeId);
        Double avgAffectedArea = diseaseReportRepository
                .avgAffectedAreaByCooperativeId(cooperativeId);

        return DiseaseStatisticsResponse.builder()
                .totalReports(totalReports)
                .reportsByStatusReported(reported)
                .reportsByStatusDiagnosed(diagnosed)
                .reportsByStatusTreated(treated)
                .reportsByStatusResolved(resolved)
                .reportsByStatusMonitoring(monitoring)
                .reportsBySeverityLow(low)
                .reportsBySeverityMedium(medium)
                .reportsBySeverityHigh(high)
                .reportsBySeverityCritical(critical)
                .topDiseases(topDiseases)
                .totalAffectedArea(totalAffectedArea != null ? totalAffectedArea : 0.0)
                .avgAffectedArea(avgAffectedArea != null ? avgAffectedArea : 0.0)
                .build();
    }

    // ==================== HELPER METHODS ====================

    private String mapSortField(String sortBy) {
        switch (sortBy.toLowerCase()) {
            case "date":
            case "datereported":
                return "dateReported";
            case "farmer":
            case "farmername":
                return "farmerName";
            case "disease":
            case "diseasename":
                return "diseaseName";
            case "severity":
                return "severity";
            case "status":
                return "status";
            case "area":
            case "affectedarea":
                return "affectedArea";
            default:
                return "dateReported";
        }
    }

    private DiseaseReport.Status parseStatus(String status) {
        if (status == null || status.equalsIgnoreCase("all")) {
            return null;
        }
        try {
            return DiseaseReport.Status.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private DiseaseReport.Severity parseSeverity(String severity) {
        if (severity == null || severity.equalsIgnoreCase("all")) {
            return null;
        }
        try {
            return DiseaseReport.Severity.valueOf(severity.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private DiseaseReportResponse mapToResponse(DiseaseReport report) {
        return DiseaseReportResponse.builder()
                .id(report.getId())
                .farmerId(report.getFarmerId())
                .farmerName(report.getFarmerName())
                .projectId(report.getProjectId())
                .projectName(report.getProjectName())
                .diseaseName(report.getDiseaseName())
                .symptoms(report.getSymptoms())
                .severity(report.getSeverity())
                .affectedArea(report.getAffectedArea())
                .dateReported(report.getDateReported())
                .location(report.getLocation())
                .coordinates(mapCoordinatesToResponse(report.getCoordinates()))
                .status(report.getStatus())
                .recommendations(report.getRecommendations())
                .preventiveMeasures(report.getPreventiveMeasures())
                .images(mapImagesToResponse(report.getImages()))
                .treatments(mapTreatmentsToResponse(report.getTreatments()))
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }

    private CoordinatesResponse mapCoordinatesToResponse(Coordinates coordinates) {
        if (coordinates == null) {
            return null;
        }
        return CoordinatesResponse.builder()
                .latitude(coordinates.getLatitude())
                .longitude(coordinates.getLongitude())
                .address(coordinates.getAddress())
                .build();
    }

    private List<DiseaseImageResponse> mapImagesToResponse(List<DiseaseImage> images) {
        return images.stream()
                .map(this::mapImageToResponse)
                .collect(Collectors.toList());
    }

    private DiseaseImageResponse mapImageToResponse(DiseaseImage image) {
        return DiseaseImageResponse.builder()
                .id(image.getId())
                .fileName(image.getFileName())
                .filePath(image.getFilePath())
                .fileType(image.getFileType())
                .fileSize(image.getFileSize())
                .isMainImage(image.getIsMainImage())
                .uploadedAt(image.getUploadedAt())
                .build();
    }

    private List<TreatmentResponse> mapTreatmentsToResponse(List<Treatment> treatments) {
        return treatments.stream()
                .map(this::mapTreatmentToResponse)
                .collect(Collectors.toList());
    }

    private TreatmentResponse mapTreatmentToResponse(Treatment treatment) {
        return TreatmentResponse.builder()
                .id(treatment.getId())
                .name(treatment.getName())
                .description(treatment.getDescription())
                .applicationMethod(treatment.getApplicationMethod())
                .dosage(treatment.getDosage())
                .frequency(treatment.getFrequency())
                .duration(treatment.getDuration())
                .precautions(treatment.getPrecautions())
                .costEstimate(treatment.getCostEstimate())
                .recommendedBy(treatment.getRecommendedBy())
                .recommendedAt(treatment.getRecommendedAt())
                .updatedAt(treatment.getUpdatedAt())
                .build();
    }
}