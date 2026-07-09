package com.example.fileframework;

import com.example.fileframework.dto.FileProcessingRequestDTO;
import com.example.fileframework.dto.FileProcessingResultDTO;
import com.example.fileframework.service.FileProcessingJobService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class FileProcessingJobServiceIntegrationTest {

    @Autowired
    private FileProcessingJobService jobService;

    @Test
    void shouldProcessMerchant1Pipeline(@TempDir Path tempDir) throws Exception {
        Path input = tempDir.resolve("merchant1.csv");
        Files.writeString(input, "T001,A100,100,NEW\n\nT002,A200,200,NEW\n");

        FileProcessingRequestDTO request = new FileProcessingRequestDTO();
        request.setMerchantId("merchant1");
        request.setFileType("TRANSACTION");
        request.setInputFilePath(input.toString());

        FileProcessingResultDTO result = jobService.startJob(request);

        assertThat(result.getStatus()).isEqualTo("SUCCESS");
        assertThat(result.getOutputFilePath()).isNotBlank();
        assertThat(Files.exists(Path.of(result.getOutputFilePath()))).isTrue();
        assertThat(Files.readString(Path.of(result.getOutputFilePath()))).contains("TRAILER|recordCount=");
    }
}
