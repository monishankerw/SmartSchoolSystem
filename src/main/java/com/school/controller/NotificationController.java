package com.school.controller;

import com.school.entity.Notification;
import com.school.exception.ResourceNotFoundException;
import com.school.security.SecurityUser;
import com.school.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** The signed-in user's in-app notifications. */
@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "15") int size,
                       @AuthenticationPrincipal SecurityUser user,
                       Model model) {
        int safeSize = size <= 0 ? 15 : Math.min(size, 100);
        Page<Notification> notifications = user == null ? Page.empty(PageRequest.of(0, safeSize))
                : notificationService.forUser(user.getId(), PageRequest.of(Math.max(page, 0), safeSize));
        model.addAttribute("notifications", notifications);
        return "notification/list";
    }

    /** Marks one of the user's own notifications as read and follows its link when it is a local path. */
    @PostMapping("/{id}/read")
    public String read(@PathVariable Long id, @AuthenticationPrincipal SecurityUser user) {
        if (user == null) {
            throw new ResourceNotFoundException("Notification", id);
        }
        Notification n = notificationService.markSeen(id, user.getId());
        return isSafeLocalLink(n.getLink()) ? "redirect:" + n.getLink() : "redirect:/notifications";
    }

    @PostMapping("/read-all")
    public String readAll(@AuthenticationPrincipal SecurityUser user, RedirectAttributes redirect) {
        int count = user == null ? 0 : notificationService.markAllSeen(user.getId());
        redirect.addFlashAttribute("successMessage", count == 0 ? "No unread notifications."
                : count + " notification(s) marked as read.");
        return "redirect:/notifications";
    }

    /**
     * Open-redirect protection: only an application-relative path such as "/notices/5" is followed. Absolute URLs,
     * protocol-relative "//host" and backslash tricks are rejected.
     */
    static boolean isSafeLocalLink(String link) {
        if (link == null || link.isBlank() || !link.startsWith("/")) {
            return false;
        }
        if (link.startsWith("//") || link.contains("\\") || link.contains("://")) {
            return false;
        }
        for (char c : link.toCharArray()) {
            if (Character.isWhitespace(c) || Character.isISOControl(c)) {
                return false;
            }
        }
        return true;
    }
}
