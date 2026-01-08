package com.example.disease.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// ==================== COORDINATES EMBEDDABLE ====================

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Coordinates {
    private Double latitude;
    private Double longitude;
    private String address;

}