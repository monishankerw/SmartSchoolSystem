package com.school.dto;

import com.school.entity.Employee;
import com.school.entity.SalaryPayment;
import com.school.entity.SalaryStructure;
import com.school.entity.enums.PaymentStatus;

/** One employee's line in the monthly payroll: structure, existing payment (if any) and the default computation. */
public class PayrollRow {

    private final Employee employee;
    private final SalaryStructure structure;
    private final SalaryPayment payment;
    private final SalaryComputation computation;
    private final boolean attendanceBased;

    public PayrollRow(Employee employee, SalaryStructure structure, SalaryPayment payment,
                      SalaryComputation computation, boolean attendanceBased) {
        this.employee = employee;
        this.structure = structure;
        this.payment = payment;
        this.computation = computation;
        this.attendanceBased = attendanceBased;
    }

    public boolean isPaid() {
        return payment != null && payment.getStatus() == PaymentStatus.SUCCESS;
    }

    public boolean isCancelled() {
        return payment != null && payment.getStatus() == PaymentStatus.CANCELLED;
    }

    public Employee getEmployee() {
        return employee;
    }

    public SalaryStructure getStructure() {
        return structure;
    }

    public SalaryPayment getPayment() {
        return payment;
    }

    public SalaryComputation getComputation() {
        return computation;
    }

    /** True when the default paid days came from staff attendance rather than the full month. */
    public boolean isAttendanceBased() {
        return attendanceBased;
    }
}
