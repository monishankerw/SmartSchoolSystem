package com.school.repository;

import com.school.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    @Query("select e from Exam e join fetch e.schoolClass c join fetch e.academicYear y "
            + "where (:yearId is null or y.id = :yearId) and (:classId is null or c.id = :classId) "
            + "order by e.startDate desc, c.numericLevel")
    List<Exam> search(@Param("yearId") Long yearId, @Param("classId") Long classId);

    @Query("select e from Exam e join fetch e.schoolClass join fetch e.academicYear where e.id = :id")
    Optional<Exam> findWithDetailsById(@Param("id") Long id);

    @Query("select e from Exam e join fetch e.schoolClass join fetch e.academicYear "
            + "where e.schoolClass.id = :classId and e.published = true order by e.startDate desc")
    List<Exam> findPublishedByClass(@Param("classId") Long classId);

    boolean existsByNameIgnoreCaseAndAcademicYearIdAndSchoolClassId(String name, Long yearId, Long classId);

    boolean existsByNameIgnoreCaseAndAcademicYearIdAndSchoolClassIdAndIdNot(String name, Long yearId, Long classId, Long id);
}
