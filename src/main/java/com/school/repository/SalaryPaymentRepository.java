package com.school.repository;

import com.school.entity.SalaryPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface SalaryPaymentRepository extends JpaRepository<SalaryPayment, Long> {

    @Query("select p from SalaryPayment p join fetch p.employee e where (:month is null or p.salaryMonth = :month) "
            + "order by p.salaryMonth desc, e.firstName")
    List<SalaryPayment> search(@Param("month") String month);

    @Query("select p from SalaryPayment p join fetch p.employee e left join fetch p.paidBy where p.id = :id")
    Optional<SalaryPayment> findWithDetailsById(@Param("id") Long id);

    @Query("select p from SalaryPayment p where p.employee.id = :employeeId order by p.salaryMonth desc")
    List<SalaryPayment> findByEmployeeId(@Param("employeeId") Long employeeId);

    boolean existsByEmployeeIdAndSalaryMonth(Long employeeId, String salaryMonth);

    Optional<SalaryPayment> findByPaymentReference(String paymentReference);

    @Query("select coalesce(sum(p.netAmount), 0) from SalaryPayment p where p.salaryMonth = :month "
            + "and p.status = com.school.entity.enums.PaymentStatus.SUCCESS")
    BigDecimal totalPaidForMonth(@Param("month") String month);

    Optional<SalaryPayment> findByEmployeeIdAndSalaryMonth(Long employeeId, String salaryMonth);

    boolean existsByEmployeeId(Long employeeId);
}
