package com.school.repository;

import com.school.entity.Admission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface AdmissionRepository extends JpaRepository<Admission, Long> {

    Optional<Admission> findByStudentId(Long studentId);

    long countByAdmissionDateBetween(LocalDate from, LocalDate to);

    @Query("select count(a) from Admission a where a.academicYear.id = :yearId")
    long countByAcademicYear(@Param("yearId") Long yearId);
}
