package com.school.repository;

import com.school.entity.Teacher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    @Query(value = "select t from Teacher t join fetch t.employee e where (:q is null "
            + "or lower(e.firstName) like lower(concat('%', :q, '%')) or lower(e.lastName) like lower(concat('%', :q, '%')) "
            + "or lower(e.employeeCode) like lower(concat('%', :q, '%')) or lower(t.specialization) like lower(concat('%', :q, '%')))",
            countQuery = "select count(t) from Teacher t join t.employee e where (:q is null "
            + "or lower(e.firstName) like lower(concat('%', :q, '%')) or lower(e.lastName) like lower(concat('%', :q, '%')) "
            + "or lower(e.employeeCode) like lower(concat('%', :q, '%')) or lower(t.specialization) like lower(concat('%', :q, '%')))")
    Page<Teacher> search(@Param("q") String q, Pageable pageable);

    @Query("select t from Teacher t join fetch t.employee e where e.status = com.school.entity.enums.EmployeeStatus.ACTIVE "
            + "order by e.firstName, e.lastName")
    List<Teacher> findAllActive();

    @Query("select t from Teacher t join fetch t.employee e where t.id = :id")
    Optional<Teacher> findWithEmployeeById(@Param("id") Long id);

    @Query("select t from Teacher t join fetch t.employee e where e.id = :employeeId")
    Optional<Teacher> findByEmployeeId(@Param("employeeId") Long employeeId);

    @Query("select t from Teacher t join fetch t.employee e where e.user.id = :userId")
    Optional<Teacher> findByUserId(@Param("userId") Long userId);

    @Query("select count(t) from Teacher t where t.employee.status = com.school.entity.enums.EmployeeStatus.ACTIVE")
    long countActive();
}
