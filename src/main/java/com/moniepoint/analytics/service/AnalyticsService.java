package com.moniepoint.analytics.service;

import com.moniepoint.analytics.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class AnalyticsService {
    private final TransactionRepository transactionRepository;

    public AnalyticsService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Map<String, Object> getTopMerchant() {
        List<Object[]> result = transactionRepository.findTopMerchant();
        if (result.isEmpty()) return Collections.emptyMap();

        Object[] row = result.get(0);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("merchant_id", row[0]);
        response.put("total_volume", ((BigDecimal) row[1]).setScale(2, java.math.RoundingMode.HALF_UP));
        return response;
    }

    public Map<String, Long> getMonthlyActiveMerchants() {
        List<Object[]> results = transactionRepository.findMonthlyActiveMerchants();
        Map<String, Long> response = new LinkedHashMap<>();
        for (Object[] row : results) {
            response.put((String) row[0], ((Number) row[1]).longValue());
        }
        return response;
    }

    public Map<String, Long> getProductAdoption() {
        List<Object[]> results = transactionRepository.findProductAdoption();
        Map<String, Long> response = new LinkedHashMap<>();
        for (Object[] row : results) {
            response.put((String) row[0], ((Number) row[1]).longValue());
        }
        return response;
    }

    public Map<String, Long> getKycFunnel() {
        List<Object[]> results = transactionRepository.findKycFunnel();
        Map<String, Long> raw = new HashMap<>();
        for (Object[] row : results) {
            raw.put((String) row[0], ((Number) row[1]).longValue());
        }

        Map<String, Long> response = new LinkedHashMap<>();
        response.put("documents_submitted", raw.getOrDefault("DOCUMENT_SUBMITTED", 0L));
        response.put("verifications_completed", raw.getOrDefault("VERIFICATION_COMPLETED", 0L));
        response.put("tier_upgrades", raw.getOrDefault("TIER_UPGRADE", 0L));
        return response;
    }

    public List<Map<String, Object>> getFailureRates() {
        List<Object[]> results = transactionRepository.findFailureRates();
        List<Map<String, Object>> response = new ArrayList<>();
        for (Object[] row : results) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("product", row[0]);
            entry.put("failure_rate", row[1]);
            response.add(entry);
        }
        return response;
    }
}
