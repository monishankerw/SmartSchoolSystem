package com.school.controller;

import com.school.dto.AcademicYearForm;
import com.school.dto.SchoolForm;
import com.school.entity.AcademicYear;
import com.school.entity.School;
import com.school.service.AcademicYearService;
import com.school.service.AuditService;
import com.school.service.SchoolService;
import com.school.utility.PageUtils;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.Set;

/** School profile, academic years and the audit trail (administrators only). */
@Controller
@PreAuthorize("hasRole('ADMIN')")
public class SettingsController {

    private final SchoolService schoolService;
    private final AcademicYearService academicYearService;
    private final AuditService auditService;

    public SettingsController(SchoolService schoolService, AcademicYearService academicYearService, AuditService auditService) {
        this.schoolService = schoolService;
        this.academicYearService = academicYearService;
        this.auditService = auditService;
    }

    @GetMapping("/settings")
    public String settings(Model model) {
        if (!model.containsAttribute("schoolForm")) {
            model.addAttribute("schoolForm", toForm(schoolService.getSchool()));
        }
        model.addAttribute("years", academicYearService.findAll());
        if (!model.containsAttribute("yearForm")) {
            model.addAttribute("yearForm", new AcademicYearForm());
        }
        return "settings/index";
    }

    @PostMapping("/settings/school")
    public String saveSchool(@Valid @ModelAttribute("schoolForm") SchoolForm form, BindingResult result, Model model,
                             RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("years", academicYearService.findAll());
            model.addAttribute("yearForm", new AcademicYearForm());
            return "settings/index";
        }
        schoolService.update(form);
        redirect.addFlashAttribute("successMessage", "School profile updated.");
        return "redirect:/settings";
    }

    @PostMapping("/settings/years")
    public String saveYear(@Valid @ModelAttribute("yearForm") AcademicYearForm form, BindingResult result,
                           RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/settings";
        }
        AcademicYear year = academicYearService.save(form);
        redirect.addFlashAttribute("successMessage", "Academic year " + year.getName() + " saved.");
        return "redirect:/settings";
    }

    @PostMapping("/settings/years/{id}/current")
    public String makeCurrent(@PathVariable Long id, RedirectAttributes redirect) {
        academicYearService.makeCurrent(id);
        redirect.addFlashAttribute("successMessage", "Current academic year changed.");
        return "redirect:/settings";
    }

    @GetMapping("/audit")
    public String audit(@RequestParam(required = false) String q, @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "25") int size, Model model) {
        model.addAttribute("logs", auditService.search(PageUtils.normalize(q),
                PageUtils.pageable(page, size, null, Set.of(), Sort.by(Sort.Direction.DESC, "createdAt"))));
        model.addAttribute("q", q);
        model.addAttribute("pageQuery", PageUtils.queryString(Map.of("q", q == null ? "" : q)));
        return "audit/list";
    }

    private static SchoolForm toForm(School s) {
        SchoolForm f = new SchoolForm();
        if (s != null) {
            f.setName(s.getName());
            f.setBoard(s.getBoard());
            f.setAffiliationNo(s.getAffiliationNo());
            f.setAddress(s.getAddress());
            f.setCity(s.getCity());
            f.setState(s.getState());
            f.setPincode(s.getPincode());
            f.setPhone(s.getPhone());
            f.setEmail(s.getEmail());
            f.setWebsite(s.getWebsite());
            f.setPrincipalName(s.getPrincipalName());
            f.setLogoUrl(s.getLogoUrl());
        }
        return f;
    }
}
