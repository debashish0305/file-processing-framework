package com.example.fileframework.processor.pre;

import com.example.fileframework.context.FileProcessingContext;
import com.example.fileframework.exception.FileProcessingException;
import com.example.fileframework.processor.FileProcessor;
import com.example.fileframework.processor.ProcessorNames;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Component
public class RemoveFirstLineProcessor implements FileProcessor {
    @Override
    public String getName() {
        return ProcessorNames.REMOVE_FIRST_LINE;
    }

    @Override
    public FileProcessingContext process(FileProcessingContext context) {
        Path input = context.getCurrentFilePath();
        Path output = input.resolveSibling("01_remove_first_line_" + input.getFileName());

        try {
            List<String> lines = Files.readAllLines(input);
            List<String> withoutFirstLine = lines.size() <= 1 ? List.of() : lines.subList(1, lines.size());
            Files.write(output, withoutFirstLine);
            context.setCurrentFilePath(output);
            return context;
        } catch (IOException e) {
            throw new FileProcessingException("Failed in REMOVE_FIRST_LINE", e);
        }
    }
}
