package com.finance.backend.service;

import com.finance.backend.dto.response.DashboardSummaryResponse;
import com.finance.backend.entity.FinancialRecord;
import com.finance.backend.entity.User;
import com.finance.backend.enums.Role;
import com.finance.backend.enums.TransactionType;
import com.finance.backend.repository.FinancialRecordRepository;
import com.finance.backend.service.impl.DashboardServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceImplTest {

    @Mock
    private FinancialRecordRepository recordRepository;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    private User adminUser;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .id(1L).name("Admin").email("admin@test.com")
                .role(Role.ADMIN).active(true).build();
    }

    @Test
    @DisplayName("getSummary — calculates net balance correctly")
    void getSummary_netBalanceIsIncomeMinusExpenses() {
        when(recordRepository.sumByType(TransactionType.INCOME))
                .thenReturn(new BigDecimal("10000.00"));
        when(recordRepository.sumByType(TransactionType.EXPENSE))
                .thenReturn(new BigDecimal("3500.00"));
        when(recordRepository.sumByCategory()).thenReturn(List.of());
        when(recordRepository.monthlyTrends(any(LocalDate.class))).thenReturn(List.of());
        when(recordRepository.findRecentRecords(any(Pageable.class))).thenReturn(List.of());

        DashboardSummaryResponse summary = dashboardService.getSummary();

        assertThat(summary.getTotalIncome()).isEqualByComparingTo("10000.00");
        assertThat(summary.getTotalExpenses()).isEqualByComparingTo("3500.00");
        assertThat(summary.getNetBalance()).isEqualByComparingTo("6500.00");
    }

    @Test
    @DisplayName("getSummary — category totals are populated correctly")
    void getSummary_categoryTotalsArePopulated() {
        when(recordRepository.sumByType(TransactionType.INCOME))
                .thenReturn(new BigDecimal("5000.00"));
        when(recordRepository.sumByType(TransactionType.EXPENSE))
                .thenReturn(new BigDecimal("2000.00"));
        when(recordRepository.sumByCategory()).thenReturn(List.of(
                new Object[]{"Salary", new BigDecimal("5000.00")},
                new Object[]{"Food",   new BigDecimal("1200.00")},
                new Object[]{"Rent",   new BigDecimal("800.00")}
        ));
        when(recordRepository.monthlyTrends(any(LocalDate.class))).thenReturn(List.of());
        when(recordRepository.findRecentRecords(any(Pageable.class))).thenReturn(List.of());

        DashboardSummaryResponse summary = dashboardService.getSummary();

        assertThat(summary.getCategoryTotals()).hasSize(3);
        assertThat(summary.getCategoryTotals().get("Salary")).isEqualByComparingTo("5000.00");
        assertThat(summary.getCategoryTotals().get("Food")).isEqualByComparingTo("1200.00");
    }

    @Test
    @DisplayName("getSummary — monthly trends are built with correct income and expense per month")
    void getSummary_monthlyTrendsAreGroupedCorrectly() {
        when(recordRepository.sumByType(TransactionType.INCOME))
                .thenReturn(BigDecimal.ZERO);
        when(recordRepository.sumByType(TransactionType.EXPENSE))
                .thenReturn(BigDecimal.ZERO);
        when(recordRepository.sumByCategory()).thenReturn(List.of());
        when(recordRepository.monthlyTrends(any(LocalDate.class))).thenReturn(List.of(
                new Object[]{"2024-03", "INCOME",  new BigDecimal("4000.00")},
                new Object[]{"2024-03", "EXPENSE", new BigDecimal("1500.00")},
                new Object[]{"2024-02", "INCOME",  new BigDecimal("3000.00")}
        ));
        when(recordRepository.findRecentRecords(any(Pageable.class))).thenReturn(List.of());

        DashboardSummaryResponse summary = dashboardService.getSummary();

        assertThat(summary.getMonthlyTrends()).hasSize(2);

        DashboardSummaryResponse.MonthlyTrendEntry march = summary.getMonthlyTrends().stream()
                .filter(e -> "2024-03".equals(e.getMonth())).findFirst().orElseThrow();

        assertThat(march.getIncome()).isEqualByComparingTo("4000.00");
        assertThat(march.getExpenses()).isEqualByComparingTo("1500.00");
        assertThat(march.getNet()).isEqualByComparingTo("2500.00");
    }

    @Test
    @DisplayName("getSummary — recent activity is mapped to RecordResponse list")
    void getSummary_recentActivityIsMapped() {
        FinancialRecord record = FinancialRecord.builder()
                .id(1L).amount(new BigDecimal("500.00")).type(TransactionType.EXPENSE)
                .category("Groceries").date(LocalDate.now()).deleted(false)
                .createdBy(adminUser).build();

        when(recordRepository.sumByType(TransactionType.INCOME)).thenReturn(BigDecimal.ZERO);
        when(recordRepository.sumByType(TransactionType.EXPENSE)).thenReturn(BigDecimal.ZERO);
        when(recordRepository.sumByCategory()).thenReturn(List.of());
        when(recordRepository.monthlyTrends(any(LocalDate.class))).thenReturn(List.of());
        when(recordRepository.findRecentRecords(any(Pageable.class))).thenReturn(List.of(record));

        DashboardSummaryResponse summary = dashboardService.getSummary();

        assertThat(summary.getRecentActivity()).hasSize(1);
        assertThat(summary.getRecentActivity().get(0).getCategory()).isEqualTo("Groceries");
    }
}
