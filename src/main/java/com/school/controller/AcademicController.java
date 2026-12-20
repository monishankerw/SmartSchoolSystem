package com.school.controller;

import com.school.dto.SchoolClassForm;
import com.school.dto.SectionForm;
import com.school.dto.SubjectForm;
import com.school.mapper.AcademicMapper;
import com.school.service.AcademicService;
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

/** Classes, sections and subjects. Read: Admin, Principal, Teacher. Write: Admin, Principal. */
@Controller
@RequestMapping("/academics")
@PreAuthorize("hasAnyRole('ADMIN','PRINCIPAL','TEACHER')")
public class AcademicController {

    private static final String WRITE = "hasAnyRole('ADMIN','PRINCIPAL')";

    private final AcademicService academicService;
    private final AcademicMapper mapper;
    public AcademicController(AcademicService academicService, AcademicMapper mapper) {
        this.academicService = academicService;
        this.mapper = mapper;
    }

    // ---------- Classes & sections (one page) ----------

    @GetMapping("/classes")
    public String classes(Model model) {
        model.addAttribute("classes", academicService.allClasses());
        model.addAttribute("sections", academicService.allSections());
        if (!model.containsAttribute("classForm")) {
            model.addAttribute("classForm", new SchoolClassForm());
        }
        if (!model.containsAttribute("sectionForm")) {
            model.addAttribute("sectionForm", new SectionForm());
        }
        model.addAttribute("teachers", academicService.activeTeachers());
        return "academics/classes";
    }

    @GetMapping("/classes/{id}/edit")
    @PreAuthorize(WRITE)
    public String editClass(@PathVariable Long id, Model model) {
        model.addAttribute("classForm", mapper.toForm(academicService.getClass(id)));
        return "academics/class-form";
    }

    @PostMapping("/classes")
    @PreAuthorize(WRITE)
    public String saveClass(@Valid @ModelAttribute("classForm") SchoolClassForm form, BindingResult result,
                            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("errorMessage", firstError(result));
            return form.getId() == null ? "redirect:/academics/classes" : "redirect:/academics/classes/" + form.getId() + "/edit";
        }
        academicService.saveClass(form);
        redirect.addFlashAttribute("successMessage", "Class saved.");
        return "redirect:/academics/classes";
    }

    @PostMapping("/classes/{id}/delete")
    @PreAuthorize(WRITE)
    public String deleteClass(@PathVariable Long id, RedirectAttributes redirect) {
        academicService.deleteClass(id);
        redirect.addFlashAttribute("successMessage", "Class deleted.");
        return "redirect:/academics/classes";
    }

    @GetMapping("/sections/{id}/edit")
    @PreAuthorize(WRITE)
    public String editSection(@PathVariable Long id, Model model) {
        model.addAttribute("sectionForm", mapper.toForm(academicService.getSection(id)));
        model.addAttribute("classes", academicService.allClasses());
        model.addAttribute("teachers", academicService.activeTeachers());
        return "academics/section-form";
    }

    @PostMapping("/sections")
    @PreAuthorize(WRITE)
    public String saveSection(@Valid @ModelAttribute("sectionForm") SectionForm form, BindingResult result,
                              RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("errorMessage", firstError(result));
            return "redirect:/academics/classes";
        }
        academicService.saveSection(form);
        redirect.addFlashAttribute("successMessage", "Section saved.");
        return "redirect:/academics/classes";
    }

    @PostMapping("/sections/{id}/delete")
    @PreAuthorize(WRITE)
    public String deleteSection(@PathVariable Long id, RedirectAttributes redirect) {
        academicService.deleteSection(id);
        redirect.addFlashAttribute("successMessage", "Section deleted.");
        return "redirect:/academics/classes";
    }

    // ---------- Subjects ----------

    @GetMapping("/subjects")
    public String subjects(@RequestParam(required = false) Long classId, Model model) {
        model.addAttribute("subjects", classId == null ? academicService.allSubjects() : academicService.subjectsOfClass(classId));
        model.addAttribute("classes", academicService.allClasses());
        model.addAttribute("classId", classId);
        SubjectForm form = new SubjectForm();
        form.setClassId(classId);
        model.addAttribute("subjectForm", form);
        return "academics/subjects";
    }

    @GetMapping("/subjects/{id}/edit")
    @PreAuthorize(WRITE)
    public String editSubject(@PathVariable Long id, Model model) {
        model.addAttribute("subjectForm", mapper.toForm(academicService.getSubject(id)));
        model.addAttribute("classes", academicService.allClasses());
        return "academics/subject-form";
    }

    @PostMapping("/subjects")
    @PreAuthorize(WRITE)
    public String saveSubject(@Valid @ModelAttribute("subjectForm") SubjectForm form, BindingResult result,
                              Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("classes", academicService.allClasses());
            return "academics/subject-form";
        }
        academicService.saveSubject(form);
        redirect.addFlashAttribute("successMessage", "Subject saved.");
        return "redirect:/academics/subjects?classId=" + form.getClassId();
    }

    @PostMapping("/subjects/{id}/delete")
    @PreAuthorize(WRITE)
    public String deleteSubject(@PathVariable Long id, RedirectAttributes redirect) {
        academicService.deleteSubject(id);
        redirect.addFlashAttribute("successMessage", "Subject deleted.");
        return "redirect:/academics/subjects";
    }

    private static String firstError(BindingResult result) {
        return result.getAllErrors().isEmpty() ? "Please correct the form."
                : result.getAllErrors().get(0).getDefaultMessage();
    }
}
