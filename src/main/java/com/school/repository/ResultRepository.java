package com.school.repository;

import com.school.entity.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ResultRepository extends JpaRepository<Result, Long> {

    @Query("select r from Result r join fetch r.student s join fetch s.section where r.exam.id = :examId order by r.classRank, s.firstName")
    List<Result> findByExamOrdered(@Param("examId") Long examId);

    @Query("select r from Result r join fetch r.exam e join fetch e.schoolClass where r.student.id = :studentId "
            + "and e.published = true order by e.startDate desc")
    List<Result> findPublishedByStudent(@Param("studentId") Long studentId);

    Optional<Result> findByExamIdAndStudentId(Long examId, Long studentId);

    @Modifying
    @Query("delete from Result r where r.exam.id = :examId")
    int deleteByExamId(@Param("examId") Long examId);

    @Query("select r from Result r join fetch r.student s join fetch s.section sec join fetch sec.schoolClass "
            + "where r.exam.id = :examId order by r.classRank, s.firstName, s.lastName")
    List<Result> findByExamWithDetails(@Param("examId") Long examId);
}
