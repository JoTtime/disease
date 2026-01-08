package com.example.disease.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "disease_reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiseaseReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long farmerId;

    @Column(nullable = false)
    private String farmerName;

    private Long projectId;
    private String projectName;

    @Column(nullable = false)
    private Long cooperativeId;

    @Column(nullable = false, length = 100)
    private String diseaseName;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String symptoms;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity;

    @Column(nullable = false)
    private Double affectedArea; // in hectares

    @Column(nullable = false)
    private LocalDate dateReported;

    @Column(nullable = false)
    private String location;

    @Embedded
    private Coordinates coordinates;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Status status = Status.REPORTED;

    @Column(columnDefinition = "TEXT")
    private String recommendations;

    @Column(columnDefinition = "TEXT")
    private String preventiveMeasures;

    @OneToMany(mappedBy = "diseaseReport", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DiseaseImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "diseaseReport", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Treatment> treatments = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // Enums
    public enum Severity {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    public enum Status {
        REPORTED, DIAGNOSED, TREATED, RESOLVED, MONITORING
    }

    // Helper methods
    public void addImage(DiseaseImage image) {
        images.add(image);
        image.setDiseaseReport(this);
    }

    public void removeImage(DiseaseImage image) {
        images.remove(image);
        image.setDiseaseReport(null);
    }

    public void addTreatment(Treatment treatment) {
        treatments.add(treatment);
        treatment.setDiseaseReport(this);
    }

    public void removeTreatment(Treatment treatment) {
        treatments.remove(treatment);
        treatment.setDiseaseReport(null);
    }
}