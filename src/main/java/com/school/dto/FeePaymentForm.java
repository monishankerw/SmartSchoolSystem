package com.school.dto;

import com.school.entity.enums.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class FeePaymentForm {

    @NotNull
    private Long studentId;

    @NotNull(message = "Select a fee")
    private Long feeStructureId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1.00", message = "Amount must be at least 1")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal amount;

    @NotNull(message = "Payment date is required")
    @PastOrPresent(message = "Payment date cannot be in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate paymentDate = LocalDate.now();

    @NotNull(message = "Payment mode is required")
    private PaymentMode paymentMode = PaymentMode.CASH;

    /** Idempotency key rendered into the form; a resubmission with the same key is rejected. */
    @NotBlank
    @Size(max = 64)
    private String paymentReference;

    @Size(max = 64)
    @Pattern(regexp = "^$|^[A-Za-z0-9/-]+$", message = "Transaction reference may contain letters, digits, / and -")
    private String transactionRef;

    @Size(max = 255)
    private String remarks;

    @AssertTrue(message = "Transaction / cheque reference is required for non-cash payments")
    public boolean isTransactionRefValid() {
        return paymentMode == null || paymentMode == PaymentMode.CASH
                || (transactionRef != null && !transactionRef.isBlank());
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getFeeStructureId() {
        return feeStructureId;
    }

    public void setFeeStructureId(Long feeStructureId) {
        this.feeStructureId = feeStructureId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public PaymentMode getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(PaymentMode paymentMode) {
        this.paymentMode = paymentMode;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }

    public String getTransactionRef() {
        return transactionRef;
    }

    public void setTransactionRef(String transactionRef) {
        this.transactionRef = transactionRef;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
