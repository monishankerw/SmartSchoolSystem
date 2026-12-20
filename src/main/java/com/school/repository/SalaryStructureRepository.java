package com.school.repository;

import com.school.entity.SalaryStructure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SalaryStructureRepository extends JpaRepository<SalaryStructure, Long> {

    @Query("select s from SalaryStructure s join fetch s.employee e order by e.firstName, e.lastName")
    List<SalaryStructure> findAllWithEmployee();

    @Query("select s from SalaryStructure s join fetch s.employee e where e.id = :employeeId")
    Optional<SalaryStructure> findByEmployeeId(@Param("employeeId") Long employeeId);

    boolean existsByEmployeeId(Long employeeId);
}
