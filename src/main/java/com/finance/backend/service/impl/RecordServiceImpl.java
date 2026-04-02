package com.finance.backend.service.impl;

import com.finance.backend.dto.request.CreateRecordRequest;
import com.finance.backend.dto.request.UpdateRecordRequest;
import com.finance.backend.dto.response.RecordResponse;
import com.finance.backend.entity.FinancialRecord;
import com.finance.backend.entity.User;
import com.finance.backend.enums.TransactionType;
import com.finance.backend.exception.ResourceNotFoundException;
import com.finance.backend.repository.FinancialRecordRepository;
import com.finance.backend.repository.UserRepository;
import com.finance.backend.service.RecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class RecordServiceImpl implements RecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public RecordResponse createRecord(CreateRecordRequest request, String creatorEmail) {
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + creatorEmail));

        FinancialRecord record = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory().trim())
                .date(request.getDate())
                .notes(request.getNotes())
                .createdBy(creator)
                .build();

        return RecordResponse.from(recordRepository.save(record));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RecordResponse> getRecords(TransactionType type,
                                           String category,
                                           LocalDate startDate,
                                           LocalDate endDate,
                                           String search,
                                           Pageable pageable) {
        return recordRepository
                .findAllFiltered(type, category, startDate, endDate, search, pageable)
                .map(RecordResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public RecordResponse getRecordById(Long id) {
        return RecordResponse.from(findActiveRecordOrThrow(id));
    }

    @Override
    @Transactional
    public RecordResponse updateRecord(Long id, UpdateRecordRequest request) {
        FinancialRecord record = findActiveRecordOrThrow(id);

        if (request.getAmount()   != null) record.setAmount(request.getAmount());
        if (request.getType()     != null) record.setType(request.getType());
        if (request.getCategory() != null) record.setCategory(request.getCategory().trim());
        if (request.getDate()     != null) record.setDate(request.getDate());
        if (request.getNotes()    != null) record.setNotes(request.getNotes());

        return RecordResponse.from(recordRepository.save(record));
    }

    @Override
    @Transactional
    public void deleteRecord(Long id) {
        FinancialRecord record = findActiveRecordOrThrow(id);
        // Soft delete – preserves data integrity and audit trail
        record.setDeleted(true);
        recordRepository.save(record);
    }

    // -------------------------------------------------------
    // Helper
    // -------------------------------------------------------
    private FinancialRecord findActiveRecordOrThrow(Long id) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + id));
        if (record.isDeleted()) {
            throw new ResourceNotFoundException("Record not found with id: " + id);
        }
        return record;
    }
}
