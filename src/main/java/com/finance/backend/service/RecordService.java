package com.finance.backend.service;

import com.finance.backend.dto.request.CreateRecordRequest;
import com.finance.backend.dto.request.UpdateRecordRequest;
import com.finance.backend.dto.response.RecordResponse;
import com.finance.backend.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface RecordService {

    RecordResponse createRecord(CreateRecordRequest request, String creatorEmail);

    Page<RecordResponse> getRecords(TransactionType type,
                                    String category,
                                    LocalDate startDate,
                                    LocalDate endDate,
                                    String search,
                                    Pageable pageable);

    RecordResponse getRecordById(Long id);

    RecordResponse updateRecord(Long id, UpdateRecordRequest request);

    void deleteRecord(Long id);
}
