import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CsvReportUtil {

    private CsvReportUtil() {
    }

    public static void generate(
            Path outputFile,
            List<List<?>> beforeHeaderRows,
            List<String> headers,
            Iterable<? extends List<?>> dataRows,
            List<List<?>> afterDataRows
    ) throws IOException {

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setRecordSeparator("\r\n")
                .setNullString("")
                .get();

        try (BufferedWriter writer = Files.newBufferedWriter(
                    outputFile,
                    StandardCharsets.UTF_8);
             CSVPrinter csvPrinter = new CSVPrinter(writer, format)) {

            // Rows before header
            printRows(csvPrinter, beforeHeaderRows);

            // Actual column header
            if (headers != null && !headers.isEmpty()) {
                csvPrinter.printRecord(headers);
            }

            // Report data
            printRows(csvPrinter, dataRows);

            // Rows after the final data record
            printRows(csvPrinter, afterDataRows);
        }
    }

    private static void printRows(
            CSVPrinter csvPrinter,
            Iterable<? extends List<?>> rows
    ) throws IOException {

        if (rows == null) {
            return;
        }

        for (List<?> row : rows) {
            csvPrinter.printRecord(row);
        }
    }
}
