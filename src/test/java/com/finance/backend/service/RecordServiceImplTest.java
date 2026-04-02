package com.finance.backend.service;

import com.finance.backend.dto.request.CreateRecordRequest;
import com.finance.backend.dto.request.UpdateRecordRequest;
import com.finance.backend.dto.response.RecordResponse;
import com.finance.backend.entity.FinancialRecord;
import com.finance.backend.entity.User;
import com.finance.backend.enums.Role;
import com.finance.backend.enums.TransactionType;
import com.finance.backend.exception.ResourceNotFoundException;
import com.finance.backend.repository.FinancialRecordRepository;
import com.finance.backend.repository.UserRepository;
import com.finance.backend.service.impl.RecordServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecordServiceImplTest {

    @Mock
    private FinancialRecordRepository recordRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RecordServiceImpl recordService;

    private User adminUser;
    private FinancialRecord sampleRecord;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .id(1L)
                .name("Test Admin")
                .email("admin@test.com")
                .role(Role.ADMIN)
                .active(true)
                .build();

        sampleRecord = FinancialRecord.builder()
                .id(10L)
                .amount(new BigDecimal("2500.00"))
                .type(TransactionType.INCOME)
                .category("Salary")
                .date(LocalDate.of(2024, 3, 1))
                .notes("March salary")
                .deleted(false)
                .createdBy(adminUser)
                .build();
    }

    // -------------------------------------------------------
    // createRecord
    // -------------------------------------------------------

    @Test
    @DisplayName("createRecord — saves and returns a RecordResponse")
    void createRecord_success() {
        CreateRecordRequest request = new CreateRecordRequest();
        request.setAmount(new BigDecimal("2500.00"));
        request.setType(TransactionType.INCOME);
        request.setCategory("Salary");
        request.setDate(LocalDate.of(2024, 3, 1));
        request.setNotes("March salary");

        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(adminUser));
        when(recordRepository.save(any(FinancialRecord.class))).thenReturn(sampleRecord);

        RecordResponse response = recordService.createRecord(request, "admin@test.com");

        assertThat(response).isNotNull();
        assertThat(response.getAmount()).isEqualByComparingTo("2500.00");
        assertThat(response.getType()).isEqualTo(TransactionType.INCOME);
        assertThat(response.getCategory()).isEqualTo("Salary");

        verify(recordRepository, times(1)).save(any(FinancialRecord.class));
    }

    @Test
    @DisplayName("createRecord — trims whitespace from category")
    void createRecord_trimsCategoryWhitespace() {
        CreateRecordRequest request = new CreateRecordRequest();
        request.setAmount(new BigDecimal("100.00"));
        request.setType(TransactionType.EXPENSE);
        request.setCategory("  Food  ");
        request.setDate(LocalDate.now());

        FinancialRecord saved = FinancialRecord.builder()
                .id(2L).amount(new BigDecimal("100.00")).type(TransactionType.EXPENSE)
                .category("Food").date(LocalDate.now()).deleted(false).createdBy(adminUser).build();

        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(adminUser));
        when(recordRepository.save(argThat(r -> "Food".equals(r.getCategory())))).thenReturn(saved);

        RecordResponse response = recordService.createRecord(request, "admin@test.com");

        assertThat(response.getCategory()).isEqualTo("Food");
    }

    // -------------------------------------------------------
    // getRecordById
    // -------------------------------------------------------

    @Test
    @DisplayName("getRecordById — returns record when found and not deleted")
    void getRecordById_found() {
        when(recordRepository.findById(10L)).thenReturn(Optional.of(sampleRecord));

        RecordResponse response = recordService.getRecordById(10L);

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getCategory()).isEqualTo("Salary");
    }

    @Test
    @DisplayName("getRecordById — throws ResourceNotFoundException for unknown id")
    void getRecordById_notFound() {
        when(recordRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> recordService.getRecordById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("getRecordById — throws ResourceNotFoundException for soft-deleted record")
    void getRecordById_softDeleted() {
        sampleRecord.setDeleted(true);
        when(recordRepository.findById(10L)).thenReturn(Optional.of(sampleRecord));

        assertThatThrownBy(() -> recordService.getRecordById(10L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // -------------------------------------------------------
    // updateRecord
    // -------------------------------------------------------

    @Test
    @DisplayName("updateRecord — partial update only changes provided fields")
    void updateRecord_partialUpdate() {
        UpdateRecordRequest request = new UpdateRecordRequest();
        request.setCategory("Freelance");   // only updating category

        when(recordRepository.findById(10L)).thenReturn(Optional.of(sampleRecord));
        when(recordRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RecordResponse response = recordService.updateRecord(10L, request);

        assertThat(response.getCategory()).isEqualTo("Freelance");
        assertThat(response.getAmount()).isEqualByComparingTo("2500.00"); // unchanged
        assertThat(response.getType()).isEqualTo(TransactionType.INCOME);  // unchanged
    }

    // -------------------------------------------------------
    // deleteRecord (soft delete)
    // -------------------------------------------------------

    @Test
    @DisplayName("deleteRecord — sets deleted=true, never hard-deletes")
    void deleteRecord_setsDeletedFlag() {
        when(recordRepository.findById(10L)).thenReturn(Optional.of(sampleRecord));
        when(recordRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        recordService.deleteRecord(10L);

        assertThat(sampleRecord.isDeleted()).isTrue();
        verify(recordRepository, times(1)).save(sampleRecord);
        verify(recordRepository, never()).delete(any());
    }

    // -------------------------------------------------------
    // getRecords (filter delegation)
    // -------------------------------------------------------

    @Test
    @DisplayName("getRecords — delegates to repository and maps to response")
    void getRecords_returnsPagedResults() {
        Page<FinancialRecord> repoPage = new PageImpl<>(List.of(sampleRecord));
        when(recordRepository.findAllFiltered(any(), any(), any(), any(), any(), any()))
                .thenReturn(repoPage);

        Page<RecordResponse> result = recordService.getRecords(
                null, null, null, null, null, PageRequest.of(0, 20));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(10L);
    }
}
