package com.school.controller;

import com.school.entity.FeePayment;
import com.school.entity.Student;
import com.school.repository.FeePaymentRepository;
import com.school.repository.ParentRepository;
import com.school.repository.StudentRepository;
import com.school.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Parents and students may only see their own records, whatever ids are placed in the URL. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PortalControllerIT {

    @Autowired MockMvc mvc;
    @Autowired UserRepository userRepository;
    @Autowired ParentRepository parentRepository;
    @Autowired StudentRepository studentRepository;
    @Autowired FeePaymentRepository paymentRepository;

    private List<Student> childrenOfDemoParent() {
        Long userId = userRepository.findByUsernameIgnoreCase("parent").orElseThrow().getId();
        Long parentId = parentRepository.findByUserId(userId).orElseThrow().getId();
        return studentRepository.findByParentId(parentId);
    }

    private Student someoneElsesChild() {
        Set<Long> mine = childrenOfDemoParent().stream().map(Student::getId).collect(Collectors.toSet());
        return studentRepository.findAll().stream().filter(s -> !mine.contains(s.getId())).findFirst().orElseThrow();
    }

    @Test
    @WithUserDetails("parent")
    void parentSeesOverviewOfOwnChildren() throws Exception {
        mvc.perform(get("/portal"))
                .andExpect(status().isOk())
                .andExpect(view().name("portal/index"))
                .andExpect(model().attribute("cards", org.hamcrest.Matchers.hasSize(childrenOfDemoParent().size())));
    }

    @Test
    @WithUserDetails("parent")
    void parentPagesRender() throws Exception {
        Long child = childrenOfDemoParent().get(0).getId();
        for (String page : List.of("attendance", "results", "fees", "timetable", "library")) {
            mvc.perform(get("/portal/" + page).param("studentId", child.toString()))
                    .andExpect(status().isOk()).andExpect(view().name("portal/" + page));
        }
    }

    @Test
    @WithUserDetails("parent")
    void parentCannotOpenAnotherFamilysRecords() throws Exception {
        String other = someoneElsesChild().getId().toString();
        mvc.perform(get("/portal/fees").param("studentId", other)).andExpect(status().isForbidden());
        mvc.perform(get("/portal/attendance").param("studentId", other)).andExpect(status().isForbidden());
        mvc.perform(get("/portal/results").param("studentId", other)).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("parent")
    void receiptsOnlyForOwnPayments() throws Exception {
        Set<Long> mine = childrenOfDemoParent().stream().map(Student::getId).collect(Collectors.toSet());
        List<FeePayment> all = paymentRepository.findAll();
        FeePayment foreign = all.stream().filter(p -> !mine.contains(p.getStudent().getId())).findFirst().orElseThrow();
        mvc.perform(get("/portal/fees/receipt/" + foreign.getId())).andExpect(status().isForbidden());

        all.stream().filter(p -> mine.contains(p.getStudent().getId())).findFirst().ifPresent(own -> {
            try {
                mvc.perform(get("/portal/fees/receipt/" + own.getId()))
                        .andExpect(status().isOk()).andExpect(content().contentType("application/pdf"));
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        });
    }

    @Test
    @WithUserDetails("student")
    void studentSeesOnlyThemself() throws Exception {
        mvc.perform(get("/portal")).andExpect(status().isOk())
                .andExpect(model().attribute("cards", org.hamcrest.Matchers.hasSize(1)));
        Long self = studentRepository.findByUserId(userRepository.findByUsernameIgnoreCase("student").orElseThrow().getId())
                .orElseThrow().getId();
        Student other = studentRepository.findAll().stream().filter(s -> !s.getId().equals(self)).findFirst().orElseThrow();
        mvc.perform(get("/portal/fees").param("studentId", other.getId().toString())).andExpect(status().isForbidden());
        assertThat(self).isNotNull();
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void staffCannotUsePortal() throws Exception {
        mvc.perform(get("/portal")).andExpect(status().isForbidden());
    }
}
