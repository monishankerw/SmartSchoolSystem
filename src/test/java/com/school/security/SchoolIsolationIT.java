package com.school.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.entity.AcademicYear;
import com.school.entity.SchoolEntity;
import com.school.entity.Student;
import com.school.entity.StudentAttendance;
import com.school.entity.enums.AttendanceStatus;
import com.school.repository.AcademicYearRepository;
import com.school.repository.BulkSaveRepository;
import com.school.repository.StudentRepository;
import com.school.repository.UserRepository;
import com.school.service.DashboardService;
import com.school.tenancy.SchoolDirectory;
import com.school.tenancy.SchoolScope;
import jakarta.persistence.EntityManager;
import jakarta.persistence.metamodel.EntityType;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Two schools in one database must never see or change each other's data. Own database, no fallback school and no
 * surrounding transactions: exactly how a server runs.
 */
@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:many_schools;MODE=MySQL;DATABASE_TO_LOWER=TRUE;"
        + "CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1", "app.schools.fallback-id=0"})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SchoolIsolationIT {

    private static final String A = "SSPS";      // first school, with demo data
    private static final String B = "PUNE-1";    // added by the owner
    private static final String B_PASSWORD = "Pune12345";

    /** Not filtered by Hibernate, each for a reason: change this list only after checking every query on them. */
    private static final Set<String> NOT_FILTERED = Set.of("School", "Role", "MediaContent",   // lists / read via MediaFile
            "EmailSettings", "EmailTemplate", "EmailNotification", "Subscription", "SubscriptionLicense");  // filter by schoolId

    @Autowired MockMvc mvc;
    @Autowired EntityManager em;
    @Autowired TransactionTemplate tx;
    @Autowired JdbcTemplate jdbc;
    @Autowired SchoolDirectory schools;
    @Autowired StudentRepository students;
    @Autowired UserRepository users;
    @Autowired AcademicYearRepository years;
    @Autowired BulkSaveRepository bulk;
    @Autowired DashboardService dashboard;
    @Autowired @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping mappings;

    private Long a;
    private Long b;

    @BeforeEach
    void twoSchools() throws Exception {
        if (schools.byCode(B).isEmpty()) {
            mvc.perform(addSchool(B, "Pune Public School", B_PASSWORD).session(login("OWNER", "owner", "Owner@12345")))
                    .andExpect(redirectedUrl("/owner/schools"));
        }
        a = schools.byCode(A).orElseThrow().id();
        b = schools.byCode(B).orElseThrow().id();
    }

    private static org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder addSchool(String code, String name, String password) {
        return post("/owner/schools").with(csrf()).param("name", name).param("code", code).param("state", "Maharashtra")
                .param("city", "Pune").param("adminName", "Pune Admin").param("adminUsername", "admin").param("adminPassword", password);
    }

    private MvcResult tryLogin(String code, String username, String password) throws Exception {
        var request = post("/login").with(csrf()).param("username", username).param("password", password);
        if (code != null) {
            request.param("school", code);
        }
        return mvc.perform(request).andReturn();
    }

    private MockHttpSession login(String code, String username, String password) throws Exception {
        MvcResult r = tryLogin(code, username, password);
        assertThat(r.getResponse().getRedirectedUrl()).doesNotContain("/login");
        return (MockHttpSession) r.getRequest().getSession();
    }

    private MockHttpSession adminB() throws Exception {
        return login(B, "admin", B_PASSWORD);
    }

    private <T> T in(Long school, Supplier<T> action) {
        return SchoolScope.call(school, () -> tx.execute(s -> action.get()));
    }

    // ---------- every table, every entity ----------

    @Test
    void everyTableKnowsItsSchool() {
        List<String> tables = jdbc.queryForList("select lower(table_name) from information_schema.tables where table_schema = 'public' "
                + "and lower(table_name) not in (select lower(table_name) from information_schema.columns where lower(column_name) = 'school_id')",
                String.class);
        assertThat(tables).containsExactlyInAnyOrder("schools", "roles", "user_roles", "media_contents", "flyway_schema_history");
    }

    @Test
    void noEntityLeaksToAnotherSchoolOrToNobody() {
        int withRows = 0;
        for (EntityType<?> type : em.getMetamodel().getEntities()) {
            if (NOT_FILTERED.contains(type.getName())) {
                continue;
            }
            assertThat(SchoolEntity.class).as(type.getName()).isAssignableFrom(type.getJavaType());
            List<Long> idsOfA = in(a, () -> em.createQuery("select e.id from " + type.getName() + " e", Long.class).getResultList());
            List<Long> idsOfB = in(b, () -> em.createQuery("select e.id from " + type.getName() + " e", Long.class).getResultList());
            assertThat(idsOfB).as(type.getName()).noneMatch(idsOfA::contains);
            Long withoutSchool = tx.execute(s -> em.createQuery("select count(e) from " + type.getName() + " e", Long.class).getSingleResult());
            assertThat(withoutSchool).as("without a school: " + type.getName()).isZero();
            if (!idsOfA.isEmpty()) {
                withRows++;
                Long id = idsOfA.get(0);
                boolean visible = in(b, () -> em.find(type.getJavaType(), id) != null);
                assertThat(visible).as("find " + type.getName()).isFalse();
                boolean own = in(a, () -> em.find(type.getJavaType(), id) != null);
                assertThat(own).as("own " + type.getName()).isTrue();
            }
        }
        assertThat(withRows).isGreaterThan(20);   // the demo data really exercises this
    }

    @Test
    void bulkUpdatesAndDeletesStayInTheirSchool() {
        tx.executeWithoutResult(t -> jdbc.update("insert into marks (school_id, exam_id, student_id, subject_id, marks_obtained, max_marks, "
                + "absent, created_at, version) select ?, (select min(id) from exams), (select min(id) from students), "
                + "(select min(id) from subjects), 50, 100, false, current_timestamp, 0 "
                + "where not exists (select 1 from marks)", a));
        long marks = in(a, () -> em.createQuery("select count(m) from Mark m", Long.class).getSingleResult());
        assertThat(marks).isPositive();
        in(b, () -> years.clearCurrent());
        assertThat(in(b, () -> em.createQuery("delete from Mark m").executeUpdate())).isZero();
        assertThat(in(b, () -> em.createQuery("update User u set u.enabled = false where u.id in "
                + "(select x.id from User x) and u.username = 'principal'").executeUpdate())).isZero();
        assertThat(in(a, () -> em.createQuery("select count(m) from Mark m", Long.class).getSingleResult())).isEqualTo(marks);
        assertThat(in(a, () -> years.findFirstByCurrentTrue())).isPresent();
        in(b, () -> {
            AcademicYear y = years.findAll().get(0);
            y.setCurrent(true);
            return y;
        });
    }

    @Test
    void directSqlIsPerSchoolToo() {
        var statsA = SchoolScope.call(a, () -> dashboard.stats());
        var statsB = SchoolScope.call(b, () -> dashboard.stats());
        assertThat(statsA.getTotalTeachers()).isPositive();
        assertThat(statsA.getTotalClasses()).isEqualTo(13);
        assertThat(statsB.getTotalClasses()).isEqualTo(13);
        assertThat(statsB.getTotalStudents() + statsB.getTotalTeachers()
                + statsB.getBooksIssued() + statsB.getTransportStudents()).isZero();
        assertThat(statsB.getTotalEmployees()).isLessThanOrEqualTo(1).isLessThan(statsA.getTotalEmployees());   // at most the one added below
        assertThat(statsB.getFeesCollectedYear()).isZero();
        assertThat(statsB.getFeesExpectedYear()).isZero();

        LocalDate day = LocalDate.of(2020, 1, 1);
        in(a, () -> {
            StudentAttendance row = new StudentAttendance();
            row.setStudent(students.findAll().get(0));
            row.setAttendanceDate(day);
            row.setStatus(AttendanceStatus.PRESENT);
            bulk.saveStudentAttendance(List.of(row));
            return null;
        });
        assertThat(jdbc.queryForList("select school_id from student_attendance where attendance_date = ?", Long.class, day)).containsExactly(a);
    }

    // ---------- over HTTP ----------

    @Test
    void noPageOpensAnotherSchoolsRecordById() throws Exception {
        MockHttpSession admin = adminB();
        List<String> opened = new ArrayList<>();
        int tried = 0;
        for (var mapping : mappings.getHandlerMethods().keySet()) {
            if (!mapping.getMethodsCondition().getMethods().contains(RequestMethod.GET)) {
                continue;
            }
            for (String pattern : mapping.getPatternValues()) {
                if (!pattern.contains("{") || pattern.startsWith("/owner") || pattern.startsWith("/media") || pattern.contains("{key}")
                        || pattern.contains("{type}") || pattern.contains("{slot}")) {
                    continue;
                }
                String url = pattern.replaceAll("\\{[^}]+}", "1");   // id 1 always belongs to the first school
                tried++;
                if (mvc.perform(get(url).session(admin)).andReturn().getResponse().getStatus() == 200) {
                    opened.add(pattern);
                }
            }
        }
        assertThat(tried).isGreaterThan(15);
        assertThat(opened).isEmpty();
    }

    @Test
    void anotherSchoolsRecordsCannotBeChangedOrReferenced() throws Exception {
        MockHttpSession admin = adminB();
        Long userA = in(a, () -> users.findByUsernameIgnoreCase("principal").orElseThrow().getId());
        mvc.perform(post("/users/" + userA + "/toggle").session(admin).with(csrf()));
        assertThat(in(a, () -> users.findById(userA).orElseThrow().isEnabled())).isTrue();

        Long sectionA = in(a, () -> em.createQuery("select s.id from Section s", Long.class).setMaxResults(1).getSingleResult());
        mvc.perform(post("/users/register/student").session(admin).with(csrf()).param("firstName", "Cross").param("gender", "MALE")
                .param("dateOfBirth", "2015-05-05").param("sectionId", sectionA.toString()).param("admissionDate", LocalDate.now().toString())
                .param("fatherName", "F").param("parentPhone", "9123400011"));
        assertThat(jdbc.queryForObject("select count(*) from students where first_name = 'Cross'", Long.class)).isZero();
    }

    @Test
    void sameUsernameInBothSchoolsAndTheCodeDecides() throws Exception {
        assertThat(tryLogin(A, "admin", B_PASSWORD).getResponse().getRedirectedUrl()).isEqualTo("/login?error");
        assertThat(tryLogin(B, "admin", "Admin@12345").getResponse().getRedirectedUrl()).isEqualTo("/login?error");
        assertThat(tryLogin("NOPE", "admin", B_PASSWORD).getResponse().getRedirectedUrl()).isEqualTo("/login?error");
        assertThat(tryLogin(null, "admin", B_PASSWORD).getResponse().getRedirectedUrl()).isEqualTo("/login?error");
        MockHttpSession inA = login(A, "admin", "Admin@12345");
        MockHttpSession inB = adminB();
        // Every page shows the own school, also from the cache, and the request cannot switch it.
        for (int i = 0; i < 2; i++) {
            assertThat(schoolOnPage(inA, "?school=" + B, A)).isEqualTo(A);
            assertThat(schoolOnPage(inB, "?school=" + A, A)).isEqualTo(B);
        }
    }

    private String schoolOnPage(MockHttpSession session, String query, String cookie) throws Exception {
        var model = mvc.perform(get("/users" + query).session(session).cookie(new Cookie("SCHOOL", cookie)).header("X-School-Code", cookie))
                .andExpect(status().isOk()).andReturn().getModelAndView().getModel();
        return ((com.school.entity.School) model.get("school")).getCode();
    }

    @Test
    void signInPageAsksForTheCode() throws Exception {
        mvc.perform(get("/login")).andExpect(model().attribute("askSchool", true)).andExpect(model().attribute("schoolCode", ""));
        mvc.perform(get("/login").cookie(new Cookie("SCHOOL", B))).andExpect(model().attribute("schoolName", "Pune Public School"));
        mvc.perform(get("/register/request")).andExpect(redirectedUrl("/login?chooseSchool"));
        mvc.perform(get("/register/request").param("school", "OWNER")).andExpect(redirectedUrl("/login?chooseSchool"));
        mvc.perform(get("/register/request").param("school", B)).andExpect(status().isOk());
        mvc.perform(get("/forgot-password")).andExpect(redirectedUrl("/login?chooseSchool"));
    }

    @Test
    void apiTokensAreBoundToTheirSchool() throws Exception {
        ObjectMapper json = new ObjectMapper();
        String body = json.writeValueAsString(Map.of("username", "admin", "password", B_PASSWORD));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").header("X-School-Code", A).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
        String answer = mvc.perform(post("/api/auth/login").header("X-School-Code", B).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String access = json.readTree(answer).get("accessToken").asText();
        String refresh = json.readTree(answer).get("refreshToken").asText();
        String me = mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + access).header("X-School-Code", A))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(json.readTree(me).get("fullName").asText()).isEqualTo("Pune Admin");
        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("refreshToken", refresh)))).andExpect(status().isOk());
    }

    @Test
    void newSchoolIsReadyAndSchoolsMayUseTheSameNumbers() throws Exception {
        MockHttpSession admin = adminB();
        for (String page : List.of("/dashboard", "/students", "/employees", "/academics/classes", "/fees", "/exams", "/users", "/settings",
                "/users/requests", "/audit", "/email", "/library/books", "/subscription")) {
            int code = mvc.perform(get(page).session(admin)).andReturn().getResponse().getStatus();
            assertThat(code).as(page).isIn(200, 302, 404);
            assertThat(code).as(page).isNotEqualTo(500);
        }
        String codeOfA = in(a, () -> em.createQuery("select e.employeeCode from Employee e", String.class).setMaxResults(1).getSingleResult());
        mvc.perform(post("/users/register/employee").session(admin).with(csrf()).param("firstName", "Same").param("gender", "MALE")
                        .param("phone", "9123400012").param("designation", "Clerk").param("joiningDate", LocalDate.now().toString())
                        .param("employeeType", "NON_TEACHING").param("loginRole", "ACCOUNTANT").param("employeeCode", codeOfA)
                        .param("username", "accountant").param("password", "Same12345"))
                .andExpect(status().is3xxRedirection());
        login(B, "accountant", "Same12345");
        login(A, "accountant", "Demo@12345");
    }

    /** A new school's administrator can create a working login for every role at once, without any other setup. */
    @Test
    void everyRoleOfANewSchoolGetsAWorkingLogin() throws Exception {
        String code = "ROLES-1";
        mvc.perform(addSchool(code, "Roles School", "Roles12345").session(login("OWNER", "owner", "Owner@12345")))
                .andExpect(redirectedUrl("/owner/schools"));
        Long id = schools.byCode(code).orElseThrow().id();
        MockHttpSession admin = login(code, "admin", "Roles12345");
        String section = in(id, () -> em.createQuery("select s.id from Section s", Long.class).setMaxResults(1).getSingleResult()).toString();
        String today = LocalDate.now().toString();
        register(admin, "student", "firstName", "New", "gender", "MALE", "dateOfBirth", "2015-05-05", "sectionId", section,
                "admissionDate", today, "admissionNo", "N-1", "fatherName", "F", "parentPhone", "9123400021", "parentLogin", "false",
                "username", "r.student", "password", "Roles12345");
        register(admin, "parent", "childAdmissionNo", "N-1", "parentPhone", "9123400021", "fatherName", "F",
                "username", "r.parent", "password", "Roles12345");
        register(admin, "employee", "firstName", "T", "gender", "FEMALE", "phone", "9123400022", "designation", "Teacher",
                "joiningDate", today, "employeeType", "TEACHING", "username", "r.teacher", "password", "Roles12345");
        for (String role : List.of("ACCOUNTANT", "LIBRARIAN")) {
            register(admin, "employee", "firstName", "O", "gender", "FEMALE", "phone", "9123400023", "designation", "Office",
                    "joiningDate", today, "employeeType", "NON_TEACHING", "loginRole", role,
                    "username", "r." + role.toLowerCase(), "password", "Roles12345");
        }
        for (String role : List.of("principal", "admin")) {
            register(admin, role, "fullName", "Office", "username", "r." + role, "password", "Roles12345");
        }
        for (String role : List.of("student", "parent", "teacher", "accountant", "librarian", "principal", "admin")) {
            MockHttpSession session = login(code, "r." + role, "Roles12345");
            String home = role.equals("student") || role.equals("parent") ? "/portal" : "/dashboard";
            mvc.perform(get(home).session(session)).andExpect(status().isOk());
            assertThat(jdbc.queryForObject("select r.name from users u join user_roles x on x.user_id = u.id join roles r "
                    + "on r.id = x.role_id where u.school_id = ? and u.username = ?", String.class, id, "r." + role))
                    .isEqualTo("ROLE_" + role.toUpperCase());
            assertThat(tryLogin(A, "r." + role, "Roles12345").getResponse().getRedirectedUrl()).isEqualTo("/login?error");
        }
    }

    private void register(MockHttpSession admin, String type, String... fields) throws Exception {
        var request = post("/users/register/" + type).session(admin).with(csrf());
        for (int i = 0; i < fields.length; i += 2) {
            request.param(fields[i], fields[i + 1]);
        }
        mvc.perform(request).andExpect(status().is3xxRedirection());
    }

    // ---------- owner ----------

    @Test
    void ownerSeesNoSchoolDataBeforeOpeningASchool() throws Exception {
        MockHttpSession owner = login("OWNER", "owner", "Owner@12345");
        mvc.perform(get("/owner/schools").session(owner)).andExpect(status().isOk());
        mvc.perform(get("/owner/schools/new").session(owner)).andExpect(status().isOk());
        mvc.perform(get("/").session(owner)).andExpect(redirectedUrl("/owner/schools"));
        for (String page : List.of("/students", "/users", "/dashboard", "/fees", "/settings", "/portal")) {
            mvc.perform(get(page).session(owner)).andExpect(status().isForbidden());
        }
        mvc.perform(addSchool(B, "Again", "Again12345").session(owner)).andExpect(status().isOk()).andExpect(model().hasErrors());
    }

    private MockHttpSession ownerIn(Long school) throws Exception {
        MockHttpSession owner = login("OWNER", "owner", "Owner@12345");
        mvc.perform(post("/owner/schools/" + school + "/open").session(owner).with(csrf())).andExpect(redirectedUrl("/dashboard"));
        return owner;
    }

    @Test
    void ownerWorksInAnOpenedSchoolLikeItsAdministrator() throws Exception {
        MockHttpSession owner = ownerIn(a);
        mvc.perform(get("/dashboard").session(owner)).andExpect(status().isOk()).andExpect(model().attribute("currentUser",
                org.hamcrest.Matchers.hasProperty("visiting", org.hamcrest.Matchers.is(true))));
        List<String> broken = new ArrayList<>();
        int tried = 0;
        for (var mapping : mappings.getHandlerMethods().keySet()) {
            if (mapping.getMethodsCondition().getMethods().contains(RequestMethod.GET)) {
                for (String page : mapping.getPatternValues()) {
                    if (!page.contains("{") && !page.startsWith("/logout")) {
                        tried++;
                        if (mvc.perform(get(page).session(owner)).andReturn().getResponse().getStatus() >= 500) {
                            broken.add(page);
                        }
                    }
                }
            }
        }
        assertThat(tried).isGreaterThan(50);
        assertThat(broken).isEmpty();

        mvc.perform(post("/notices").session(owner).with(csrf()).param("title", "From the owner").param("content", "Hello")
                .param("audience", "ALL").param("publishDate", LocalDate.now().toString()).param("active", "true"))
                .andExpect(status().is3xxRedirection());
        var fee = jdbc.queryForMap("select s.id student, f.id fee from students s join sections c on c.id = s.section_id "
                + "join fee_structure f on f.class_id = c.class_id and f.school_id = s.school_id where s.school_id = ? "
                + "and s.status = 'ACTIVE' and not exists (select 1 from fee_payments p where p.student_id = s.id "
                + "and p.fee_structure_id = f.id) order by f.id desc limit 1", a);   // a fee nobody has paid yet
        mvc.perform(post("/fees/collect").session(owner).with(csrf()).param("studentId", fee.get("student").toString())
                .param("feeStructureId", fee.get("fee").toString()).param("amount", "10").param("discount", "0").param("fine", "0")
                .param("paymentDate", LocalDate.now().toString()).param("paymentMode", "CASH").param("paymentReference", "ownervisit-1"))
                .andExpect(r -> assertThat(r.getResolvedException()).isNull()).andExpect(status().is3xxRedirection());

        // Saved in this school, without a link to an account the school cannot see.
        assertThat(jdbc.queryForObject("select count(*) from notices where title = 'From the owner' and school_id = ? "
                + "and posted_by is null", Long.class, a)).isEqualTo(1);
        var payment = jdbc.queryForMap("select id, school_id, collected_by from fee_payments where payment_reference = 'ownervisit-1'");
        assertThat(payment.get("school_id")).isEqualTo(a);
        assertThat(payment.get("collected_by")).isNull();
        assertThat(jdbc.queryForObject("select count(*) from audit_logs where school_id = ? and username = 'owner (platform owner)'",
                Long.class, a)).isGreaterThanOrEqualTo(3);
        MockHttpSession admin = login(A, "admin", "Admin@12345");
        for (String page : List.of("/notices", "/fees", "/audit", "/fees/payments/" + payment.get("id") + "/receipt")) {
            mvc.perform(get(page).session(admin)).andExpect(status().isOk());
        }
    }

    @Test
    void openedSchoolIsTheOnlyOneInReachUntilTheOwnerLeaves() throws Exception {
        MockHttpSession owner = ownerIn(b);
        Long studentOfA = jdbc.queryForObject("select min(id) from students where school_id = ?", Long.class, a);
        assertThat(mvc.perform(get("/students/" + studentOfA).session(owner)).andReturn().getResponse().getStatus()).isNotEqualTo(200);
        mvc.perform(get("/owner/schools").session(owner)).andExpect(status().isForbidden());
        mvc.perform(post("/owner/schools/" + a + "/open").session(owner).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(get("/students").param("school", A).header("X-School-Code", A).session(owner)).andExpect(status().isOk())
                .andExpect(model().attribute("school", org.hamcrest.Matchers.hasProperty("code", org.hamcrest.Matchers.is(B))));
        assertThat(mvc.perform(get("/profile/password").session(owner)).andReturn().getResponse().getStatus()).isLessThan(500);

        mvc.perform(post("/owner-visit/leave").session(owner).with(csrf())).andExpect(redirectedUrl("/owner/schools"));
        mvc.perform(get("/owner/schools").session(owner)).andExpect(status().isOk());
        mvc.perform(get("/students").session(owner)).andExpect(status().isForbidden());
        mvc.perform(get("/profile").session(owner)).andExpect(status().isOk());
    }

    @Test
    void ownerMayOpenAPausedSchool() throws Exception {
        MockHttpSession owner = login("OWNER", "owner", "Owner@12345");
        try {
            mvc.perform(post("/owner/schools/" + b + "/active").param("active", "false").session(owner).with(csrf()));
            mvc.perform(get("/students").session(ownerIn(b))).andExpect(status().isOk());
        } finally {
            mvc.perform(post("/owner/schools/" + b + "/active").param("active", "true").session(owner).with(csrf()));
        }
    }

    @Test
    void nobodyElseCanOpenASchool() throws Exception {
        MockHttpSession admin = adminB();
        mvc.perform(post("/owner/schools/" + a + "/open").session(admin).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/owner-visit/leave").session(admin).with(csrf())).andExpect(redirectedUrl("/"));
        mvc.perform(get("/owner/schools").session(admin)).andExpect(status().isForbidden());
        MockHttpSession owner = login("OWNER", "owner", "Owner@12345");
        mvc.perform(post("/owner/schools/" + a + "/open").session(owner)).andExpect(status().isForbidden());   // no CSRF token
        mvc.perform(post("/owner/schools/" + schools.platform().id() + "/open").session(owner).with(csrf()));
        mvc.perform(get("/students").session(owner)).andExpect(status().isForbidden());
    }

    @Test
    void schoolsCannotActAsOwner() throws Exception {
        MockHttpSession admin = adminB();
        mvc.perform(get("/owner/schools").session(admin)).andExpect(status().isForbidden());
        mvc.perform(addSchool("SNEAKY", "Sneaky", "Sneaky12345").session(admin)).andExpect(status().isForbidden());
        mvc.perform(post("/owner/schools/" + a + "/active").param("active", "false").session(admin).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/users").session(admin).with(csrf()).param("username", "boss").param("fullName", "Boss")
                .param("password", "Boss12345").param("roles", "ROLE_OWNER"));
        assertThat(jdbc.queryForObject("select count(*) from users where username = 'boss'", Long.class)).isZero();
        var roles = mvc.perform(get("/users/new").session(admin)).andReturn().getModelAndView().getModel().get("roles");
        assertThat(roles.toString()).doesNotContain("OWNER");
        assertThat((List<?>) roles).noneMatch(r -> ((com.school.entity.Role) r).getName().equals("ROLE_OWNER"));
    }

    @Test
    void pausedSchoolIsLockedOutAndOthersKeepWorking() throws Exception {
        MockHttpSession owner = login("OWNER", "owner", "Owner@12345");
        MockHttpSession admin = adminB();
        try {
            mvc.perform(post("/owner/schools/" + b + "/active").param("active", "false").session(owner).with(csrf()));
            mvc.perform(get("/users").session(admin)).andExpect(redirectedUrl("/login?paused"));
            assertThat(tryLogin(B, "admin", B_PASSWORD).getResponse().getRedirectedUrl()).isEqualTo("/login?paused");
            login(A, "admin", "Admin@12345");
        } finally {
            mvc.perform(post("/owner/schools/" + b + "/active").param("active", "true").session(owner).with(csrf()));
        }
        adminB();
    }

    @Test
    void switchingSchoolInsideATransactionIsRefused() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> in(a, () -> SchoolScope.call(b, () -> 1)))
                .isInstanceOf(IllegalStateException.class);
        assertThat(in(b, () -> students.findAll())).extracting(Student::getId).isEmpty();
    }
}
