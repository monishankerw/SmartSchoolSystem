package com.school.dto;

import com.school.entity.Student;

/** One line of the monthly section attendance report. */
public class AttendanceReportRow {

    private final Student student;
    private final AttendanceSummary summary;

    public AttendanceReportRow(Student student, AttendanceSummary summary) {
        this.student = student;
        this.summary = summary;
    }

    public Student getStudent() {
        return student;
    }

    public AttendanceSummary getSummary() {
        return summary;
    }
}
