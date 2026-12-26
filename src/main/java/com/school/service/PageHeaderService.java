package com.school.service;

import com.school.security.SecurityUser;
import com.school.subscription.SubscriptionService;
import com.school.subscription.SubscriptionStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Per-user figures shown around every page, read together in one short transaction. */
@Service
public class PageHeaderService {

    public record Header(long unreadNotifications, SubscriptionStatus subscription) {
    }

    private final NotificationService notificationService;
    private final SubscriptionService subscriptionService;

    public PageHeaderService(NotificationService notificationService, SubscriptionService subscriptionService) {
        this.notificationService = notificationService;
        this.subscriptionService = subscriptionService;
    }

    @Transactional
    public Header forUser(SecurityUser user) {
        return new Header(notificationService.countUnread(user.getId()),
                user.hasRole("ADMIN") ? subscriptionService.currentStatus() : null);
    }
}
