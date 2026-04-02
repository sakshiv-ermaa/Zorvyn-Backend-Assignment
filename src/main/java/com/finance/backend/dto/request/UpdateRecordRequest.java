package com.finance.backend.dto.request;

import com.finance.backend.enums.TransactionType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class UpdateRecordRequest {

    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    @Digits(integer = 13, fraction = 2, message = "Amount must have at most 2 decimal places")
    private BigDecimal amount;

    private TransactionType type;

    @Size(max = 100, message = "Category must be at most 100 characters")
    private String category;

    private LocalDate date;

    @Size(max = 500, message = "Notes must be at most 500 characters")
    private String notes;
}
