package com.school.controller;

import com.school.dto.UserForm;
import com.school.entity.User;
import com.school.mapper.UserMapper;
import com.school.service.UserService;
import com.school.utility.PageUtils;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.Set;

/** User accounts and role assignment (administrators only). */
@Controller
@RequestMapping("/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private static final Set<String> SORTABLE = Set.of("username", "fullName", "lastLoginAt", "enabled");

    private final UserService userService;
    private final UserMapper mapper;

    public UserController(UserService userService, UserMapper mapper) {
        this.userService = userService;
        this.mapper = mapper;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "15") int size, @RequestParam(required = false) String sort, Model model) {
        model.addAttribute("users", userService.search(PageUtils.normalize(q),
                PageUtils.pageable(page, size, sort, SORTABLE, Sort.by("username"))));
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        model.addAttribute("filterQuery", PageUtils.queryString(Map.of("q", q == null ? "" : q)));
        model.addAttribute("pageQuery", PageUtils.queryString(Map.of("q", q == null ? "" : q, "sort", sort == null ? "" : sort)));
        return "user/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("userForm", new UserForm());
        return formView(model);
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("userForm", mapper.toForm(userService.get(id)));
        return formView(model);
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("userForm") UserForm form, BindingResult result, Model model,
                       RedirectAttributes redirect) {
        if (form.getId() == null && !StringUtils.hasText(form.getPassword())) {
            result.rejectValue("password", "required", "Password is required for a new user");
        }
        if (result.hasErrors()) {
            return formView(model);
        }
        User saved = userService.save(form);
        redirect.addFlashAttribute("successMessage", "User " + saved.getUsername() + " saved.");
        return "redirect:/users";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirect) {
        userService.toggleEnabled(id);
        redirect.addFlashAttribute("successMessage", "User status updated.");
        return "redirect:/users";
    }

    private String formView(Model model) {
        model.addAttribute("roles", userService.allRoles());
        return "user/form";
    }
}
