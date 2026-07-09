package com.example.fileframework.processor.post;

import com.example.fileframework.context.FileProcessingContext;
import com.example.fileframework.exception.FileProcessingException;
import com.example.fileframework.processor.FileProcessor;
import com.example.fileframework.processor.ProcessorNames;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class GenerateSummaryProcessor implements FileProcessor {
    @Override
    public String getName() {
        return ProcessorNames.GENERATE_SUMMARY;
    }

    @Override
    public FileProcessingContext process(FileProcessingContext context) {
        Path input = context.getCurrentFilePath();
        Path summary = input.resolveSibling("summary_" + input.getFileName() + ".txt");

        try {
            long recordCount = Files.lines(input).count();
            Files.writeString(summary, "merchantId=" + context.getMerchantId() + System.lineSeparator()
                    + "fileType=" + context.getFileType() + System.lineSeparator()
                    + "recordCount=" + recordCount + System.lineSeparator());
            context.setAttribute("summaryFile", summary.toString());
            context.setOutputFilePath(input);
            return context;
        } catch (IOException e) {
            throw new FileProcessingException("Failed in GENERATE_SUMMARY", e);
        }
    }
}
