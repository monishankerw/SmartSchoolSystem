package com.school.controller;

import com.school.dto.auth.SetupForm;
import com.school.exception.BusinessException;
import com.school.service.SetupService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** First-run page that creates the initial administrator; disappears once any user exists. */
@Controller
@RequestMapping("/setup")
public class SetupController {

    private final SetupService setupService;

    public SetupController(SetupService setupService) {
        this.setupService = setupService;
    }

    @GetMapping
    public String form(Model model) {
        if (!setupService.isSetupRequired()) {
            return "redirect:/login";
        }
        setupService.ensureSetupCode();
        model.addAttribute("setupForm", new SetupForm());
        return "setup";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("setupForm") SetupForm form, BindingResult result, Model model) {
        if (!setupService.isSetupRequired()) {
            return "redirect:/login";
        }
        if (result.hasErrors()) {
            return "setup";
        }
        try {
            setupService.createFirstAdmin(form);
        } catch (BusinessException e) {
            form.setPassword(null);
            form.setConfirmPassword(null);
            model.addAttribute("setupError", e.getMessage());
            return "setup";
        }
        return "redirect:/login?setup";
    }
}
