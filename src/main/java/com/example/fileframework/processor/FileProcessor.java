package com.example.fileframework.processor;

import com.example.fileframework.context.FileProcessingContext;

public interface FileProcessor {
    String getName();
    FileProcessingContext process(FileProcessingContext context);
}
