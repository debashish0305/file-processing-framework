package com.example.fileframework.processor.business;

import com.example.fileframework.context.FileProcessingContext;
import com.example.fileframework.exception.FileProcessingException;
import com.example.fileframework.processor.BusinessProcessor;
import com.example.fileframework.processor.ProcessorNames;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Component
public class SettlementValidationProcessor implements BusinessProcessor {
    @Override
    public String getName() {
        return ProcessorNames.SETTLEMENT_VALIDATION;
    }

    @Override
    public FileProcessingContext processBusiness(FileProcessingContext context) {
        Path input = context.getCurrentFilePath();
        Path output = input.resolveSibling("business_settlement_validated_" + input.getFileName());

        try {
            List<String> lines = Files.readAllLines(input).stream()
                    .map(line -> line + ",SETTLEMENT_VALID")
                    .toList();
            Files.write(output, lines);
            context.setCurrentFilePath(output);
            return context;
        } catch (IOException e) {
            throw new FileProcessingException("Failed in SETTLEMENT_VALIDATION", e);
        }
    }
}
