package com.school.config;

import com.school.entity.AcademicYear;
import com.school.entity.School;
import com.school.security.SecurityUser;
import com.school.service.AcademicYearService;
import com.school.service.NotificationService;
import com.school.service.SchoolService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Values every JSP layout needs: school branding, current academic year, logged-in user and unread notifications. */
@ControllerAdvice(basePackages = "com.school.controller")
public class GlobalModelAttributes {

    private final SchoolService schoolService;
    private final AcademicYearService academicYearService;
    private final NotificationService notificationService;

    public GlobalModelAttributes(SchoolService schoolService, AcademicYearService academicYearService,
                                 NotificationService notificationService) {
        this.schoolService = schoolService;
        this.academicYearService = academicYearService;
        this.notificationService = notificationService;
    }

    @ModelAttribute("school")
    public School school() {
        return schoolService.getSchool();
    }

    @ModelAttribute("currentYear")
    public AcademicYear currentYear() {
        return academicYearService.findCurrent().orElse(null);
    }

    @ModelAttribute("currentUser")
    public SecurityUser currentUser(@AuthenticationPrincipal SecurityUser user) {
        return user;
    }

    @ModelAttribute("unreadNotifications")
    public long unreadNotifications(@AuthenticationPrincipal SecurityUser user) {
        return user == null ? 0 : notificationService.countUnread(user.getId());
    }
}
