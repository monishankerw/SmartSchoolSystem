package com.school.dto;

import com.school.entity.enums.AttendanceStatus;

import java.util.EnumMap;
import java.util.Map;

/** Per-teacher status counts for the monthly staff attendance report. */
public class TeacherAttendanceReportRow {

    private final Long teacherId;
    private final String employeeCode;
    private final String teacherName;
    private final Map<AttendanceStatus, Long> counts = new EnumMap<>(AttendanceStatus.class);

    public TeacherAttendanceReportRow(Long teacherId, String employeeCode, String teacherName) {
        this.teacherId = teacherId;
        this.employeeCode = employeeCode;
        this.teacherName = teacherName;
        for (AttendanceStatus s : AttendanceStatus.values()) {
            counts.put(s, 0L);
        }
    }

    public void add(AttendanceStatus status, long count) {
        counts.merge(status, count, Long::sum);
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public long getPresent() {
        return counts.get(AttendanceStatus.PRESENT);
    }

    public long getAbsent() {
        return counts.get(AttendanceStatus.ABSENT);
    }

    public long getLate() {
        return counts.get(AttendanceStatus.LATE);
    }

    public long getHalfDay() {
        return counts.get(AttendanceStatus.HALF_DAY);
    }

    public long getLeave() {
        return counts.get(AttendanceStatus.LEAVE);
    }

    public long getTotal() {
        return counts.values().stream().mapToLong(Long::longValue).sum();
    }

    /** Present + late + half-day as a percentage of marked days; null when nothing was marked. */
    public Double getAttendancePercent() {
        long total = getTotal();
        if (total == 0) {
            return null;
        }
        return Math.round((getPresent() + getLate() + getHalfDay()) * 1000.0 / total) / 10.0;
    }
}
