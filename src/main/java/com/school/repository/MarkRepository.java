package com.school.repository;

import com.school.entity.Mark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import org.springframework.data.jpa.repository.Modifying;

public interface MarkRepository extends JpaRepository<Mark, Long> {

    @Query("select m from Mark m where m.exam.id = :examId and m.subject.id = :subjectId")
    List<Mark> findByExamAndSubject(@Param("examId") Long examId, @Param("subjectId") Long subjectId);

    @Query("select m from Mark m join fetch m.subject sub where m.exam.id = :examId and m.student.id = :studentId order by sub.name")
    List<Mark> findByExamAndStudent(@Param("examId") Long examId, @Param("studentId") Long studentId);

    @Query("select m from Mark m join fetch m.student join fetch m.subject where m.exam.id = :examId")
    List<Mark> findByExam(@Param("examId") Long examId);

    @Query("select m.subject.id, count(m) from Mark m where m.exam.id = :examId group by m.subject.id")
    List<Object[]> countBySubject(@Param("examId") Long examId);

    @Modifying
    @Query("delete from Mark m where m.exam.id = :examId")
    int deleteByExamId(@Param("examId") Long examId);
}
