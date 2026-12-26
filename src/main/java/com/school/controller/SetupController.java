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

/** First-run pages that create the initial administrator and the Owner; each disappears once its account exists. */
@Controller
@RequestMapping("/setup")
public class SetupController {

    private static final String OWNER_LOGIN = "redirect:/login?school=OWNER";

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

    @GetMapping("/owner")
    public String ownerForm(Model model) {
        if (!setupService.isOwnerSetupRequired()) {
            return OWNER_LOGIN;
        }
        setupService.ensureOwnerCode();
        SetupForm form = new SetupForm();
        form.setUsername("owner");
        model.addAttribute("setupForm", form);
        model.addAttribute("ownerSetup", true);
        return "setup";
    }

    @PostMapping("/owner")
    public String createOwner(@Valid @ModelAttribute("setupForm") SetupForm form, BindingResult result, Model model) {
        if (!setupService.isOwnerSetupRequired()) {
            return OWNER_LOGIN;
        }
        model.addAttribute("ownerSetup", true);
        if (result.hasErrors()) {
            return "setup";
        }
        try {
            setupService.createOwner(form);
        } catch (BusinessException e) {
            model.addAttribute("setupError", e.getMessage());
            return "setup";
        }
        return OWNER_LOGIN + "&setup";
    }
}
