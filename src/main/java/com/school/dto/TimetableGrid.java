package com.school.dto;

import com.school.entity.Timetable;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Weekly timetable grid: MONDAY..SATURDAY rows, periods 1..8 columns; empty slots are null. */
public class TimetableGrid {

    public static final int PERIODS = 8;
    public static final List<DayOfWeek> DAYS = List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);

    private final List<Row> rows = new ArrayList<>();
    private int entryCount;

    public TimetableGrid(List<Timetable> entries) {
        for (DayOfWeek day : DAYS) {
            rows.add(new Row(day));
        }
        for (Timetable t : entries) {
            int dayIndex = DAYS.indexOf(t.getDayOfWeek());
            int p = t.getPeriodNumber() == null ? 0 : t.getPeriodNumber();
            if (dayIndex >= 0 && p >= 1 && p <= PERIODS) {
                rows.get(dayIndex).cells[p - 1] = t;
                entryCount++;
            }
        }
    }

    public List<Row> getRows() {
        return rows;
    }

    public List<Integer> getPeriods() {
        List<Integer> periods = new ArrayList<>();
        for (int i = 1; i <= PERIODS; i++) {
            periods.add(i);
        }
        return periods;
    }

    public int getEntryCount() {
        return entryCount;
    }

    public boolean isEmpty() {
        return entryCount == 0;
    }

    /** Slot lookup, period is 1-based. */
    public Timetable get(DayOfWeek day, int period) {
        int dayIndex = DAYS.indexOf(day);
        if (dayIndex < 0 || period < 1 || period > PERIODS) {
            return null;
        }
        return rows.get(dayIndex).cells[period - 1];
    }

    public static class Row {
        private final DayOfWeek day;
        private final Timetable[] cells = new Timetable[PERIODS];

        Row(DayOfWeek day) {
            this.day = day;
        }

        public DayOfWeek getDay() {
            return day;
        }

        public List<Timetable> getCells() {
            return Collections.unmodifiableList(Arrays.asList(cells));
        }
    }
}
