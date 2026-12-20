package com.school.dto;

import java.math.BigDecimal;
import java.util.List;

/** Figures and chart series for the admin dashboard. Chart series are serialised to JSON in the controller. */
public class DashboardStats {

    private long totalStudents;
    private long totalTeachers;
    private long totalEmployees;
    private long totalClasses;
    private BigDecimal feesCollectedYear = BigDecimal.ZERO;
    private BigDecimal feesExpectedYear = BigDecimal.ZERO;
    private BigDecimal feesCollectedMonth = BigDecimal.ZERO;
    private Double attendanceTodayPercent;
    private long attendanceMarkedToday;
    private long booksIssued;
    private long booksOverdue;
    private long transportStudents;
    private List<String> feeMonths = List.of();
    private List<BigDecimal> feeMonthTotals = List.of();
    private List<String> classLabels = List.of();
    private List<Long> classCounts = List.of();
    private List<String> attendanceDays = List.of();
    private List<Double> attendancePercents = List.of();
    private List<String> genderLabels = List.of();
    private List<Long> genderCounts = List.of();

    public BigDecimal getFeesPending() {
        BigDecimal pending = feesExpectedYear.subtract(feesCollectedYear);
        return pending.signum() < 0 ? BigDecimal.ZERO : pending;
    }

    public int getFeeCollectionPercent() {
        if (feesExpectedYear.signum() == 0) {
            return 0;
        }
        return feesCollectedYear.multiply(BigDecimal.valueOf(100))
                .divide(feesExpectedYear, 0, java.math.RoundingMode.HALF_UP).intValue();
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getTotalTeachers() {
        return totalTeachers;
    }

    public void setTotalTeachers(long totalTeachers) {
        this.totalTeachers = totalTeachers;
    }

    public long getTotalEmployees() {
        return totalEmployees;
    }

    public void setTotalEmployees(long totalEmployees) {
        this.totalEmployees = totalEmployees;
    }

    public long getTotalClasses() {
        return totalClasses;
    }

    public void setTotalClasses(long totalClasses) {
        this.totalClasses = totalClasses;
    }

    public BigDecimal getFeesCollectedYear() {
        return feesCollectedYear;
    }

    public void setFeesCollectedYear(BigDecimal feesCollectedYear) {
        this.feesCollectedYear = feesCollectedYear;
    }

    public BigDecimal getFeesExpectedYear() {
        return feesExpectedYear;
    }

    public void setFeesExpectedYear(BigDecimal feesExpectedYear) {
        this.feesExpectedYear = feesExpectedYear;
    }

    public BigDecimal getFeesCollectedMonth() {
        return feesCollectedMonth;
    }

    public void setFeesCollectedMonth(BigDecimal feesCollectedMonth) {
        this.feesCollectedMonth = feesCollectedMonth;
    }

    public Double getAttendanceTodayPercent() {
        return attendanceTodayPercent;
    }

    public void setAttendanceTodayPercent(Double attendanceTodayPercent) {
        this.attendanceTodayPercent = attendanceTodayPercent;
    }

    public long getAttendanceMarkedToday() {
        return attendanceMarkedToday;
    }

    public void setAttendanceMarkedToday(long attendanceMarkedToday) {
        this.attendanceMarkedToday = attendanceMarkedToday;
    }

    public long getBooksIssued() {
        return booksIssued;
    }

    public void setBooksIssued(long booksIssued) {
        this.booksIssued = booksIssued;
    }

    public long getBooksOverdue() {
        return booksOverdue;
    }

    public void setBooksOverdue(long booksOverdue) {
        this.booksOverdue = booksOverdue;
    }

    public long getTransportStudents() {
        return transportStudents;
    }

    public void setTransportStudents(long transportStudents) {
        this.transportStudents = transportStudents;
    }

    public List<String> getFeeMonths() {
        return feeMonths;
    }

    public void setFeeMonths(List<String> feeMonths) {
        this.feeMonths = feeMonths;
    }

    public List<BigDecimal> getFeeMonthTotals() {
        return feeMonthTotals;
    }

    public void setFeeMonthTotals(List<BigDecimal> feeMonthTotals) {
        this.feeMonthTotals = feeMonthTotals;
    }

    public List<String> getClassLabels() {
        return classLabels;
    }

    public void setClassLabels(List<String> classLabels) {
        this.classLabels = classLabels;
    }

    public List<Long> getClassCounts() {
        return classCounts;
    }

    public void setClassCounts(List<Long> classCounts) {
        this.classCounts = classCounts;
    }

    public List<String> getAttendanceDays() {
        return attendanceDays;
    }

    public void setAttendanceDays(List<String> attendanceDays) {
        this.attendanceDays = attendanceDays;
    }

    public List<Double> getAttendancePercents() {
        return attendancePercents;
    }

    public void setAttendancePercents(List<Double> attendancePercents) {
        this.attendancePercents = attendancePercents;
    }

    public List<String> getGenderLabels() {
        return genderLabels;
    }

    public void setGenderLabels(List<String> genderLabels) {
        this.genderLabels = genderLabels;
    }

    public List<Long> getGenderCounts() {
        return genderCounts;
    }

    public void setGenderCounts(List<Long> genderCounts) {
        this.genderCounts = genderCounts;
    }
}
