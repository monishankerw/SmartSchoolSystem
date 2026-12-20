package com.school.dto;

import com.school.entity.enums.AttendanceStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** One day's staff attendance sheet; rows bind as rows[0].status, rows[0].checkIn ... */
public class TeacherAttendanceSheetForm {

    @NotNull(message = "Date is required")
    @PastOrPresent(message = "Attendance cannot be marked for a future date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    @Valid
    private List<Row> rows = new ArrayList<>();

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
        private Long teacherId;

        /** Display only (filled by the service, not trusted from the request). */
        private String teacherName;

        /** Display only. */
        private String employeeCode;

        @NotNull(message = "Select a status for every teacher")
        private AttendanceStatus status;

        @DateTimeFormat(pattern = "HH:mm")
        private LocalTime checkIn;

        @DateTimeFormat(pattern = "HH:mm")
        private LocalTime checkOut;

        @Size(max = 255)
        private String remarks;

        public Long getTeacherId() {
            return teacherId;
        }

        public void setTeacherId(Long teacherId) {
            this.teacherId = teacherId;
        }

        public String getTeacherName() {
            return teacherName;
        }

        public void setTeacherName(String teacherName) {
            this.teacherName = teacherName;
        }

        public String getEmployeeCode() {
            return employeeCode;
        }

        public void setEmployeeCode(String employeeCode) {
            this.employeeCode = employeeCode;
        }

        public AttendanceStatus getStatus() {
            return status;
        }

        public void setStatus(AttendanceStatus status) {
            this.status = status;
        }

        public LocalTime getCheckIn() {
            return checkIn;
        }

        public void setCheckIn(LocalTime checkIn) {
            this.checkIn = checkIn;
        }

        public LocalTime getCheckOut() {
            return checkOut;
        }

        public void setCheckOut(LocalTime checkOut) {
            this.checkOut = checkOut;
        }

        public String getRemarks() {
            return remarks;
        }

        public void setRemarks(String remarks) {
            this.remarks = remarks;
        }
    }
}
