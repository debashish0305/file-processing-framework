package com.example.fileframework.processor.pre;

import com.example.fileframework.context.FileProcessingContext;
import com.example.fileframework.exception.FileProcessingException;
import com.example.fileframework.processor.FileProcessor;
import com.example.fileframework.processor.ProcessorNames;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Component
public class LfToCrLfProcessor implements FileProcessor {
    @Override
    public String getName() {
        return ProcessorNames.LF_TO_CRLF;
    }

    @Override
    public FileProcessingContext process(FileProcessingContext context) {
        Path input = context.getCurrentFilePath();
        Path output = input.resolveSibling("03_crlf_" + input.getFileName());

        try {
            List<String> lines = Files.readAllLines(input, StandardCharsets.UTF_8);
            Files.writeString(output, String.join("\r\n", lines) + "\r\n", StandardCharsets.UTF_8);
            context.setCurrentFilePath(output);
            return context;
        } catch (IOException e) {
            throw new FileProcessingException("Failed in LF_TO_CRLF", e);
        }
    }
}
