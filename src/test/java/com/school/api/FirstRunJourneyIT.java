package com.school.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.entity.Student;
import com.school.repository.AuditLogRepository;
import com.school.repository.SectionRepository;
import com.school.repository.StudentRepository;
import com.school.service.SetupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Reproduces a fresh installation without APP_ADMIN_PASSWORD (no user accounts at all) and walks the whole path:
 * first-run setup -> admin admits a student -> parent registers via the API -> parent logs in via the API.
 */
@SpringBootTest(properties = "app.registration.enabled=true")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FirstRunJourneyIT {

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired SetupService setupService;
    @Autowired StudentRepository studentRepository;
    @Autowired SectionRepository sectionRepository;
    @Autowired AuditLogRepository auditLogRepository;
    private final ObjectMapper json = new ObjectMapper();

    @BeforeEach
    void emptyUsersTable() {
        jdbc.update("delete from users");   // FKs cascade / set null, exactly like a fresh database
    }

    private ResultActions postJson(String url, Object body) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)));
    }

    private Map<String, Object> setupBody(String code) {
        Map<String, Object> b = new LinkedHashMap<>();
        b.put("setupCode", code);
        b.put("fullName", "School Admin");
        b.put("username", "principaladmin");
        b.put("password", "Admin2026x");
        b.put("confirmPassword", "Admin2026x");
        return b;
    }

    @Test
    void loginPageOffersSetupWhenNoUsersExist() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(model().attribute("setupRequired", true));
        mvc.perform(get("/setup")).andExpect(status().isOk()).andExpect(view().name("setup"));
    }

    @Test
    void wrongSetupCodeIsRefused() throws Exception {
        setupService.ensureSetupCode();
        postJson("/api/auth/setup", setupBody("AAAA-BBBB-CCCC"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("setup code")));
    }

    @Test
    void fullJourneyFromEmptyDatabaseToParentLogin() throws Exception {
        // 1. First administrator via setup code
        String code = setupService.ensureSetupCode();
        postJson("/api/auth/setup", setupBody(code.toLowerCase()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roles[0]").value("ROLE_ADMIN"));
        postJson("/api/auth/setup", setupBody(code)).andExpect(status().isBadRequest());   // setup is closed now
        mvc.perform(get("/setup")).andExpect(redirectedUrl("/login"));

        String adminToken = json.readTree(postJson("/api/auth/login",
                Map.of("username", "principaladmin", "password", "Admin2026x"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("accessToken").asText();
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + adminToken))
                .andExpect(jsonPath("$.username").value("principaladmin"));

        // 2. Admin admits a student (web form)
        Long section = sectionRepository.findAllWithDetails().get(0).getId();
        mvc.perform(post("/students").with(csrf()).with(user("principaladmin").roles("ADMIN"))
                        .param("firstName", "Diya").param("lastName", "Menon").param("dateOfBirth", "2015-03-08")
                        .param("gender", "FEMALE").param("admissionDate", "2026-06-01").param("sectionId", section.toString())
                        .param("status", "ACTIVE").param("motherName", "Lakshmi Menon").param("parentPhone", "9447001122"))
                .andExpect(status().is3xxRedirection());
        Student diya = studentRepository.search("Diya", null, null, null, PageRequest.of(0, 1)).getContent().get(0);

        // 3. Parent registers through the API with the admission number and the mobile given at admission
        Map<String, Object> reg = new LinkedHashMap<>();
        reg.put("accountType", "PARENT");
        reg.put("admissionNo", diya.getAdmissionNo());
        reg.put("parentPhone", "9447001122");
        reg.put("username", "lakshmi");
        reg.put("password", "Family2026");
        reg.put("confirmPassword", "Family2026");
        postJson("/api/auth/register", reg).andExpect(status().isCreated())
                .andExpect(jsonPath("$.roles[0]").value("ROLE_PARENT"));

        // 4. Parent logs in through the API and is recognised
        JsonNode tokens = json.readTree(postJson("/api/auth/login", Map.of("username", "lakshmi", "password", "Family2026"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + tokens.get("accessToken").asText()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Lakshmi Menon"));
    }

    @Test
    void rejectedRegistrationRecordsTheRealReasonForTheOffice() throws Exception {
        Map<String, Object> reg = new LinkedHashMap<>();
        reg.put("accountType", "PARENT");
        reg.put("admissionNo", "ADM-DOES-NOT-EXIST");
        reg.put("parentPhone", "9447001122");
        reg.put("username", "someone");
        reg.put("password", "Family2026");
        reg.put("confirmPassword", "Family2026");
        postJson("/api/auth/register", reg).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("do not match our records")));
        assertThat(auditLogRepository.search("REGISTER_REJECTED", PageRequest.of(0, 50)).getContent())
                .anyMatch(a -> a.getDetails().contains("ADM-DOES-NOT-EXIST") && a.getDetails().contains("admission number not found"));
    }
}
