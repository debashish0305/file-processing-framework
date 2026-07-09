package com.example.fileframework;

import com.example.fileframework.config.FileProcessingProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(FileProcessingProperties.class)
public class FileProcessingFrameworkApplication {
    public static void main(String[] args) {
        SpringApplication.run(FileProcessingFrameworkApplication.class, args);
    }
}
