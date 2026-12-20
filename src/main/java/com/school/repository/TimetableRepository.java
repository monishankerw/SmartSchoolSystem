package com.school.repository;

import com.school.entity.Timetable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

public interface TimetableRepository extends JpaRepository<Timetable, Long> {

    @Query("select t from Timetable t join fetch t.subject left join fetch t.teacher te left join fetch te.employee "
            + "where t.section.id = :sectionId order by t.dayOfWeek, t.periodNumber")
    List<Timetable> findBySection(@Param("sectionId") Long sectionId);

    @Query("select t from Timetable t join fetch t.subject join fetch t.section s join fetch s.schoolClass "
            + "where t.teacher.id = :teacherId order by t.dayOfWeek, t.periodNumber")
    List<Timetable> findByTeacher(@Param("teacherId") Long teacherId);

    boolean existsBySectionIdAndDayOfWeekAndPeriodNumber(Long sectionId, DayOfWeek day, Integer period);

    boolean existsBySectionIdAndDayOfWeekAndPeriodNumberAndIdNot(Long sectionId, DayOfWeek day, Integer period, Long id);

    boolean existsByTeacherIdAndDayOfWeekAndPeriodNumber(Long teacherId, DayOfWeek day, Integer period);

    boolean existsByTeacherIdAndDayOfWeekAndPeriodNumberAndIdNot(Long teacherId, DayOfWeek day, Integer period, Long id);

    @Query("select t from Timetable t join fetch t.section s join fetch s.schoolClass join fetch t.subject "
            + "left join fetch t.teacher te left join fetch te.employee where t.id = :id")
    Optional<Timetable> findWithDetailsById(@Param("id") Long id);

    boolean existsByTeacherId(Long teacherId);
}
