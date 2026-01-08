package com.example.disease.Repository;

import com.example.disease.Entity.DiseaseImage;
import com.example.disease.Entity.DiseaseReport;
import com.example.disease.Entity.Treatment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// ==================== DISEASE REPORT REPOSITORY ====================

@Repository
public interface DiseaseReportRepository extends JpaRepository<DiseaseReport, Long> {

    // Find by cooperative
    Page<DiseaseReport> findByCooperativeId(Long cooperativeId, Pageable pageable);

    List<DiseaseReport> findByCooperativeId(Long cooperativeId);

    // Find by cooperative and farmer
    Page<DiseaseReport> findByCooperativeIdAndFarmerId(
            Long cooperativeId, Long farmerId, Pageable pageable);

    List<DiseaseReport> findByCooperativeIdAndFarmerId(Long cooperativeId, Long farmerId);

    // Find by cooperative and project
    List<DiseaseReport> findByCooperativeIdAndProjectId(Long cooperativeId, Long projectId);

    // Find by cooperative and status
    Page<DiseaseReport> findByCooperativeIdAndStatus(
            Long cooperativeId, DiseaseReport.Status status, Pageable pageable);

    // Find by cooperative and severity
    Page<DiseaseReport> findByCooperativeIdAndSeverity(
            Long cooperativeId, DiseaseReport.Severity severity, Pageable pageable);

    // Find by cooperative, status, and severity
    Page<DiseaseReport> findByCooperativeIdAndStatusAndSeverity(
            Long cooperativeId,
            DiseaseReport.Status status,
            DiseaseReport.Severity severity,
            Pageable pageable);

    // Find active reports (not resolved)
    @Query("SELECT dr FROM DiseaseReport dr WHERE dr.cooperativeId = :cooperativeId " +
            "AND dr.status != 'RESOLVED' ORDER BY dr.dateReported DESC")
    List<DiseaseReport> findActiveReports(@Param("cooperativeId") Long cooperativeId);

    // Search with multiple filters
    @Query("SELECT dr FROM DiseaseReport dr WHERE dr.cooperativeId = :cooperativeId " +
            "AND (:search IS NULL OR :search = '' OR " +
            "LOWER(dr.diseaseName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(dr.farmerName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(dr.location) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(dr.symptoms) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "AND (:status IS NULL OR dr.status = :status) " +
            "AND (:severity IS NULL OR dr.severity = :severity)")
    Page<DiseaseReport> searchReports(
            @Param("cooperativeId") Long cooperativeId,
            @Param("search") String search,
            @Param("status") DiseaseReport.Status status,
            @Param("severity") DiseaseReport.Severity severity,
            Pageable pageable);

    // Statistics queries
    @Query("SELECT COUNT(dr) FROM DiseaseReport dr WHERE dr.cooperativeId = :cooperativeId")
    Long countByCooperativeId(@Param("cooperativeId") Long cooperativeId);

    @Query("SELECT COUNT(dr) FROM DiseaseReport dr WHERE dr.cooperativeId = :cooperativeId " +
            "AND dr.status = :status")
    Long countByCooperativeIdAndStatus(
            @Param("cooperativeId") Long cooperativeId,
            @Param("status") DiseaseReport.Status status);

    @Query("SELECT COUNT(dr) FROM DiseaseReport dr WHERE dr.cooperativeId = :cooperativeId " +
            "AND dr.severity = :severity")
    Long countByCooperativeIdAndSeverity(
            @Param("cooperativeId") Long cooperativeId,
            @Param("severity") DiseaseReport.Severity severity);

    @Query("SELECT dr.diseaseName, COUNT(dr) FROM DiseaseReport dr " +
            "WHERE dr.cooperativeId = :cooperativeId " +
            "GROUP BY dr.diseaseName ORDER BY COUNT(dr) DESC")
    List<Object[]> findTopDiseases(@Param("cooperativeId") Long cooperativeId);

    @Query("SELECT COALESCE(SUM(dr.affectedArea), 0.0) FROM DiseaseReport dr " +
            "WHERE dr.cooperativeId = :cooperativeId")
    Double sumAffectedAreaByCooperativeId(@Param("cooperativeId") Long cooperativeId);

    @Query("SELECT COALESCE(AVG(dr.affectedArea), 0.0) FROM DiseaseReport dr " +
            "WHERE dr.cooperativeId = :cooperativeId")
    Double avgAffectedAreaByCooperativeId(@Param("cooperativeId") Long cooperativeId);

    // Find by ID and cooperative (for security)
    Optional<DiseaseReport> findByIdAndCooperativeId(Long id, Long cooperativeId);
}