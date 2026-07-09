package com.example.fileframework.registry;

import com.example.fileframework.processor.BusinessProcessor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class BusinessProcessorRegistry {
    private final Map<String, BusinessProcessor> processorMap;

    public BusinessProcessorRegistry(List<BusinessProcessor> processors) {
        this.processorMap = processors.stream()
                .collect(Collectors.toMap(BusinessProcessor::getName, Function.identity()));
    }

    public BusinessProcessor getProcessor(String processorName) {
        BusinessProcessor processor = processorMap.get(processorName);
        if (processor == null) {
            throw new IllegalArgumentException("No business processor found for: " + processorName);
        }
        return processor;
    }
}
