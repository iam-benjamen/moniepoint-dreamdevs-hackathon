package com.moniepoint.analytics.utils;

import com.moniepoint.analytics.enums.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Handles validation and formatting of individual CSV rows
 * before bulk loading into the database.
 */
@Component
public class CsvRowProcessor {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public String process(String[] row) {
        try {
            if (row.length < 10) return null;

            String eventId = row[0].trim();
            String merchantId = row[1].trim();
            if (eventId.isEmpty() || merchantId.isEmpty()) return null;

            return String.join(",",
                    escapeCsv(eventId),
                    escapeCsv(merchantId),
                    formatTimestamp(row[2].trim()),
                    validateEnum(Product.class, row[3].trim()),
                    validateEnum(TransactionType.class, row[4].trim()),
                    formatAmount(row[5].trim()),
                    validateEnum(Status.class, row[6].trim()),
                    validateEnum(Channel.class, row[7].trim()),
                    escapeCsv(row[8].trim()),
                    validateEnum(MerchantTier.class, row[9].trim())
            );

        } catch (Exception e) {
            return null;
        }
    }

    private String formatTimestamp(String raw) {
        if (raw.isEmpty()) return "\\N";
        try {
            LocalDateTime.parse(raw, FORMATTER);
            return raw;
        } catch (DateTimeParseException e) {
            return "\\N";
        }
    }

    private String formatAmount(String raw) {
        try {
            return new BigDecimal(raw).toPlainString();
        } catch (NumberFormatException e) {
            return "0.00";
        }
    }

    private <T extends Enum<T>> String validateEnum(Class<T> enumClass, String value) {
        try {
            return Enum.valueOf(enumClass, value.toUpperCase()).name();
        } catch (IllegalArgumentException e) {
            return "\\N";
        }
    }

    private String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}