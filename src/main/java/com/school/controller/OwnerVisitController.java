package com.school.controller;

import com.school.exception.BusinessException;
import com.school.security.SecurityUser;
import com.school.service.AuditService;
import com.school.tenancy.SchoolDirectory;
import com.school.tenancy.SchoolScope;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * The owner opens a school and works in it as its administrator, then goes back. The school is kept in the sign-in of
 * the session, so every query stays limited to that one school exactly as for its own staff. Both the school's audit log
 * and the owner's show the visit.
 */
@Controller
public class OwnerVisitController {

    private final SchoolDirectory schools;
    private final AuditService auditService;
    private final SecurityContextRepository contexts = new HttpSessionSecurityContextRepository();

    public OwnerVisitController(SchoolDirectory schools, AuditService auditService) {
        this.schools = schools;
        this.auditService = auditService;
    }

    @PostMapping("/owner/schools/{id}/open")
    @PreAuthorize("hasRole('OWNER')")
    public String open(@PathVariable Long id, @AuthenticationPrincipal SecurityUser owner, HttpServletRequest request,
                       HttpServletResponse response) {
        SchoolDirectory.Info school = schools.byId(id).filter(s -> !s.platform())
                .orElseThrow(() -> new BusinessException("Institute not found."));
        auditService.log("OPEN", "School", id, "Opened " + school.name() + " (" + school.code() + ")");
        signIn(owner.visiting(id), request, response);
        SchoolScope.run(id, () -> auditService.log("OWNER_OPEN", "School", id, "The owner opened this place"));
        return "redirect:/dashboard";
    }

    @PostMapping("/owner-visit/leave")
    public String leave(@AuthenticationPrincipal SecurityUser user, HttpServletRequest request, HttpServletResponse response) {
        if (user == null || !user.isVisiting()) {
            return "redirect:/";
        }
        auditService.log("OWNER_LEAVE", "School", user.getSchoolId(), "The owner left this place");
        signIn(user.getOwner(), request, response);
        return "redirect:/owner/schools";
    }

    private void signIn(SecurityUser user, HttpServletRequest request, HttpServletResponse response) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities()));
        SecurityContextHolder.setContext(context);
        contexts.saveContext(context, request, response);
    }
}
