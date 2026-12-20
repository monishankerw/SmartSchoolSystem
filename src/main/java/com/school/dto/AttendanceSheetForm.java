package com.school.dto;

import com.school.entity.enums.AttendanceStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Daily attendance sheet of one section. Display fields of the rows are never trusted on save. */
public class AttendanceSheetForm {

    @NotNull(message = "Select a section")
    private Long sectionId;

    @NotNull(message = "Select a date")
    @PastOrPresent(message = "Attendance cannot be marked for a future date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    @Valid
    private List<Row> rows = new ArrayList<>();

    public Long getSectionId() {
        return sectionId;
    }

    public void setSectionId(Long sectionId) {
        this.sectionId = sectionId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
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

        @NotNull(message = "Choose a status")
        private AttendanceStatus status;

        @Size(max = 255)
        private String remarks;

        /** Display only. */
        private String studentName;
        private String admissionNo;
        private Integer rollNumber;

        public Row() {
        }

        public Row(Long studentId, AttendanceStatus status, String remarks) {
            this.studentId = studentId;
            this.status = status;
            this.remarks = remarks;
        }

        public Long getStudentId() {
            return studentId;
        }

        public void setStudentId(Long studentId) {
            this.studentId = studentId;
        }

        public AttendanceStatus getStatus() {
            return status;
        }

        public void setStatus(AttendanceStatus status) {
            this.status = status;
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
    }
}
