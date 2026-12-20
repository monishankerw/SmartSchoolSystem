package com.school.dto;

import com.school.entity.enums.PaymentMode;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Salary disbursement for one employee and month. Working/paid days default on the server when left blank. */
public class SalaryPaymentForm {
    @NotNull(message = "Select an employee")
    private Long employeeId;

    @NotBlank(message = "Salary month is required")
    @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "Month must be in yyyy-MM format")
    private String salaryMonth;

    @Min(value = 1, message = "Working days must be at least 1")
    @Max(value = 31, message = "Working days cannot exceed 31")
    private Integer workingDays;

    @Min(value = 0, message = "Paid days cannot be negative")
    @Max(value = 31, message = "Paid days cannot exceed 31")
    private Integer paidDays;

    @NotNull(message = "Payment date is required")
    @PastOrPresent(message = "Payment date cannot be in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate paymentDate = LocalDate.now();

    @NotNull(message = "Payment mode is required")
    private PaymentMode paymentMode = PaymentMode.BANK_TRANSFER;

    /** Idempotency key rendered as a hidden field; a resubmission returns the original payment. */
    @NotBlank
    @Size(max = 64)
    private String paymentReference;

    @Size(max = 40)
    @Pattern(regexp = "^$|^[A-Za-z0-9/-]+$", message = "Transaction reference may contain letters, digits, / and -")
    private String transactionRef;

    @Size(max = 200)
    private String remarks;

    @AssertTrue(message = "Transaction / cheque reference is required for non-cash payments")
    public boolean isTransactionRefValid() {
        return paymentMode == null || paymentMode == PaymentMode.CASH
                || (transactionRef != null && !transactionRef.isBlank());
    }

    @AssertTrue(message = "Paid days cannot exceed working days")
    public boolean isPaidDaysValid() {
        return paidDays == null || workingDays == null || paidDays <= workingDays;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getSalaryMonth() {
        return salaryMonth;
    }

    public void setSalaryMonth(String salaryMonth) {
        this.salaryMonth = salaryMonth;
    }

    public Integer getWorkingDays() {
        return workingDays;
    }

    public void setWorkingDays(Integer workingDays) {
        this.workingDays = workingDays;
    }

    public Integer getPaidDays() {
        return paidDays;
    }

    public void setPaidDays(Integer paidDays) {
        this.paidDays = paidDays;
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
