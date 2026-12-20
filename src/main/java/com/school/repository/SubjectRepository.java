package com.school.repository;

import com.school.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    @Query("select s from Subject s join fetch s.schoolClass c order by c.numericLevel, s.name")
    List<Subject> findAllWithClass();

    @Query("select s from Subject s join fetch s.schoolClass where s.schoolClass.id = :classId order by s.name")
    List<Subject> findByClassId(@Param("classId") Long classId);

    boolean existsBySchoolClassIdAndCodeIgnoreCase(Long classId, String code);

    boolean existsBySchoolClassIdAndCodeIgnoreCaseAndIdNot(Long classId, String code, Long id);
}
