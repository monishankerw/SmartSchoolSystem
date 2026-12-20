package com.school.dto;

import java.math.BigDecimal;

/**
 * Result of prorating a salary structure for a month.
 * Rule: gross = structure gross x paidDays / workingDays; PF is prorated the same way, professional tax, TDS and
 * other deductions are fixed monthly amounts; deductions are capped at gross so the net is never negative.
 */
public class SalaryComputation {

    private final int workingDays;
    private final int paidDays;
    private final BigDecimal fullGross;
    private final BigDecimal gross;
    private final BigDecimal pf;
    private final BigDecimal professionalTax;
    private final BigDecimal tds;
    private final BigDecimal otherDeductions;
    private final BigDecimal deductions;
    private final BigDecimal net;

    public SalaryComputation(int workingDays, int paidDays, BigDecimal fullGross, BigDecimal gross, BigDecimal pf,
                             BigDecimal professionalTax, BigDecimal tds, BigDecimal otherDeductions,
                             BigDecimal deductions, BigDecimal net) {
        this.workingDays = workingDays;
        this.paidDays = paidDays;
        this.fullGross = fullGross;
        this.gross = gross;
        this.pf = pf;
        this.professionalTax = professionalTax;
        this.tds = tds;
        this.otherDeductions = otherDeductions;
        this.deductions = deductions;
        this.net = net;
    }

    public int getWorkingDays() {
        return workingDays;
    }

    public int getPaidDays() {
        return paidDays;
    }

    public BigDecimal getFullGross() {
        return fullGross;
    }

    public BigDecimal getGross() {
        return gross;
    }

    public BigDecimal getPf() {
        return pf;
    }

    public BigDecimal getProfessionalTax() {
        return professionalTax;
    }

    public BigDecimal getTds() {
        return tds;
    }

    public BigDecimal getOtherDeductions() {
        return otherDeductions;
    }

    public BigDecimal getDeductions() {
        return deductions;
    }

    public BigDecimal getNet() {
        return net;
    }
}
