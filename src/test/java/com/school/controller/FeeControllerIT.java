package com.school.controller;

import com.school.entity.FeeStructure;
import com.school.entity.Student;
import com.school.repository.FeePaymentRepository;
import com.school.repository.FeeReceiptRepository;
import com.school.repository.FeeStructureRepository;
import com.school.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FeeControllerIT {

    @Autowired MockMvc mvc;
    @Autowired StudentRepository studentRepository;
    @Autowired FeeStructureRepository structureRepository;
    @Autowired FeePaymentRepository paymentRepository;
    @Autowired FeeReceiptRepository receiptRepository;

    /** ADM202600005 (Class 8 A) has no demo payments: tuition 30000. */
    private Student student() {
        return studentRepository.findAll().stream().filter(s -> s.getAdmissionNo().equals("ADM202600005")).findFirst().orElseThrow();
    }

    private FeeStructure tuition(Student s) {
        Long classId = studentRepository.findWithDetailsById(s.getId()).orElseThrow().getSection().getSchoolClass().getId();
        return structureRepository.search(null, classId).stream()
                .filter(f -> f.getFeeType().name().equals("TUITION")).findFirst().orElseThrow();
    }

    @Test
    @WithMockUser(roles = "ACCOUNTANT")
    void collectFormHasIdempotencyKey() throws Exception {
        mvc.perform(get("/fees/collect/" + student().getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("fees/collect"))
                .andExpect(model().attribute("paymentForm", org.hamcrest.Matchers.hasProperty("paymentReference",
                        org.hamcrest.Matchers.notNullValue())));
    }

    @Test
    @WithMockUser(roles = "ACCOUNTANT")
    void doubleSubmitCreatesOnePaymentAndSameReceipt() throws Exception {
        Student s = student();
        FeeStructure fs = tuition(s);
        long before = paymentRepository.count();
        for (int i = 0; i < 2; i++) {
            mvc.perform(post("/fees/collect").with(csrf())
                            .param("studentId", s.getId().toString()).param("feeStructureId", fs.getId().toString())
                            .param("amount", "10000").param("paymentDate", LocalDate.now().toString())
                            .param("paymentMode", "CASH").param("paymentReference", "it-ref-123"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("/fees/receipts/*"));
        }
        assertThat(paymentRepository.count()).isEqualTo(before + 1);
        assertThat(paymentRepository.totalPaid(s.getId(), fs.getId())).isEqualByComparingTo(new BigDecimal("10000"));
        Long paymentId = paymentRepository.findByPaymentReference("it-ref-123").orElseThrow().getId();
        assertThat(receiptRepository.findByPaymentId(paymentId)).isPresent();
    }

    @Test
    @WithMockUser(roles = "ACCOUNTANT")
    void overpaymentIsRejectedWithFlashError() throws Exception {
        Student s = student();
        FeeStructure fs = tuition(s);
        mvc.perform(post("/fees/collect").with(csrf()).header("Referer", "http://localhost/fees/collect/" + s.getId())
                        .param("studentId", s.getId().toString()).param("feeStructureId", fs.getId().toString())
                        .param("amount", "999999").param("paymentDate", LocalDate.now().toString())
                        .param("paymentMode", "CASH").param("paymentReference", "it-ref-over"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("errorMessage", org.hamcrest.Matchers.containsString("exceeds")));
        assertThat(paymentRepository.findByPaymentReference("it-ref-over")).isEmpty();
    }

    @Test
    @WithMockUser(roles = "ACCOUNTANT")
    void nonCashRequiresTransactionReference() throws Exception {
        Student s = student();
        mvc.perform(post("/fees/collect").with(csrf())
                        .param("studentId", s.getId().toString()).param("feeStructureId", tuition(s).getId().toString())
                        .param("amount", "100").param("paymentDate", LocalDate.now().toString())
                        .param("paymentMode", "UPI").param("paymentReference", "it-ref-upi"))
                .andExpect(status().isOk())
                .andExpect(view().name("fees/collect"))
                .andExpect(model().attributeHasFieldErrors("paymentForm", "transactionRefValid"));
    }

    @Test
    @WithMockUser(roles = "PRINCIPAL")
    void principalCanViewButNotCollect() throws Exception {
        mvc.perform(get("/fees/pending")).andExpect(status().isOk()).andExpect(view().name("fees/pending"));
        mvc.perform(get("/fees/collect/" + student().getId())).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void teacherIsDenied() throws Exception {
        mvc.perform(get("/fees")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ACCOUNTANT")
    void receiptPdfIsGenerated() throws Exception {
        Long paymentId = paymentRepository.findByPaymentReference("demo-pay-0001").orElseThrow().getId();
        byte[] pdf = mvc.perform(get("/fees/payments/" + paymentId + "/receipt"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(new String(pdf, 0, 5)).isEqualTo("%PDF-");
    }

    @Test
    @WithMockUser(roles = "ACCOUNTANT")
    void duplicateFeeStructureRejected() throws Exception {
        Student s = student();
        FeeStructure fs = tuition(s);
        mvc.perform(post("/fees/structure").with(csrf()).header("Referer", "http://localhost/fees/structure/new")
                        .param("classId", fs.getSchoolClass().getId().toString())
                        .param("academicYearId", fs.getAcademicYear().getId().toString())
                        .param("feeType", "TUITION").param("amount", "100").param("dueDate", "2026-12-31"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("errorMessage", org.hamcrest.Matchers.containsString("already exists")));
    }
}
