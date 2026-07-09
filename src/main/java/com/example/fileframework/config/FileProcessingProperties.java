package com.example.fileframework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@ConfigurationProperties(prefix = "file-processing")
public class FileProcessingProperties {
    private Map<String, MerchantPipelineConfig> merchants = new HashMap<>();

    @Data
    public static class MerchantPipelineConfig {
        private String fileType;
        private String header;
        private List<String> preProcessors = new ArrayList<>();
        private String businessProcessor;
        private List<String> postProcessors = new ArrayList<>();
    }
}
