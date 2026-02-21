package com.moniepoint.analytics.utils;

import com.moniepoint.analytics.model.File;
import com.moniepoint.analytics.repository.FileRepository;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import jakarta.annotation.PostConstruct;
import org.postgresql.copy.CopyManager;
import org.postgresql.core.BaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;

import javax.sql.DataSource;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Handles CSV ingestion on startup. Skips unchanged files using MD5 checksums.
 * Uses PostgreSQL CopyManager for high-performance bulk loading.
 */
@Component
public class CsvImporter {

    private static final Logger log = LoggerFactory.getLogger(CsvImporter.class);

    @Value("${app.data.path}")
    private String dataPath;

    private final DataSource dataSource;
    private final FileRepository fileRepository;
    private final CsvRowProcessor rowProcessor;

    public CsvImporter(DataSource dataSource, FileRepository fileRepository, CsvRowProcessor rowProcessor) {
        this.dataSource = dataSource;
        this.fileRepository = fileRepository;
        this.rowProcessor = rowProcessor;
    }

    @PostConstruct
    public void importCsvData() {
        Path dataDir = Paths.get(dataPath);
        if (!Files.exists(dataDir)) {
            log.warn("Data directory not found: {}", dataPath);
            return;
        }

        try (Stream<Path> files = Files.list(dataDir)) {
            files.filter(p -> p.getFileName().toString().endsWith(".csv"))
                    .sorted()
                    .forEach(this::importFile);
        } catch (IOException e) {
            log.error("Failed to scan data directory: {}", dataPath, e);
        }

        log.info("All files processed.");
    }

    private void importFile(Path filePath) {
        String fileName = filePath.getFileName().toString();
        String checksum = computeChecksum(filePath);
        if (checksum == null) return;

        Optional<File> existing = fileRepository.findByFileName(fileName);
        if (existing.isPresent()
                && "SUCCESS".equals(existing.get().getStatus())
                && checksum.equals(existing.get().getChecksum())) {
            log.info("Skipping unchanged file: {}", fileName);
            return;
        }

        log.info("Importing: {}", fileName);
        int[] counts = {0, 0};
        StringBuilder cleanCsv = new StringBuilder();

        try (CSVReader reader = new CSVReader(new FileReader(filePath.toFile()))) {
            List<String[]> rows = reader.readAll();
            Set<String> seenIds = new HashSet<>();

            for (int i = 1; i < rows.size(); i++) {
                String cleanRow = rowProcessor.process(rows.get(i));
                if (cleanRow == null) { counts[1]++; continue; }

                String eventId = rows.get(i)[0].trim();
                if (!seenIds.add(eventId)) { counts[1]++; continue; }

                cleanCsv.append(cleanRow).append("\n");
                counts[0]++;
            }

        } catch (IOException | CsvException e) {
            log.error("Failed to read file: {}", fileName, e);
            saveFileRecord(fileName, "FAILED", 0, 0, e.getMessage(), checksum);
            return;
        }

        bulkInsert(fileName, cleanCsv.toString(), counts, checksum);
    }

    private void bulkInsert(String fileName, String cleanCsv, int[] counts, String checksum) {
        try (Connection conn = dataSource.getConnection()) {
            conn.createStatement().execute(
                    "CREATE TEMP TABLE IF NOT EXISTS transaction_staging (LIKE transaction INCLUDING ALL)");
            conn.createStatement().execute("TRUNCATE transaction_staging");

            new CopyManager(conn.unwrap(BaseConnection.class)).copyIn("""
                    COPY transaction_staging (event_id, merchant_id, event_timestamp, product,
                    event_type, amount, status, channel, region, merchant_tier)
                    FROM STDIN WITH (FORMAT csv, NULL '\\N')
                    """, new StringReader(cleanCsv));

            conn.createStatement().execute("""
                    INSERT INTO transaction
                    SELECT * FROM transaction_staging
                    ON CONFLICT (event_id) DO NOTHING
                    """);

            saveFileRecord(fileName, "SUCCESS", counts[0], counts[1], null, checksum);
            log.info("Imported {} rows, skipped {} from {}", counts[0], counts[1], fileName);

        } catch (Exception e) {
            log.error("Bulk insert failed for file: {}", fileName, e);
            saveFileRecord(fileName, "FAILED", 0, counts[1], e.getMessage(), checksum);
        }
    }

    private String computeChecksum(Path filePath) {
        try {
            return DigestUtils.md5DigestAsHex(Files.newInputStream(filePath));
        } catch (IOException e) {
            log.error("Failed to compute checksum for: {}", filePath.getFileName(), e);
            return null;
        }
    }

    private void saveFileRecord(String fileName, String status, int imported,
                                int skipped, String error, String checksum) {
        File record = fileRepository.findByFileName(fileName).orElse(new File());
        record.setFileName(fileName);
        record.setStatus(status);
        record.setRowsImported(imported);
        record.setRowsSkipped(skipped);
        record.setImportedAt(LocalDateTime.now());
        record.setErrorMessage(error);
        record.setChecksum(checksum);
        fileRepository.save(record);
    }
}