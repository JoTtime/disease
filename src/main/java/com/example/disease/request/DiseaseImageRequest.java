package com.example.disease.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiseaseImageRequest {
    private String fileName;
    private String fileType;
    private Boolean isMainImage;
}