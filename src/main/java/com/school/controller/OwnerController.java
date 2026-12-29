package com.school.controller;

import com.school.entity.enums.InstitutionType;
import com.school.dto.SchoolRegistrationForm;
import com.school.exception.BusinessException;
import com.school.tenancy.OwnerService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** The platform owner adds schools and pauses or resumes them. */
@Controller
@RequestMapping("/owner/schools")
@PreAuthorize("hasRole('OWNER')")
public class OwnerController {

    /** States, then union territories. */
    private static final List<String> STATES = List.of("Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar",
            "Chhattisgarh", "Goa", "Gujarat", "Haryana", "Himachal Pradesh", "Jharkhand", "Karnataka", "Kerala",
            "Madhya Pradesh", "Maharashtra", "Manipur", "Meghalaya", "Mizoram", "Nagaland", "Odisha", "Punjab",
            "Rajasthan", "Sikkim", "Tamil Nadu", "Telangana", "Tripura", "Uttar Pradesh", "Uttarakhand", "West Bengal",
            "Andaman and Nicobar Islands", "Chandigarh", "Dadra and Nagar Haveli and Daman and Diu", "Delhi",
            "Jammu and Kashmir", "Ladakh", "Lakshadweep", "Puducherry");
    private static final List<String> BOARDS = List.of("CBSE", "CISCE (ICSE/ISC)", "State board", "NIOS", "IB",
            "Cambridge (IGCSE)", "UGC university", "State university", "Autonomous college", "AICTE", "None", "Other");

    private final OwnerService ownerService;

    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @GetMapping
    public String list(Model model) {
        List<OwnerService.Row> all = ownerService.list();
        model.addAttribute("schools", all);
        model.addAttribute("totals", OwnerService.totals(all));
        return "owner/schools";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("schoolForm", new SchoolRegistrationForm());
        return form(model);
    }

    @PostMapping
    public String add(@Valid @ModelAttribute("schoolForm") SchoolRegistrationForm form, BindingResult result, Model model,
                      RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return form(model);
        }
        OwnerService.NewSchool created;
        try {
            created = ownerService.add(form);
        } catch (BusinessException e) {
            result.reject("school", e.getMessage());
            return form(model);
        }
        redirect.addFlashAttribute("newCode", created.code());
        redirect.addFlashAttribute("newUsername", created.adminUsername());
        redirect.addFlashAttribute("newPassword", created.temporaryPassword());
        redirect.addFlashAttribute("successMessage", "Added.");
        return "redirect:/owner/schools";
    }

    @PostMapping("/{id}/active")
    public String active(@PathVariable Long id, @RequestParam boolean active, RedirectAttributes redirect) {
        ownerService.setActive(id, active);
        redirect.addFlashAttribute("successMessage", active ? "Access resumed." : "Access paused.");
        return "redirect:/owner/schools";
    }

    private String form(Model model) {
        model.addAttribute("states", STATES);
        model.addAttribute("types", InstitutionType.values());
        model.addAttribute("boards", BOARDS);
        return "owner/school-form";
    }
}
