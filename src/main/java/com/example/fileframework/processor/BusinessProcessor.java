package com.example.fileframework.processor;

import com.example.fileframework.context.FileProcessingContext;

public interface BusinessProcessor {
    String getName();
    FileProcessingContext processBusiness(FileProcessingContext context);
}
