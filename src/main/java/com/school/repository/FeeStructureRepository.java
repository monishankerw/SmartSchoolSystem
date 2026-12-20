package com.school.repository;

import com.school.entity.FeeStructure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface FeeStructureRepository extends JpaRepository<FeeStructure, Long> {

    @Query("select f from FeeStructure f join fetch f.schoolClass c join fetch f.academicYear y "
            + "where (:yearId is null or y.id = :yearId) and (:classId is null or c.id = :classId) "
            + "order by c.numericLevel, f.feeType")
    List<FeeStructure> search(@Param("yearId") Long yearId, @Param("classId") Long classId);

    @Query("select f from FeeStructure f join fetch f.schoolClass join fetch f.academicYear where f.id = :id")
    Optional<FeeStructure> findWithDetailsById(@Param("id") Long id);

    @Query("select f from FeeStructure f join fetch f.schoolClass join fetch f.academicYear "
            + "where f.schoolClass.id = :classId and f.academicYear.id = :yearId order by f.dueDate")
    List<FeeStructure> findByClassAndYear(@Param("classId") Long classId, @Param("yearId") Long yearId);

    boolean existsBySchoolClassIdAndAcademicYearIdAndFeeType(Long classId, Long yearId, com.school.entity.enums.FeeType feeType);

    boolean existsBySchoolClassIdAndAcademicYearIdAndFeeTypeAndIdNot(Long classId, Long yearId,
                                                                     com.school.entity.enums.FeeType feeType, Long id);

    /** Total fee expected for the active students of a year: sum(structure amount x active students in the class). */
    @Query("select coalesce(sum(f.amount), 0) from FeeStructure f, Student s where f.academicYear.id = :yearId "
            + "and s.section.schoolClass.id = f.schoolClass.id and s.status = com.school.entity.enums.StudentStatus.ACTIVE")
    BigDecimal totalExpectedForYear(@Param("yearId") Long yearId);
}
