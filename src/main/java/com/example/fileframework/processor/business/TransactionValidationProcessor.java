package com.example.fileframework.processor.business;

import com.example.fileframework.context.FileProcessingContext;
import com.example.fileframework.exception.FileProcessingException;
import com.example.fileframework.processor.BusinessProcessor;
import com.example.fileframework.processor.ProcessorNames;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
public class TransactionValidationProcessor implements BusinessProcessor {
    @Override
    public String getName() {
        return ProcessorNames.TRANSACTION_VALIDATION;
    }

    @Override
    public FileProcessingContext processBusiness(FileProcessingContext context) {
        Path input = context.getCurrentFilePath();
        Path output = input.resolveSibling("business_validated_" + input.getFileName());

        try {
            List<String> lines = Files.readAllLines(input);
            List<String> validatedLines = new ArrayList<>();

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (i == 0 && line.toLowerCase().contains("transactionid")) {
                    validatedLines.add(line + ",validationResult");
                } else {
                    validatedLines.add(line + ",VALID");
                }
            }

            Files.write(output, validatedLines);
            context.setCurrentFilePath(output);
            return context;
        } catch (IOException e) {
            throw new FileProcessingException("Failed in TRANSACTION_VALIDATION", e);
        }
    }
}
