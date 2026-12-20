package com.school.controller;

import com.school.security.SecurityUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Login page (a controller rather than a view mapping so the page receives the branding images). */
@Controller
public class LoginController {

    private final com.school.service.SetupService setupService;

    public LoginController(com.school.service.SetupService setupService) {
        this.setupService = setupService;
    }

    @GetMapping("/login")
    public String login(@AuthenticationPrincipal SecurityUser user, org.springframework.ui.Model model) {
        if (user != null) {
            return "redirect:/";
        }
        model.addAttribute("setupRequired", setupService.isSetupRequired());
        return "login";
    }

    /**
     * Logout itself is POST-only (CSRF-protected). A GET (typed URL, old bookmark) just goes to the right page instead
     * of being remembered as the post-login destination and ending on a 404.
     */
    @GetMapping("/logout")
    public String logoutGet(@AuthenticationPrincipal SecurityUser user) {
        return user != null ? "redirect:/" : "redirect:/login";
    }
}
