package com.example.fileframework.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FileProcessingResultDTO {
    private String jobId;
    private String merchantId;
    private String fileType;
    private String status;
    private String outputFilePath;
    private String errorMessage;
}
