package com.school.repository;

import com.school.entity.FeeReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FeeReceiptRepository extends JpaRepository<FeeReceipt, Long> {

    Optional<FeeReceipt> findByPaymentId(Long paymentId);

    @Query("select r from FeeReceipt r join fetch r.payment p join fetch p.student s join fetch s.section sec "
            + "join fetch sec.schoolClass join fetch p.feeStructure f join fetch f.academicYear left join fetch s.parent "
            + "left join fetch r.issuedBy where r.id = :id")
    Optional<FeeReceipt> findWithDetailsById(@Param("id") Long id);

    boolean existsByReceiptNo(String receiptNo);
}
