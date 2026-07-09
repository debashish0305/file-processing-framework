# File Processing Framework

A configurable Spring Boot + Maven framework for processing merchant files using a reusable pipeline:

```text
Input File
  -> Pre-processing processors
  -> Merchant business processor
  -> Post-processing processors
  -> Output File
```

The goal is to avoid creating separate hardcoded jobs for each merchant. Instead, the same framework executes different merchant pipelines based on configuration.

## Key Features

- Single common file-processing framework
- Merchant-specific pre-processing and post-processing chains
- Business logic separated from technical file transformation
- Processor registry, no long if/else blocks
- Sequential execution like Spring Batch steps
- Job and step audit tables using JPA
- H2 database for local testing
- REST endpoint to launch a job
- Easy to extend with new processors

## Technology Stack

- Java 17
- Spring Boot 3.x
- Maven
- Spring Web MVC
- Spring Data JPA
- H2 database
- Lombok

## Project Structure

```text
src/main/java/com/example/fileframework
├── audit          # Job and step audit entities/enums
├── config         # Merchant pipeline configuration properties
├── context        # Runtime processing context
├── dto            # Request/response DTOs
├── exception      # Framework exceptions
├── executor       # Pipeline executor
├── processor      # Processor interfaces and implementations
│   ├── business
│   ├── post
│   └── pre
├── registry       # Processor lookup registry
├── repository     # JPA repositories
├── resource       # REST controllers
└── service        # Job, config, and audit services
```

## How It Works

1. API receives `merchantId`, `fileType`, and `inputFilePath`.
2. Framework loads merchant pipeline config from `application.yml`.
3. Pre-processors execute sequentially.
4. Business processor executes merchant/file-specific validation.
5. Post-processors execute sequentially.
6. Output path and audit status are saved.

## Merchant Configuration

Configuration is currently defined in `src/main/resources/application.yml`.

```yaml
file-processing:
  merchants:
    merchant1:
      file-type: TRANSACTION
      header: "transactionId,accountNo,amount,status"
      pre-processors:
        - REMOVE_EMPTY_LINES
        - ADD_HEADER
        - LF_TO_CRLF
      business-processor: TRANSACTION_VALIDATION
      post-processors:
        - ADD_TRAILER
```

## Run Locally

```bash
mvn clean spring-boot:run
```

Application starts on:

```text
http://localhost:8080
```

H2 console:

```text
http://localhost:8080/h2-console
```

JDBC URL:

```text
jdbc:h2:mem:fileframework
```

Username:

```text
sa
```

Password is empty.

## Start a Job

Use the sample file provided under `samples/input`.

```bash
curl -X POST http://localhost:8080/api/file-jobs/start \
  -H "Content-Type: application/json" \
  -d '{
    "merchantId": "merchant1",
    "fileType": "TRANSACTION",
    "inputFilePath": "samples/input/merchant1_transactions.csv"
  }'
```

Example response:

```json
{
  "jobId": "generated-job-id",
  "merchantId": "merchant1",
  "fileType": "TRANSACTION",
  "status": "SUCCESS",
  "outputFilePath": "samples/input/post_add_trailer_business_validated_03_crlf_02_add_header_01_remove_empty_lines_merchant1_transactions.csv",
  "errorMessage": null
}
```

## Check Step Audit

```bash
curl http://localhost:8080/api/file-jobs/{jobId}/steps
```

## Existing Processors

### Pre-processors

| Processor Name | Purpose |
|---|---|
| `REMOVE_EMPTY_LINES` | Removes blank lines from the file |
| `ADD_HEADER` | Adds merchant configured header |
| `LF_TO_CRLF` | Converts line ending to CRLF |
| `REMOVE_FIRST_LINE` | Removes first line from the file |

### Business Processors

| Processor Name | Purpose |
|---|---|
| `TRANSACTION_VALIDATION` | Sample transaction validation |
| `SETTLEMENT_VALIDATION` | Sample settlement validation |

### Post-processors

| Processor Name | Purpose |
|---|---|
| `ADD_TRAILER` | Adds trailer with record count |
| `GENERATE_SUMMARY` | Creates a summary file |

## How to Add a New Processor

Create a class implementing `FileProcessor`:

```java
@Component
public class NormalizeDelimiterProcessor implements FileProcessor {
    @Override
    public String getName() {
        return "NORMALIZE_DELIMITER";
    }

    @Override
    public FileProcessingContext process(FileProcessingContext context) {
        // transformation logic
        return context;
    }
}
```

Then add it to a merchant config:

```yaml
pre-processors:
  - NORMALIZE_DELIMITER
```

No change is required in the executor because the processor is automatically registered by Spring.

## Production Improvements

Recommended next improvements:

- Move merchant pipeline config from YAML to DB
- Add file storage abstraction: local, SFTP, Azure Blob, S3
- Add retry/failure policy per processor
- Add rejected-record file generation
- Add Spring Batch outer orchestration for large files
- Add scheduler or message listener to start jobs
- Add Micrometer/Application Insights observability
- Add locking to avoid duplicate processing for same merchant/file
