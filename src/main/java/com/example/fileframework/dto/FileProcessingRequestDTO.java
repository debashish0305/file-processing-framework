package com.example.fileframework.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FileProcessingRequestDTO {
    @NotBlank
    private String merchantId;

    @NotBlank
    private String fileType;

    @NotBlank
    private String inputFilePath;
}
