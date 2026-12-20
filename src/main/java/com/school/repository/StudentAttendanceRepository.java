package com.school.repository;

import com.school.entity.StudentAttendance;
import com.school.entity.enums.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface StudentAttendanceRepository extends JpaRepository<StudentAttendance, Long> {

    @Query("select a from StudentAttendance a where a.attendanceDate = :date and a.student.id in :studentIds")
    List<StudentAttendance> findByDateAndStudentIds(@Param("date") LocalDate date,
                                                    @Param("studentIds") Collection<Long> studentIds);

    @Query("select a from StudentAttendance a where a.student.id = :studentId and a.attendanceDate between :from and :to "
            + "order by a.attendanceDate")
    List<StudentAttendance> findByStudentAndRange(@Param("studentId") Long studentId,
                                                  @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("select a from StudentAttendance a join fetch a.student s where s.section.id = :sectionId "
            + "and a.attendanceDate between :from and :to order by a.attendanceDate, s.rollNumber")
    List<StudentAttendance> findBySectionAndRange(@Param("sectionId") Long sectionId,
                                                  @Param("from") LocalDate from, @Param("to") LocalDate to);

    long countByAttendanceDate(LocalDate date);

    long countByAttendanceDateAndStatusIn(LocalDate date, Collection<AttendanceStatus> statuses);

    @Query("select count(a) from StudentAttendance a where a.student.id = :studentId and a.status in :statuses "
            + "and a.attendanceDate between :from and :to")
    long countByStudentAndStatuses(@Param("studentId") Long studentId, @Param("statuses") Collection<AttendanceStatus> statuses,
                                   @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("select count(a) from StudentAttendance a where a.student.id = :studentId and a.attendanceDate between :from and :to")
    long countByStudentAndRange(@Param("studentId") Long studentId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("select a.attendanceDate, count(a), sum(case when a.status in (com.school.entity.enums.AttendanceStatus.PRESENT, "
            + "com.school.entity.enums.AttendanceStatus.LATE, com.school.entity.enums.AttendanceStatus.HALF_DAY) then 1 else 0 end) "
            + "from StudentAttendance a where a.attendanceDate between :from and :to group by a.attendanceDate order by a.attendanceDate")
    List<Object[]> dailySummary(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("select a.status, count(a) from StudentAttendance a where a.student.id = :studentId "
            + "and a.attendanceDate between :from and :to group by a.status")
    List<Object[]> countByStatusForStudent(@Param("studentId") Long studentId,
                                           @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("select a.student.id, a.status, count(a) from StudentAttendance a where a.student.section.id = :sectionId "
            + "and a.attendanceDate between :from and :to group by a.student.id, a.status")
    List<Object[]> countByStatusForSection(@Param("sectionId") Long sectionId,
                                           @Param("from") LocalDate from, @Param("to") LocalDate to);
}
