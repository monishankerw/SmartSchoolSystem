package com.school.dto;

import com.school.entity.Student;

import java.math.BigDecimal;

/** Student with outstanding fee for the pending-fees report. */
public class PendingFeeRow {

    private final Student student;
    private final BigDecimal totalDue;
    private final BigDecimal totalPaid;
    private final long overdueHeads;

    public PendingFeeRow(Student student, BigDecimal totalDue, BigDecimal totalPaid, long overdueHeads) {
        this.student = student;
        this.totalDue = totalDue;
        this.totalPaid = totalPaid;
        this.overdueHeads = overdueHeads;
    }

    public Student getStudent() {
        return student;
    }

    public BigDecimal getTotalDue() {
        return totalDue;
    }

    public BigDecimal getTotalPaid() {
        return totalPaid;
    }

    public BigDecimal getBalance() {
        return totalDue.subtract(totalPaid);
    }

    public long getOverdueHeads() {
        return overdueHeads;
    }
}
