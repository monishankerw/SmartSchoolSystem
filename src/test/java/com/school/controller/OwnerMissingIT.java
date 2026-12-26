package com.school.controller;

import com.school.dto.auth.SetupForm;
import com.school.service.SetupService;
import com.school.tenancy.SchoolDirectory;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Without APP_OWNER_PASSWORD there is no owner account: it is created at /setup/owner with a one-time code. */
@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:no_owner;MODE=MySQL;DATABASE_TO_LOWER=TRUE;"
        + "CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1", "app.owner.password="})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OwnerMissingIT {

    @Autowired MockMvc mvc;
    @Autowired SetupService setup;
    @Autowired SchoolDirectory schools;
    @Autowired JdbcTemplate jdbc;

    @Test
    @Order(1)
    void signInPageExplainsTheMissingOwner() throws Exception {
        mvc.perform(get("/login").param("school", "OWNER")).andExpect(model().attribute("ownerMissing", true));
        mvc.perform(get("/login")).andExpect(model().attribute("ownerMissing", false));
    }

    private ResultActions create(String url, String code, String password, String again) throws Exception {
        return mvc.perform(post(url).with(csrf()).param("setupCode", code).param("fullName", "Platform Owner")
                .param("username", "owner").param("password", password).param("confirmPassword", again));
    }

    private MvcResult signIn(String school, String password) throws Exception {
        return mvc.perform(post("/login").with(csrf()).param("school", school).param("username", "owner")
                .param("password", password)).andReturn();
    }

    @Test
    @Order(2)
    void ownerIsCreatedOnThePageAndSavedInTheDatabase() throws Exception {
        mvc.perform(get("/setup/owner")).andExpect(status().isOk()).andExpect(view().name("setup"));
        String code = setup.ensureOwnerCode();

        create("/setup/owner", "AAAA-BBBB-CCCC", "Owner12345", "Owner12345").andExpect(model().attributeExists("setupError"));
        create("/setup/owner", code, "Owner12345", "Other12345").andExpect(model().hasErrors());
        create("/setup/owner", code, "short", "short").andExpect(model().hasErrors());
        mvc.perform(post("/api/auth/setup/owner").contentType("application/json").content("{\"setupCode\":\"AAAA-BBBB-CCCC\","
                + "\"fullName\":\"X\",\"username\":\"owner\",\"password\":\"Owner12345\",\"confirmPassword\":\"Owner12345\"}"))
                .andExpect(status().isBadRequest());
        assertThat(schools.ownerExists()).isFalse();

        // The browser may still remember a school: the owner must not end up in it.
        mvc.perform(post("/setup/owner").with(csrf()).cookie(new Cookie("SCHOOL", schools.firstSchool().orElseThrow().code()))
                        .param("setupCode", code.toLowerCase()).param("fullName", "Platform Owner").param("username", "owner")
                        .param("password", "Owner12345").param("confirmPassword", "Owner12345"))
                .andExpect(redirectedUrl("/login?school=OWNER&setup"));
        assertThat(jdbc.queryForObject("select count(*) from users u join schools s on s.id = u.school_id "
                + "where u.username = 'owner' and s.platform = true", Long.class)).isEqualTo(1);

        assertThat(signIn("OWNER", "Owner12345").getResponse().getRedirectedUrl()).isEqualTo("/owner/schools");
        assertThat(signIn(schools.firstSchool().orElseThrow().code(), "Owner12345").getResponse().getRedirectedUrl())
                .isEqualTo("/login?error");

        // Closed for good, even with the code that worked.
        mvc.perform(get("/setup/owner")).andExpect(redirectedUrl("/login?school=OWNER"));
        create("/setup/owner", code, "Owner12345", "Owner12345").andExpect(redirectedUrl("/login?school=OWNER"));
        assertThatThrownBy(() -> setup.createOwner(new SetupForm())).hasMessageContaining("already exists");
        mvc.perform(get("/login").param("school", "OWNER")).andExpect(model().attribute("ownerMissing", false));
    }
}
