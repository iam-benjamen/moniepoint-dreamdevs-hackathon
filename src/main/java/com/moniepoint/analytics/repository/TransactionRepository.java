package com.moniepoint.analytics.repository;

import com.moniepoint.analytics.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
    @Query(value = """
            SELECT merchant_id, SUM(amount) AS total_volume
            FROM transaction
            WHERE status = 'SUCCESS'
            GROUP BY merchant_id
            ORDER BY total_volume DESC
            LIMIT 1
            """, nativeQuery = true)
    List<Object[]> findTopMerchant();

    @Query(value = """
            SELECT TO_CHAR(event_timestamp, 'YYYY-MM') AS month,
                   COUNT(DISTINCT merchant_id) AS merchant_count
            FROM transaction
            WHERE status = 'SUCCESS'
              AND event_timestamp IS NOT NULL
            GROUP BY month
            ORDER BY month
            """, nativeQuery = true)
    List<Object[]> findMonthlyActiveMerchants();

    @Query(value = """
            SELECT product, COUNT(DISTINCT merchant_id) AS merchant_count
            FROM transaction
            GROUP BY product
            ORDER BY merchant_count DESC
            """, nativeQuery = true)
    List<Object[]> findProductAdoption();

    @Query(value = """
            SELECT event_type, COUNT(DISTINCT merchant_id) AS merchant_count
            FROM transaction
            WHERE product = 'KYC'
              AND status = 'SUCCESS'
            GROUP BY event_type
            """, nativeQuery = true)
    List<Object[]> findKycFunnel();

    @Query(value = """
            SELECT product,
                   ROUND(
                       COUNT(CASE WHEN status = 'FAILED' THEN 1 END) * 100.0 /
                       NULLIF(COUNT(CASE WHEN status IN ('SUCCESS', 'FAILED') THEN 1 END), 0),
                   1) AS failure_rate
            FROM transaction
            GROUP BY product
            ORDER BY failure_rate DESC
            """, nativeQuery = true)
    List<Object[]> findFailureRates();

    boolean existsByEventId(String eventId);
}