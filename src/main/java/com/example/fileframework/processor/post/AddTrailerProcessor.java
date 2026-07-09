package com.example.fileframework.processor.post;

import com.example.fileframework.context.FileProcessingContext;
import com.example.fileframework.exception.FileProcessingException;
import com.example.fileframework.processor.FileProcessor;
import com.example.fileframework.processor.ProcessorNames;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
public class AddTrailerProcessor implements FileProcessor {
    @Override
    public String getName() {
        return ProcessorNames.ADD_TRAILER;
    }

    @Override
    public FileProcessingContext process(FileProcessingContext context) {
        Path input = context.getCurrentFilePath();
        Path output = input.resolveSibling("post_add_trailer_" + input.getFileName());

        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(input));
            lines.add("TRAILER|recordCount=" + Math.max(lines.size() - 1, 0));
            Files.write(output, lines);
            context.setCurrentFilePath(output);
            context.setOutputFilePath(output);
            return context;
        } catch (IOException e) {
            throw new FileProcessingException("Failed in ADD_TRAILER", e);
        }
    }
}
