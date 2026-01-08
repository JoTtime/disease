package com.example.disease.Controller;

import com.example.disease.dto.*;
import com.example.disease.Service.DiseaseMonitoringService;
import com.example.disease.Service.FileStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/cooperative/disease-reports")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:4200", "http://127.0.0.1:4200"})
public class DiseaseMonitoringController {

    private final DiseaseMonitoringService diseaseService;
    private final FileStorageService fileStorageService;

    // ==================== DISEASE REPORT ENDPOINTS ====================

    /**
     * Get all disease reports (paginated with filters)
     * GET /cooperative/disease-reports?page=0&size=10&sortBy=dateReported&sortOrder=desc&status=all&severity=all&search=
     */
    @GetMapping
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<PagedResponse<DiseaseReportResponse>>> getAllDiseaseReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateReported") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder,
            @RequestParam(defaultValue = "all") String status,
            @RequestParam(defaultValue = "all") String severity,
            @RequestParam(defaultValue = "") String search,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("GET /cooperative/disease-reports - Cooperative: {}, Page: {}, Size: {}",
                cooperativeId, page, size);

        PagedResponse<DiseaseReportResponse> reports = diseaseService.getAllDiseaseReports(
                cooperativeId, page, size, sortBy, sortOrder, status, severity, search);

        return ResponseEntity.ok(ApiResponse.success("Disease reports retrieved successfully", reports));
    }

    /**
     * Get a specific disease report by ID
     * GET /cooperative/disease-reports/{id}
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<DiseaseReportResponse>> getDiseaseReportById(
            @PathVariable Long id,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("GET /cooperative/disease-reports/{} - Cooperative: {}", id, cooperativeId);

        DiseaseReportResponse report = diseaseService.getDiseaseReportById(id, cooperativeId);

        return ResponseEntity.ok(ApiResponse.success("Disease report retrieved successfully", report));
    }

    /**
     * Create a new disease report
     * POST /cooperative/disease-reports
     */
    @PostMapping
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<DiseaseReportResponse>> createDiseaseReport(
            @Valid @RequestBody DiseaseReportRequest request,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("POST /cooperative/disease-reports - Creating report for farmer: {}",
                request.getFarmerId());

        DiseaseReportResponse report = diseaseService.createDiseaseReport(request, cooperativeId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Disease report created successfully", report));
    }

    /**
     * Update an existing disease report
     * PUT /cooperative/disease-reports/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<DiseaseReportResponse>> updateDiseaseReport(
            @PathVariable Long id,
            @Valid @RequestBody DiseaseReportRequest request,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("PUT /cooperative/disease-reports/{} - Updating report", id);

        DiseaseReportResponse report = diseaseService.updateDiseaseReport(id, request, cooperativeId);

        return ResponseEntity.ok(ApiResponse.success("Disease report updated successfully", report));
    }

    /**
     * Delete a disease report
     * DELETE /cooperative/disease-reports/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<Void>> deleteDiseaseReport(
            @PathVariable Long id,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("DELETE /cooperative/disease-reports/{} - Deleting report", id);

        diseaseService.deleteDiseaseReport(id, cooperativeId);

        return ResponseEntity.ok(ApiResponse.success("Disease report deleted successfully", null));
    }

    /**
     * Update disease report status
     * PATCH /cooperative/disease-reports/{id}/status?status=DIAGNOSED
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<DiseaseReportResponse>> updateReportStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("PATCH /cooperative/disease-reports/{}/status - Status: {}", id, status);

        DiseaseReportResponse report = diseaseService.updateReportStatus(id, status, cooperativeId);

        return ResponseEntity.ok(ApiResponse.success("Disease report status updated successfully", report));
    }

    /**
     * Get disease reports by farmer
     * GET /cooperative/disease-reports/farmers/{farmerId}
     */
    @GetMapping("/farmers/{farmerId}")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<List<DiseaseReportResponse>>> getDiseaseReportsByFarmer(
            @PathVariable Long farmerId,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("GET /cooperative/disease-reports/farmers/{}", farmerId);

        List<DiseaseReportResponse> reports = diseaseService.getDiseaseReportsByFarmer(
                farmerId, cooperativeId);

        return ResponseEntity.ok(ApiResponse.success("Disease reports retrieved successfully", reports));
    }

    /**
     * Get disease reports by project
     * GET /cooperative/disease-reports/projects/{projectId}
     */
    @GetMapping("/projects/{projectId}")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<List<DiseaseReportResponse>>> getDiseaseReportsByProject(
            @PathVariable Long projectId,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("GET /cooperative/disease-reports/projects/{}", projectId);

        List<DiseaseReportResponse> reports = diseaseService.getDiseaseReportsByProject(
                projectId, cooperativeId);

        return ResponseEntity.ok(ApiResponse.success("Disease reports retrieved successfully", reports));
    }

    /**
     * Get active disease reports (not resolved)
     * GET /cooperative/disease-reports/active
     */
    @GetMapping("/active")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<List<DiseaseReportResponse>>> getActiveDiseaseReports(
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("GET /cooperative/disease-reports/active");

        List<DiseaseReportResponse> reports = diseaseService.getActiveDiseaseReports(cooperativeId);

        return ResponseEntity.ok(ApiResponse.success("Active disease reports retrieved successfully", reports));
    }

    // ==================== IMAGE ENDPOINTS ====================

    /**
     * Upload an image to a disease report
     * POST /cooperative/disease-reports/{reportId}/images
     */
    @PostMapping("/{reportId}/images")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<DiseaseImageResponse>> uploadDiseaseImage(
            @PathVariable Long reportId,
            @RequestParam("file") MultipartFile file,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("POST /cooperative/disease-reports/{}/images - Uploading image", reportId);

        DiseaseImageResponse image = diseaseService.uploadDiseaseImage(
                reportId, file, cooperativeId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Image uploaded successfully", image));
    }

    /**
     * Get images for a disease report
     * GET /cooperative/disease-reports/{reportId}/images
     */
    @GetMapping("/{reportId}/images")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<List<DiseaseImageResponse>>> getDiseaseReportImages(
            @PathVariable Long reportId,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("GET /cooperative/disease-reports/{}/images", reportId);

        List<DiseaseImageResponse> images = diseaseService.getDiseaseReportImages(
                reportId, cooperativeId);

        return ResponseEntity.ok(ApiResponse.success("Images retrieved successfully", images));
    }

    /**
     * Delete a disease image
     * DELETE /cooperative/disease-reports/images/{imageId}
     */
    @DeleteMapping("/images/{imageId}")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<Void>> deleteDiseaseImage(
            @PathVariable Long imageId,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("DELETE /cooperative/disease-reports/images/{}", imageId);

        diseaseService.deleteDiseaseImage(imageId, cooperativeId);

        return ResponseEntity.ok(ApiResponse.success("Image deleted successfully", null));
    }

    /**
     * Set main image for a disease report
     * PATCH /cooperative/disease-reports/images/{imageId}/set-main
     */
    @PatchMapping("/images/{imageId}/set-main")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<DiseaseImageResponse>> setMainImage(
            @PathVariable Long imageId,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("PATCH /cooperative/disease-reports/images/{}/set-main", imageId);

        DiseaseImageResponse image = diseaseService.setMainImage(imageId, cooperativeId);

        return ResponseEntity.ok(ApiResponse.success("Main image set successfully", image));
    }

    /**
     * Download/view an image file
     * GET /cooperative/disease-reports/files/{fileName}
     */
    @GetMapping("/files/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) {
        log.info("GET /cooperative/disease-reports/files/{}", fileName);

        Resource resource = fileStorageService.loadFileAsResource(fileName);
        String contentType = fileStorageService.getContentType(fileName);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    // ==================== TREATMENT ENDPOINTS ====================

    /**
     * Add a treatment to a disease report
     * POST /cooperative/disease-reports/{reportId}/treatments
     */
    @PostMapping("/{reportId}/treatments")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<TreatmentResponse>> addTreatment(
            @PathVariable Long reportId,
            @Valid @RequestBody TreatmentRequest request,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("POST /cooperative/disease-reports/{}/treatments - Adding treatment", reportId);

        TreatmentResponse treatment = diseaseService.addTreatment(
                reportId, request, cooperativeId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Treatment added successfully", treatment));
    }

    /**
     * Update a treatment
     * PUT /cooperative/disease-reports/treatments/{treatmentId}
     */
    @PutMapping("/treatments/{treatmentId}")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<TreatmentResponse>> updateTreatment(
            @PathVariable Long treatmentId,
            @Valid @RequestBody TreatmentRequest request,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("PUT /cooperative/disease-reports/treatments/{} - Updating treatment", treatmentId);

        TreatmentResponse treatment = diseaseService.updateTreatment(
                treatmentId, request, cooperativeId);

        return ResponseEntity.ok(ApiResponse.success("Treatment updated successfully", treatment));
    }

    /**
     * Delete a treatment
     * DELETE /cooperative/disease-reports/treatments/{treatmentId}
     */
    @DeleteMapping("/treatments/{treatmentId}")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<Void>> deleteTreatment(
            @PathVariable Long treatmentId,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("DELETE /cooperative/disease-reports/treatments/{} - Deleting treatment", treatmentId);

        diseaseService.deleteTreatment(treatmentId, cooperativeId);

        return ResponseEntity.ok(ApiResponse.success("Treatment deleted successfully", null));
    }

    /**
     * Get treatments for a disease report
     * GET /cooperative/disease-reports/{reportId}/treatments
     */
    @GetMapping("/{reportId}/treatments")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<List<TreatmentResponse>>> getDiseaseReportTreatments(
            @PathVariable Long reportId,
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("GET /cooperative/disease-reports/{}/treatments", reportId);

        List<TreatmentResponse> treatments = diseaseService.getDiseaseReportTreatments(
                reportId, cooperativeId);

        return ResponseEntity.ok(ApiResponse.success("Treatments retrieved successfully", treatments));
    }

    // ==================== STATISTICS ENDPOINT ====================

    /**
     * Get disease statistics
     * GET /cooperative/disease-reports/statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('COOPERATIVE')")
    public ResponseEntity<ApiResponse<DiseaseStatisticsResponse>> getDiseaseStatistics(
            @RequestAttribute("cooperativeId") Long cooperativeId) {

        log.info("GET /cooperative/disease-reports/statistics - Cooperative: {}", cooperativeId);

        DiseaseStatisticsResponse statistics = diseaseService.getDiseaseStatistics(cooperativeId);

        return ResponseEntity.ok(ApiResponse.success("Statistics retrieved successfully", statistics));
    }
}