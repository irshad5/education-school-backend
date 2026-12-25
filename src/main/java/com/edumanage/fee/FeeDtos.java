package com.edumanage.fee;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class FeeDtos {
    private FeeDtos() {}

    public record CreateFeeInvoiceRequest(
            @NotNull UUID studentId,
            @NotBlank @Size(max = 50) String invoiceNumber,
            @NotBlank @Size(max = 150) String feeTitle,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotNull LocalDate dueDate,
            String notes
    ) {}

    public record RecordPaymentRequest(
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotBlank @Size(max = 40) String paymentMethod,
            String notes
    ) {}

    public record FeeInvoiceResponse(
            UUID id,
            UUID studentId,
            String studentName,
            String admissionNumber,
            String className,
            String invoiceNumber,
            String feeTitle,
            BigDecimal amount,
            BigDecimal paidAmount,
            LocalDate dueDate,
            String status,
            String paymentMethod,
            Instant paidAt,
            String notes
    ) {}

    public record FeeReceiptResponse(
            UUID receiptId,
            String receiptNumber,
            Instant paidAt,
            String paymentMethod,
            BigDecimal amountPaidNow,
            String notes,
            UUID invoiceId,
            String invoiceNumber,
            String feeTitle,
            BigDecimal totalInvoiceAmount,
            BigDecimal totalPaidToDate,
            BigDecimal balanceRemaining,
            String invoiceStatus,
            String studentName,
            String admissionNumber,
            String className,
            String guardianName,
            String guardianPhone,
            String schoolName
    ) {}
}