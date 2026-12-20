package com.school.service;

import com.school.dto.FeePaymentForm;
import com.school.entity.FeeStructure;
import com.school.entity.Student;
import com.school.entity.enums.PaymentMode;
import com.school.repository.FeePaymentRepository;
import com.school.repository.FeeReceiptRepository;
import com.school.repository.FeeStructureRepository;
import com.school.repository.StudentRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Two cashiers try to collect the full outstanding tuition for the same student at the same moment with different
 * form references. The student-row lock must let exactly one payment through.
 */
@SpringBootTest
@ActiveProfiles("test")
class FeeConcurrencyIT {

    @Autowired FeeService feeService;
    @Autowired StudentRepository studentRepository;
    @Autowired FeeStructureRepository structureRepository;
    @Autowired FeePaymentRepository paymentRepository;
    @Autowired FeeReceiptRepository receiptRepository;

    @AfterEach
    void cleanUp() {
        paymentRepository.findAll().stream().filter(p -> p.getPaymentReference().startsWith("race-")).forEach(p -> {
            receiptRepository.findByPaymentId(p.getId()).ifPresent(receiptRepository::delete);
            paymentRepository.delete(p);
        });
    }

    @Test
    void concurrentCollectionsCannotOverpay() throws Exception {
        Student student = studentRepository.findAll().stream()
                .filter(s -> s.getAdmissionNo().equals("ADM202600011")).findFirst().orElseThrow();
        Long classId = studentRepository.findWithDetailsById(student.getId()).orElseThrow().getSection().getSchoolClass().getId();
        FeeStructure tuition = structureRepository.search(null, classId).stream()
                .filter(f -> f.getFeeType().name().equals("TUITION")).findFirst().orElseThrow();

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            String ref = "race-" + i;
            Callable<Boolean> task = () -> {
                FeePaymentForm f = new FeePaymentForm();
                f.setStudentId(student.getId());
                f.setFeeStructureId(tuition.getId());
                f.setAmount(tuition.getAmount());
                f.setPaymentDate(LocalDate.now());
                f.setPaymentMode(PaymentMode.CASH);
                f.setPaymentReference(ref);
                start.await();
                try {
                    feeService.collect(f);
                    return true;
                } catch (RuntimeException e) {
                    return false;
                }
            };
            results.add(pool.submit(task));
        }
        start.countDown();
        int successes = 0;
        for (Future<Boolean> r : results) {
            if (r.get()) {
                successes++;
            }
        }
        pool.shutdown();

        assertThat(successes).isEqualTo(1);
        assertThat(paymentRepository.totalPaid(student.getId(), tuition.getId()))
                .isEqualByComparingTo(tuition.getAmount());
        assertThat(paymentRepository.totalPaid(student.getId(), tuition.getId())).isLessThanOrEqualTo(tuition.getAmount().add(BigDecimal.ZERO));
    }
}
