package com.example.disease.Repository;

import com.example.disease.Entity.Treatment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TreatmentRepository extends JpaRepository<Treatment, Long> {

    // Find treatments by disease report
    List<Treatment> findByDiseaseReportId(Long diseaseReportId);

    // Find by ID and disease report (for security)
    Optional<Treatment> findByIdAndDiseaseReportId(Long id, Long diseaseReportId);

    // Count treatments for a report
    Long countByDiseaseReportId(Long diseaseReportId);

    // Delete by disease report
    void deleteByDiseaseReportId(Long diseaseReportId);
}