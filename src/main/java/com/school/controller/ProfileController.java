package com.school.controller;

import com.school.dto.PasswordChangeForm;
import com.school.security.CurrentUserService;
import com.school.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** The signed-in user's own profile and password. Available to every role. */
@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final CurrentUserService currentUserService;
    private final UserService userService;

    public ProfileController(CurrentUserService currentUserService, UserService userService) {
        this.currentUserService = currentUserService;
        this.userService = userService;
    }

    @GetMapping
    public String profile(Model model) {
        model.addAttribute("user", currentUserService.requireCurrentUser());
        return "profile/index";
    }

    @GetMapping("/password")
    public String passwordForm(Model model) {
        model.addAttribute("passwordForm", new PasswordChangeForm());
        return "profile/password";
    }

    @PostMapping("/password")
    public String changePassword(@Valid @ModelAttribute("passwordForm") PasswordChangeForm form, BindingResult result,
                                 RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "profile/password";
        }
        userService.changeOwnPassword(form);
        redirect.addFlashAttribute("successMessage", "Password changed successfully.");
        return "redirect:/profile";
    }
}
