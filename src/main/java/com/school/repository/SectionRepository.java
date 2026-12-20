package com.school.repository;

import com.school.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SectionRepository extends JpaRepository<Section, Long> {

    @Query("select s from Section s join fetch s.schoolClass c left join fetch s.classTeacher t left join fetch t.employee "
            + "order by c.numericLevel, s.name")
    List<Section> findAllWithDetails();

    @Query("select s from Section s join fetch s.schoolClass where s.schoolClass.id = :classId order by s.name")
    List<Section> findByClassId(@Param("classId") Long classId);

    @Query("select s from Section s join fetch s.schoolClass left join fetch s.classTeacher t left join fetch t.employee "
            + "where s.id = :id")
    Optional<Section> findWithDetailsById(@Param("id") Long id);

    @Query("select s from Section s join fetch s.schoolClass where s.classTeacher.id = :teacherId")
    List<Section> findByClassTeacherId(@Param("teacherId") Long teacherId);

    boolean existsBySchoolClassIdAndNameIgnoreCase(Long classId, String name);

    boolean existsBySchoolClassIdAndNameIgnoreCaseAndIdNot(Long classId, String name, Long id);

    long countBySchoolClassId(Long classId);

    boolean existsByClassTeacherId(Long teacherId);
}
