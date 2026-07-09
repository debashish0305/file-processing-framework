package com.example.fileframework.context;

import lombok.Builder;
import lombok.Data;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@Data
@Builder
public class FileProcessingContext {
    private String jobId;
    private String merchantId;
    private String fileType;
    private Path inputFilePath;
    private Path currentFilePath;
    private Path outputFilePath;

    @Builder.Default
    private Map<String, Object> attributes = new HashMap<>();

    public Object getAttribute(String key) {
        return attributes.get(key);
    }

    public void setAttribute(String key, Object value) {
        attributes.put(key, value);
    }
}
