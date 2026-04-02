package com.finance.backend.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardSummaryResponse {

    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal netBalance;
    private Map<String, BigDecimal> categoryTotals;
    private List<MonthlyTrendEntry> monthlyTrends;
    private List<RecordResponse> recentActivity;

    @Data
    @Builder
    public static class MonthlyTrendEntry {
        private String month;       // e.g. "2024-03"
        private BigDecimal income;
        private BigDecimal expenses;
        private BigDecimal net;
    }
}
