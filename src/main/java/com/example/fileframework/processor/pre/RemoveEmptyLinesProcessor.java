package com.example.fileframework.processor.pre;

import com.example.fileframework.context.FileProcessingContext;
import com.example.fileframework.exception.FileProcessingException;
import com.example.fileframework.processor.FileProcessor;
import com.example.fileframework.processor.ProcessorNames;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

@Component
public class RemoveEmptyLinesProcessor implements FileProcessor {
    @Override
    public String getName() {
        return ProcessorNames.REMOVE_EMPTY_LINES;
    }

    @Override
    public FileProcessingContext process(FileProcessingContext context) {
        Path input = context.getCurrentFilePath();
        Path output = input.resolveSibling("01_remove_empty_lines_" + input.getFileName());

        try (Stream<String> lines = Files.lines(input);
             BufferedWriter writer = Files.newBufferedWriter(output)) {
            lines.filter(line -> !line.trim().isEmpty()).forEach(line -> writeLine(writer, line));
            context.setCurrentFilePath(output);
            return context;
        } catch (IOException e) {
            throw new FileProcessingException("Failed in REMOVE_EMPTY_LINES", e);
        }
    }

    private void writeLine(BufferedWriter writer, String line) {
        try {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            throw new FileProcessingException("Failed to write line", e);
        }
    }
}
