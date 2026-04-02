package com.finance.backend.repository;

import com.finance.backend.entity.FinancialRecord;
import com.finance.backend.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    // -------------------------------------------------------
    // Filtered listing (non-deleted) with pagination & search
    // -------------------------------------------------------
    @Query("""
            SELECT r FROM FinancialRecord r
            WHERE r.deleted = false
              AND (:type       IS NULL OR r.type     = :type)
              AND (:category   IS NULL OR LOWER(r.category) LIKE LOWER(CONCAT('%', :category, '%')))
              AND (:startDate  IS NULL OR r.date    >= :startDate)
              AND (:endDate    IS NULL OR r.date    <= :endDate)
              AND (:search     IS NULL OR LOWER(r.notes) LIKE LOWER(CONCAT('%', :search, '%'))
                                      OR LOWER(r.category) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<FinancialRecord> findAllFiltered(
            @Param("type")      TransactionType type,
            @Param("category")  String category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate")   LocalDate endDate,
            @Param("search")    String search,
            Pageable pageable
    );

    // -------------------------------------------------------
    // Dashboard aggregation
    // -------------------------------------------------------

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.deleted = false AND r.type = :type")
    BigDecimal sumByType(@Param("type") TransactionType type);

    @Query("""
            SELECT r.category, COALESCE(SUM(r.amount), 0)
            FROM FinancialRecord r
            WHERE r.deleted = false
            GROUP BY r.category
            ORDER BY SUM(r.amount) DESC
            """)
    List<Object[]> sumByCategory();

    @Query("""
            SELECT FUNCTION('TO_CHAR', r.date, 'YYYY-MM') as month,
                   r.type,
                   COALESCE(SUM(r.amount), 0)
            FROM FinancialRecord r
            WHERE r.deleted = false
              AND r.date >= :since
            GROUP BY FUNCTION('TO_CHAR', r.date, 'YYYY-MM'), r.type
            ORDER BY month DESC
            """)
    List<Object[]> monthlyTrends(@Param("since") LocalDate since);

    // Recent N records
    @Query("SELECT r FROM FinancialRecord r WHERE r.deleted = false ORDER BY r.date DESC, r.createdAt DESC")
    List<FinancialRecord> findRecentRecords(Pageable pageable);
}
