package com.finance.backend.service.impl;

import com.finance.backend.dto.response.DashboardSummaryResponse;
import com.finance.backend.dto.response.DashboardSummaryResponse.MonthlyTrendEntry;
import com.finance.backend.dto.response.RecordResponse;
import com.finance.backend.entity.FinancialRecord;
import com.finance.backend.enums.TransactionType;
import com.finance.backend.repository.FinancialRecordRepository;
import com.finance.backend.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final FinancialRecordRepository recordRepository;

    private static final int RECENT_RECORDS_LIMIT = 10;
    private static final int MONTHS_OF_TRENDS     = 6;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {

        // ---- Totals ----
        BigDecimal totalIncome   = recordRepository.sumByType(TransactionType.INCOME);
        BigDecimal totalExpenses = recordRepository.sumByType(TransactionType.EXPENSE);
        BigDecimal netBalance    = totalIncome.subtract(totalExpenses);

        // ---- Category totals ----
        Map<String, BigDecimal> categoryTotals = new LinkedHashMap<>();
        recordRepository.sumByCategory().forEach(row ->
                categoryTotals.put((String) row[0], (BigDecimal) row[1]));

        // ---- Monthly trends (last N months) ----
        LocalDate since = LocalDate.now().withDayOfMonth(1)
                                         .minusMonths(MONTHS_OF_TRENDS - 1L);
        List<MonthlyTrendEntry> monthlyTrends = buildMonthlyTrends(
                recordRepository.monthlyTrends(since));

        // ---- Recent activity ----
        List<RecordResponse> recent = recordRepository
                .findRecentRecords(PageRequest.of(0, RECENT_RECORDS_LIMIT))
                .stream()
                .map(RecordResponse::from)
                .collect(Collectors.toList());

        return DashboardSummaryResponse.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .categoryTotals(categoryTotals)
                .monthlyTrends(monthlyTrends)
                .recentActivity(recent)
                .build();
    }

    // -------------------------------------------------------
    // Helper: pivot raw (month, type, amount) rows into entries
    // -------------------------------------------------------
    private List<MonthlyTrendEntry> buildMonthlyTrends(List<Object[]> rawRows) {
        // Aggregate: month -> { INCOME -> amount, EXPENSE -> amount }
        Map<String, Map<TransactionType, BigDecimal>> pivot = new LinkedHashMap<>();

        for (Object[] row : rawRows) {
            String          month  = (String) row[0];
            // JPA may return the enum column as a TransactionType or as a String depending
            // on the JPQL projection — handle both to avoid ClassCastException at runtime.
            TransactionType type   = (row[1] instanceof TransactionType t)
                    ? t
                    : TransactionType.valueOf(row[1].toString());
            BigDecimal      amount = (BigDecimal) row[2];

            pivot.computeIfAbsent(month, k -> new EnumMap<>(TransactionType.class))
                 .put(type, amount);
        }

        return pivot.entrySet().stream()
                .map(e -> {
                    BigDecimal income   = e.getValue().getOrDefault(TransactionType.INCOME,   BigDecimal.ZERO);
                    BigDecimal expenses = e.getValue().getOrDefault(TransactionType.EXPENSE,  BigDecimal.ZERO);
                    return MonthlyTrendEntry.builder()
                            .month(e.getKey())
                            .income(income)
                            .expenses(expenses)
                            .net(income.subtract(expenses))
                            .build();
                })
                .collect(Collectors.toList());
    }
}
