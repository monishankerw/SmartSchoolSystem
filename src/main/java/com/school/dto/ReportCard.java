package com.school.dto;

import com.school.entity.Exam;
import com.school.entity.Mark;
import com.school.entity.Result;
import com.school.entity.Student;

import java.util.List;

/** Everything printed on a student's report card for one published exam. */
public class ReportCard {

    private final Student student;
    private final Exam exam;
    private final List<Mark> marks;
    private final Result result;
    private final AttendanceSummary attendance;

    public ReportCard(Student student, Exam exam, List<Mark> marks, Result result, AttendanceSummary attendance) {
        this.student = student;
        this.exam = exam;
        this.marks = marks;
        this.result = result;
        this.attendance = attendance;
    }

    public Student getStudent() {
        return student;
    }

    public Exam getExam() {
        return exam;
    }

    public List<Mark> getMarks() {
        return marks;
    }

    public Result getResult() {
        return result;
    }

    /** May be null when attendance is not available. */
    public AttendanceSummary getAttendance() {
        return attendance;
    }
}
