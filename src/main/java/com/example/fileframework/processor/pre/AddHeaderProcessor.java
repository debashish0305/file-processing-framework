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
public class AddHeaderProcessor implements FileProcessor {
    @Override
    public String getName() {
        return ProcessorNames.ADD_HEADER;
    }

    @Override
    public FileProcessingContext process(FileProcessingContext context) {
        Path input = context.getCurrentFilePath();
        Path output = input.resolveSibling("02_add_header_" + input.getFileName());
        String header = String.valueOf(context.getAttribute("header"));

        try (BufferedWriter writer = Files.newBufferedWriter(output);
             Stream<String> lines = Files.lines(input)) {
            writer.write(header);
            writer.newLine();
            lines.forEach(line -> writeLine(writer, line));
            context.setCurrentFilePath(output);
            return context;
        } catch (IOException e) {
            throw new FileProcessingException("Failed in ADD_HEADER", e);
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
