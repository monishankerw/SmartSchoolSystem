package com.school.dto;

import com.school.entity.FeeStructure;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One fee head for a student: what is due, what is paid and what is pending. */
public class FeeDueView {

    private final FeeStructure feeStructure;
    private final BigDecimal paid;

    public FeeDueView(FeeStructure feeStructure, BigDecimal paid) {
        this.feeStructure = feeStructure;
        this.paid = paid == null ? BigDecimal.ZERO : paid;
    }

    public FeeStructure getFeeStructure() {
        return feeStructure;
    }

    public BigDecimal getAmount() {
        return feeStructure.getAmount();
    }

    public BigDecimal getPaid() {
        return paid;
    }

    public BigDecimal getBalance() {
        BigDecimal b = feeStructure.getAmount().subtract(paid);
        return b.signum() < 0 ? BigDecimal.ZERO : b;
    }

    public boolean isFullyPaid() {
        return getBalance().signum() == 0;
    }

    public boolean isOverdue() {
        return !isFullyPaid() && feeStructure.getDueDate().isBefore(LocalDate.now());
    }
}
