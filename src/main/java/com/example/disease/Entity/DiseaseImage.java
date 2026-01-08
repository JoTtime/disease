package com.example.disease.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "disease_images")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiseaseImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disease_report_id", nullable = false)
    @ToString.Exclude
    private DiseaseReport diseaseReport;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String filePath;

    @Column(nullable = false)
    private String fileType;

    @Column(nullable = false)
    private Long fileSize;

    @Builder.Default
    @Column(nullable = false)
    private Boolean isMainImage = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime uploadedAt;
}