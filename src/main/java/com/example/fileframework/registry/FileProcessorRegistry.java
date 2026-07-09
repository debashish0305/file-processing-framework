package com.example.fileframework.registry;

import com.example.fileframework.processor.FileProcessor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class FileProcessorRegistry {
    private final Map<String, FileProcessor> processorMap;

    public FileProcessorRegistry(List<FileProcessor> processors) {
        this.processorMap = processors.stream()
                .collect(Collectors.toMap(FileProcessor::getName, Function.identity()));
    }

    public FileProcessor getProcessor(String processorName) {
        FileProcessor processor = processorMap.get(processorName);
        if (processor == null) {
            throw new IllegalArgumentException("No file processor found for: " + processorName);
        }
        return processor;
    }
}
