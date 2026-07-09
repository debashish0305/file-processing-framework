package com.example.fileframework.service;

import com.example.fileframework.config.FileProcessingProperties;
import com.example.fileframework.config.FileProcessingProperties.MerchantPipelineConfig;
import com.example.fileframework.exception.FileProcessingException;
import org.springframework.stereotype.Service;

@Service
public class MerchantPipelineConfigService {
    private final FileProcessingProperties properties;

    public MerchantPipelineConfigService(FileProcessingProperties properties) {
        this.properties = properties;
    }

    public MerchantPipelineConfig getConfig(String merchantId, String fileType) {
        MerchantPipelineConfig config = properties.getMerchants().get(merchantId);
        if (config == null) {
            throw new FileProcessingException("No pipeline config found for merchantId: " + merchantId);
        }
        if (!config.getFileType().equalsIgnoreCase(fileType)) {
            throw new FileProcessingException("File type mismatch. Requested: " + fileType + ", configured: " + config.getFileType());
        }
        return config;
    }
}
