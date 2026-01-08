package com.example.disease.Repository;

import com.example.disease.Entity.DiseaseImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiseaseImageRepository extends JpaRepository<DiseaseImage, Long> {

    // Find images by disease report
    List<DiseaseImage> findByDiseaseReportId(Long diseaseReportId);

    // Find main image
    Optional<DiseaseImage> findByDiseaseReportIdAndIsMainImageTrue(Long diseaseReportId);

    // Find by ID and disease report (for security)
    Optional<DiseaseImage> findByIdAndDiseaseReportId(Long id, Long diseaseReportId);

    // Count images for a report
    Long countByDiseaseReportId(Long diseaseReportId);

    // Delete by disease report
    void deleteByDiseaseReportId(Long diseaseReportId);
}