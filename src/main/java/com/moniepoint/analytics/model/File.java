package com.moniepoint.analytics.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "file")
public class File {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "file_name", unique = true, nullable = false)
    private String fileName;

    @Column(name = "imported_at", nullable = false)
    private LocalDateTime importedAt;

    @Column(name = "status", nullable = false)
    private String status; // SUCCESS or FAILED

    @Column(name = "rows_imported")
    private int rowsImported;

    @Column(name = "rows_skipped")
    private int rowsSkipped;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "checksum")
    private String checksum;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public LocalDateTime getImportedAt() { return importedAt; }
    public void setImportedAt(LocalDateTime importedAt) { this.importedAt = importedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getRowsImported() { return rowsImported; }
    public void setRowsImported(int rowsImported) { this.rowsImported = rowsImported; }

    public int getRowsSkipped() { return rowsSkipped; }
    public void setRowsSkipped(int rowsSkipped) { this.rowsSkipped = rowsSkipped; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public String getChecksum() { return checksum; }
    public void setChecksum(String checksum) { this.checksum = checksum; }
}
