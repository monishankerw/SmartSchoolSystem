package com.school.controller;

import com.school.exception.BusinessException;
import com.school.exception.RateLimitExceededException;
import com.school.service.PasswordResetService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Public forgot-password and reset-password pages. */
@Controller
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @GetMapping("/forgot-password")
    public String forgotForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgot(@RequestParam(required = false) String usernameOrEmail, HttpServletRequest request, Model model) {
        try {
            passwordResetService.requestReset(usernameOrEmail, request.getRemoteAddr());
            model.addAttribute("sent", true);
        } catch (RateLimitExceededException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetForm(@RequestParam(required = false) String token, Model model) {
        model.addAttribute("token", token);
        model.addAttribute("valid", passwordResetService.isValid(token));
        model.addAttribute("activation", passwordResetService.isActivation(token));
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String reset(@RequestParam String token, @RequestParam String newPassword,
                        @RequestParam String confirmPassword, Model model) {
        try {
            passwordResetService.resetPassword(token, newPassword, confirmPassword);
        } catch (BusinessException e) {
            model.addAttribute("token", token);
            model.addAttribute("valid", passwordResetService.isValid(token));
            model.addAttribute("error", e.getMessage());
            return "reset-password";
        }
        return "redirect:/login?reset";
    }
}
