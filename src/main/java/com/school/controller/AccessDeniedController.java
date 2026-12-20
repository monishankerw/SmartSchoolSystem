package com.school.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Target of Spring Security's access-denied forward. Mapped for every HTTP method because a rejected POST (for
 * example a missing CSRF token) is forwarded here as a POST; a GET-only mapping would answer 405 instead of 403.
 */
@Controller
public class AccessDeniedController {

    @RequestMapping("/access-denied")
    public String accessDenied(HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        return "error/403";
    }
}
