package com.school.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Marks of every student of the exam's class in one subject. Display fields are never trusted on save. */
public class MarksEntryForm {

    /** Taken from the URL by the controller. */
    private Long examId;

    @NotNull(message = "Select a subject")
    private Long subjectId;

    @Valid
    private List<Row> rows = new ArrayList<>();

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public List<Row> getRows() {
        return rows;
    }

    public void setRows(List<Row> rows) {
        this.rows = rows;
    }

    public static class Row {

        @NotNull
        private Long studentId;

        @DecimalMin(value = "0", message = "Marks cannot be negative")
        @Digits(integer = 4, fraction = 2, message = "Use at most 2 decimal places")
        private BigDecimal marksObtained;

        private boolean absent;

        @Size(max = 255)
        private String remarks;

        /** Display only. */
        private String studentName;
        private String admissionNo;
        private Integer rollNumber;
        private String sectionName;
        private String grade;

        public Row() {
        }

        public Row(Long studentId, BigDecimal marksObtained, boolean absent, String remarks) {
            this.studentId = studentId;
            this.marksObtained = marksObtained;
            this.absent = absent;
            this.remarks = remarks;
        }

        public Long getStudentId() {
            return studentId;
        }

        public void setStudentId(Long studentId) {
            this.studentId = studentId;
        }

        public BigDecimal getMarksObtained() {
            return marksObtained;
        }

        public void setMarksObtained(BigDecimal marksObtained) {
            this.marksObtained = marksObtained;
        }

        public boolean isAbsent() {
            return absent;
        }

        public void setAbsent(boolean absent) {
            this.absent = absent;
        }

        public String getRemarks() {
            return remarks;
        }

        public void setRemarks(String remarks) {
            this.remarks = remarks;
        }

        public String getStudentName() {
            return studentName;
        }

        public void setStudentName(String studentName) {
            this.studentName = studentName;
        }

        public String getAdmissionNo() {
            return admissionNo;
        }

        public void setAdmissionNo(String admissionNo) {
            this.admissionNo = admissionNo;
        }

        public Integer getRollNumber() {
            return rollNumber;
        }

        public void setRollNumber(Integer rollNumber) {
            this.rollNumber = rollNumber;
        }

        public String getSectionName() {
            return sectionName;
        }

        public void setSectionName(String sectionName) {
            this.sectionName = sectionName;
        }

        public String getGrade() {
            return grade;
        }

        public void setGrade(String grade) {
            this.grade = grade;
        }
    }
}
