package com.example.disease.Entity;

import com.example.disease.Entity.DiseaseReport;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "treatments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Treatment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disease_report_id", nullable = false)
    @ToString.Exclude
    private DiseaseReport diseaseReport;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String applicationMethod;

    private String dosage;

    private String frequency;

    private String duration;

    @Column(columnDefinition = "TEXT")
    private String precautions;

    private Double costEstimate;

    private String recommendedBy;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime recommendedAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}