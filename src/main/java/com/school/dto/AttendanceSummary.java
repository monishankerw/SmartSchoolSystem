package com.school.dto;

import com.school.entity.enums.AttendanceStatus;

import java.util.EnumMap;
import java.util.Map;

/** Attendance counts per status for a student over a date range. PRESENT, LATE and HALF_DAY count as attended. */
public class AttendanceSummary {

    private long present;
    private long absent;
    private long late;
    private long halfDay;
    private long leave;

    public AttendanceSummary() {
    }

    public static AttendanceSummary of(Map<AttendanceStatus, Long> counts) {
        AttendanceSummary s = new AttendanceSummary();
        counts.forEach(s::add);
        return s;
    }

    public void add(AttendanceStatus status, long count) {
        if (status == null) {
            return;
        }
        switch (status) {
            case PRESENT -> present += count;
            case ABSENT -> absent += count;
            case LATE -> late += count;
            case HALF_DAY -> halfDay += count;
            case LEAVE -> leave += count;
        }
    }

    public long getPresent() {
        return present;
    }

    public long getAbsent() {
        return absent;
    }

    public long getLate() {
        return late;
    }

    public long getHalfDay() {
        return halfDay;
    }

    public long getLeave() {
        return leave;
    }

    public long getTotal() {
        return present + absent + late + halfDay + leave;
    }

    public long getAttended() {
        return present + late + halfDay;
    }

    /** Attendance percentage rounded to one decimal; 0 when nothing has been marked. */
    public double getPercent() {
        long total = getTotal();
        return total == 0 ? 0.0 : Math.round(getAttended() * 1000.0 / total) / 10.0;
    }

    public boolean isHasData() {
        return getTotal() > 0;
    }

    public Map<AttendanceStatus, Long> getCounts() {
        Map<AttendanceStatus, Long> m = new EnumMap<>(AttendanceStatus.class);
        m.put(AttendanceStatus.PRESENT, present);
        m.put(AttendanceStatus.ABSENT, absent);
        m.put(AttendanceStatus.LATE, late);
        m.put(AttendanceStatus.HALF_DAY, halfDay);
        m.put(AttendanceStatus.LEAVE, leave);
        return m;
    }
}
