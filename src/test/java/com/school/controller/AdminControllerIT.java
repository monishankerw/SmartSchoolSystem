package com.school.controller;

import com.school.repository.AcademicYearRepository;
import com.school.repository.SchoolClassRepository;
import com.school.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Academics (classes, subjects), users, settings, audit and dashboard. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminControllerIT {

    @Autowired MockMvc mvc;
    @Autowired SchoolClassRepository classRepository;
    @Autowired UserRepository userRepository;
    @Autowired AcademicYearRepository yearRepository;

    @Test
    @WithMockUser(roles = "PRINCIPAL")
    void dashboardShowsStats() throws Exception {
        mvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("stats", "feeChart", "classChart", "attendanceChart", "recentAdmissions"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createAndDuplicateClass() throws Exception {
        mvc.perform(post("/academics/classes").with(csrf()).param("name", "Pre-KG").param("numericLevel", "0"))
                .andExpect(status().is3xxRedirection());
        assertThat(classRepository.existsByNameIgnoreCase("Pre-KG")).isTrue();
        mvc.perform(post("/academics/classes").with(csrf()).header("Referer", "http://localhost/academics/classes")
                        .param("name", "pre-kg").param("numericLevel", "0"))
                .andExpect(flash().attribute("errorMessage", org.hamcrest.Matchers.containsString("already exists")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cannotDeleteClassWithSections() throws Exception {
        Long id = classRepository.findAll().stream().filter(c -> c.getName().equals("Class 8")).findFirst().orElseThrow().getId();
        mvc.perform(post("/academics/classes/" + id + "/delete").with(csrf()).header("Referer", "http://localhost/academics/classes"))
                .andExpect(flash().attribute("errorMessage", org.hamcrest.Matchers.containsString("sections")));
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void teacherReadsSubjectsButCannotWrite() throws Exception {
        mvc.perform(get("/academics/subjects")).andExpect(status().isOk());
        mvc.perform(post("/academics/subjects").with(csrf()).param("name", "Art")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCreatesUser() throws Exception {
        mvc.perform(post("/users").with(csrf()).param("username", "office1").param("fullName", "Office One")
                        .param("password", "Office1234").param("enabled", "true").param("roles", "ROLE_ACCOUNTANT"))
                .andExpect(status().is3xxRedirection());
        assertThat(userRepository.findByUsernameIgnoreCase("office1")).isPresent()
                .get().extracting(u -> u.getPassword().startsWith("$2")).isEqualTo(true);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void newUserNeedsPassword() throws Exception {
        mvc.perform(post("/users").with(csrf()).param("username", "office2").param("fullName", "Office Two")
                        .param("roles", "ROLE_TEACHER"))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("userForm", "password"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void academicYearSwitch() throws Exception {
        mvc.perform(post("/settings/years").with(csrf()).param("name", "2027-28").param("startDate", "2027-04-01")
                        .param("endDate", "2028-03-31").param("current", "true"))
                .andExpect(status().is3xxRedirection());
        assertThat(yearRepository.findFirstByCurrentTrue()).get().extracting("name").isEqualTo("2027-28");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void settingsAndAuditPagesRender() throws Exception {
        mvc.perform(get("/settings")).andExpect(status().isOk()).andExpect(view().name("settings/index"));
        mvc.perform(get("/audit")).andExpect(status().isOk()).andExpect(view().name("audit/list"));
    }
}
