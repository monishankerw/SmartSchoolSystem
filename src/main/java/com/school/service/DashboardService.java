package com.school.service;

import com.school.dto.DashboardStats;
import com.school.entity.AcademicYear;
import com.school.entity.enums.AttendanceStatus;
import com.school.entity.enums.BookIssueStatus;
import com.school.entity.enums.EmployeeStatus;
import com.school.entity.enums.StudentStatus;
import com.school.repository.BookIssueRepository;
import com.school.repository.EmployeeRepository;
import com.school.repository.FeePaymentRepository;
import com.school.repository.FeeStructureRepository;
import com.school.repository.SchoolClassRepository;
import com.school.repository.StudentAttendanceRepository;
import com.school.repository.StudentRepository;
import com.school.repository.StudentTransportRepository;
import com.school.repository.TeacherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Aggregated figures for the admin dashboard, computed with grouped queries (no per-row loading). */
@Service
public class DashboardService {

    private static final EnumSet<AttendanceStatus> PRESENT =
            EnumSet.of(AttendanceStatus.PRESENT, AttendanceStatus.LATE, AttendanceStatus.HALF_DAY);

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final EmployeeRepository employeeRepository;
    private final SchoolClassRepository classRepository;
    private final FeePaymentRepository feePaymentRepository;
    private final FeeStructureRepository feeStructureRepository;
    private final StudentAttendanceRepository attendanceRepository;
    private final BookIssueRepository bookIssueRepository;
    private final StudentTransportRepository studentTransportRepository;
    private final AcademicYearService academicYearService;

    public DashboardService(StudentRepository studentRepository, TeacherRepository teacherRepository,
                            EmployeeRepository employeeRepository, SchoolClassRepository classRepository,
                            FeePaymentRepository feePaymentRepository, FeeStructureRepository feeStructureRepository,
                            StudentAttendanceRepository attendanceRepository, BookIssueRepository bookIssueRepository,
                            StudentTransportRepository studentTransportRepository,
                            AcademicYearService academicYearService) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.employeeRepository = employeeRepository;
        this.classRepository = classRepository;
        this.feePaymentRepository = feePaymentRepository;
        this.feeStructureRepository = feeStructureRepository;
        this.attendanceRepository = attendanceRepository;
        this.bookIssueRepository = bookIssueRepository;
        this.studentTransportRepository = studentTransportRepository;
        this.academicYearService = academicYearService;
    }

    @Transactional(readOnly = true)
    public DashboardStats stats() {
        DashboardStats s = new DashboardStats();
        LocalDate today = LocalDate.now();
        s.setTotalStudents(studentRepository.countByStatus(StudentStatus.ACTIVE));
        s.setTotalTeachers(teacherRepository.countActive());
        s.setTotalEmployees(employeeRepository.countByStatus(EmployeeStatus.ACTIVE));
        s.setTotalClasses(classRepository.count());

        AcademicYear year = academicYearService.findCurrent().orElse(null);
        if (year != null) {
            s.setFeesCollectedYear(feePaymentRepository.totalCollectedForYear(year.getId()));
            s.setFeesExpectedYear(feeStructureRepository.totalExpectedForYear(year.getId()));
        }
        YearMonth month = YearMonth.from(today);
        s.setFeesCollectedMonth(feePaymentRepository.totalCollectedBetween(month.atDay(1), month.atEndOfMonth()));

        long marked = attendanceRepository.countByAttendanceDate(today);
        s.setAttendanceMarkedToday(marked);
        if (marked > 0) {
            long present = attendanceRepository.countByAttendanceDateAndStatusIn(today, PRESENT);
            s.setAttendanceTodayPercent(Math.round(present * 1000.0 / marked) / 10.0);
        }
        s.setBooksIssued(bookIssueRepository.countByStatus(BookIssueStatus.ISSUED));
        s.setBooksOverdue(bookIssueRepository.countByStatusAndDueDateBefore(BookIssueStatus.ISSUED, today));
        s.setTransportStudents(studentTransportRepository.countByActiveTrue());

        fillFeeTrend(s, today);
        fillClassStrength(s);
        fillAttendanceTrend(s, today);
        fillGender(s);
        return s;
    }

    /** Fee collection for the last six months. */
    private void fillFeeTrend(DashboardStats s, LocalDate today) {
        YearMonth end = YearMonth.from(today);
        YearMonth start = end.minusMonths(5);
        Map<YearMonth, BigDecimal> totals = new LinkedHashMap<>();
        for (YearMonth m = start; !m.isAfter(end); m = m.plusMonths(1)) {
            totals.put(m, BigDecimal.ZERO);
        }
        for (Object[] row : feePaymentRepository.amountsBetween(start.atDay(1), end.atEndOfMonth())) {
            YearMonth m = YearMonth.from((LocalDate) row[0]);
            totals.merge(m, (BigDecimal) row[1], BigDecimal::add);
        }
        List<String> labels = new ArrayList<>();
        totals.keySet().forEach(m -> labels.add(m.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + m.getYear() % 100));
        s.setFeeMonths(labels);
        s.setFeeMonthTotals(totals.values().stream().map(v -> v.setScale(0, RoundingMode.HALF_UP)).toList());
    }

    private void fillClassStrength(DashboardStats s) {
        List<String> labels = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        for (Object[] row : studentRepository.countActiveByClass()) {
            labels.add((String) row[0]);
            counts.add((Long) row[1]);
        }
        s.setClassLabels(labels);
        s.setClassCounts(counts);
    }

    /** Attendance percentage for the last 14 days on which attendance was taken. */
    private void fillAttendanceTrend(DashboardStats s, LocalDate today) {
        List<String> days = new ArrayList<>();
        List<Double> percents = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH);
        for (Object[] row : attendanceRepository.dailySummary(today.minusDays(20), today)) {
            long total = ((Number) row[1]).longValue();
            long present = row[2] == null ? 0 : ((Number) row[2]).longValue();
            days.add(((LocalDate) row[0]).format(fmt));
            percents.add(total == 0 ? 0 : Math.round(present * 1000.0 / total) / 10.0);
        }
        int from = Math.max(0, days.size() - 14);
        s.setAttendanceDays(days.subList(from, days.size()));
        s.setAttendancePercents(percents.subList(from, percents.size()));
    }

    private void fillGender(DashboardStats s) {
        List<String> labels = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        for (Object[] row : studentRepository.countActiveByGender()) {
            String g = row[0].toString();
            labels.add(g.charAt(0) + g.substring(1).toLowerCase());
            counts.add((Long) row[1]);
        }
        s.setGenderLabels(labels);
        s.setGenderCounts(counts);
    }
}
