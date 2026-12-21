package com.school.config;

import com.school.entity.AcademicYear;
import com.school.entity.School;
import com.school.security.SecurityUser;
import com.school.dto.BrandingView;
import com.school.service.AcademicYearService;
import com.school.service.BrandingService;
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
    private final BrandingService brandingService;
    private final com.school.subscription.SubscriptionService subscriptionService;

    public GlobalModelAttributes(SchoolService schoolService, AcademicYearService academicYearService,
                                 NotificationService notificationService, BrandingService brandingService,
                                 com.school.subscription.SubscriptionService subscriptionService) {
        this.schoolService = schoolService;
        this.academicYearService = academicYearService;
        this.notificationService = notificationService;
        this.brandingService = brandingService;
        this.subscriptionService = subscriptionService;
    }

    /** Subscription state for the trial/expiry banner shown to administrators. */
    @ModelAttribute("subscription")
    public com.school.subscription.SubscriptionStatus subscription(@AuthenticationPrincipal SecurityUser user) {
        return user != null && user.hasRole("ADMIN") ? subscriptionService.currentStatus() : null;
    }

    /** Logo, favicon, placeholder and rotating background images for the layout. */
    @ModelAttribute("branding")
    public BrandingView branding() {
        return brandingService.current();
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
