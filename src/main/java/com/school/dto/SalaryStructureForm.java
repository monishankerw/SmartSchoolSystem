package com.school.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Monthly salary components of one employee (one structure per employee). */
public class SalaryStructureForm {
    private Long id;

    @NotNull(message = "Select an employee")
    private Long employeeId;

    @NotNull(message = "Required")
    @DecimalMin(value = "1.00", message = "Must be at least 1.00")
    @Digits(integer = 10, fraction = 2, message = "Up to 2 decimals")
    private BigDecimal basicPay;

    @NotNull(message = "Required")
    @DecimalMin(value = "0.00", message = "Must be at least 0.00")
    @Digits(integer = 10, fraction = 2, message = "Up to 2 decimals")
    private BigDecimal hra = BigDecimal.ZERO;

    @NotNull(message = "Required")
    @DecimalMin(value = "0.00", message = "Must be at least 0.00")
    @Digits(integer = 10, fraction = 2, message = "Up to 2 decimals")
    private BigDecimal da = BigDecimal.ZERO;

    @NotNull(message = "Required")
    @DecimalMin(value = "0.00", message = "Must be at least 0.00")
    @Digits(integer = 10, fraction = 2, message = "Up to 2 decimals")
    private BigDecimal conveyance = BigDecimal.ZERO;

    @NotNull(message = "Required")
    @DecimalMin(value = "0.00", message = "Must be at least 0.00")
    @Digits(integer = 10, fraction = 2, message = "Up to 2 decimals")
    private BigDecimal otherAllowances = BigDecimal.ZERO;

    @NotNull(message = "Required")
    @DecimalMin(value = "0.00", message = "Must be at least 0.00")
    @Digits(integer = 10, fraction = 2, message = "Up to 2 decimals")
    private BigDecimal pfDeduction = BigDecimal.ZERO;

    @NotNull(message = "Required")
    @DecimalMin(value = "0.00", message = "Must be at least 0.00")
    @Digits(integer = 10, fraction = 2, message = "Up to 2 decimals")
    private BigDecimal professionalTax = BigDecimal.ZERO;

    @NotNull(message = "Required")
    @DecimalMin(value = "0.00", message = "Must be at least 0.00")
    @Digits(integer = 10, fraction = 2, message = "Up to 2 decimals")
    private BigDecimal tds = BigDecimal.ZERO;

    @NotNull(message = "Required")
    @DecimalMin(value = "0.00", message = "Must be at least 0.00")
    @Digits(integer = 10, fraction = 2, message = "Up to 2 decimals")
    private BigDecimal otherDeductions = BigDecimal.ZERO;

    @NotNull(message = "Effective date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate effectiveFrom;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public BigDecimal getBasicPay() {
        return basicPay;
    }

    public void setBasicPay(BigDecimal basicPay) {
        this.basicPay = basicPay;
    }

    public BigDecimal getHra() {
        return hra;
    }

    public void setHra(BigDecimal hra) {
        this.hra = hra;
    }

    public BigDecimal getDa() {
        return da;
    }

    public void setDa(BigDecimal da) {
        this.da = da;
    }

    public BigDecimal getConveyance() {
        return conveyance;
    }

    public void setConveyance(BigDecimal conveyance) {
        this.conveyance = conveyance;
    }

    public BigDecimal getOtherAllowances() {
        return otherAllowances;
    }

    public void setOtherAllowances(BigDecimal otherAllowances) {
        this.otherAllowances = otherAllowances;
    }

    public BigDecimal getPfDeduction() {
        return pfDeduction;
    }

    public void setPfDeduction(BigDecimal pfDeduction) {
        this.pfDeduction = pfDeduction;
    }

    public BigDecimal getProfessionalTax() {
        return professionalTax;
    }

    public void setProfessionalTax(BigDecimal professionalTax) {
        this.professionalTax = professionalTax;
    }

    public BigDecimal getTds() {
        return tds;
    }

    public void setTds(BigDecimal tds) {
        this.tds = tds;
    }

    public BigDecimal getOtherDeductions() {
        return otherDeductions;
    }

    public void setOtherDeductions(BigDecimal otherDeductions) {
        this.otherDeductions = otherDeductions;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public void setEffectiveFrom(LocalDate effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }
}
