package com.school.email;

import com.school.dto.PendingFeeRow;
import com.school.entity.EmailSettings;
import com.school.service.AuditService;
import com.school.service.FeeService;
import com.school.service.SchoolContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Pending-fee reminder emails: on demand from the Pending fees page, and weekly on a schedule. */
@Service
public class FeeReminderService {

    private static final Logger log = LoggerFactory.getLogger(FeeReminderService.class);

    private final FeeService feeService;
    private final EmailEvents emailEvents;
    private final EmailSettingsService settingsService;
    private final SchoolContext schoolContext;
    private final AuditService auditService;

    public FeeReminderService(FeeService feeService, EmailEvents emailEvents, EmailSettingsService settingsService,
                              SchoolContext schoolContext, AuditService auditService) {
        this.feeService = feeService;
        this.emailEvents = emailEvents;
        this.settingsService = settingsService;
        this.schoolContext = schoolContext;
        this.auditService = auditService;
    }

    /** Queues one reminder per student with dues (and a parent email). Repeated runs on the same day are no-ops. */
    @Transactional
    public int sendReminders(Long classId) {
        int queued = 0;
        for (PendingFeeRow row : feeService.pendingFees(classId)) {
            if (emailEvents.feeReminder(row.getStudent(), feeService.duesForStudent(row.getStudent()))) {
                queued++;
            }
        }
        auditService.log("FEE_REMINDER", "EmailNotification", null, "Queued " + queued + " fee reminder email(s)"
                + (classId != null ? " for class " + classId : ""));
        return queued;
    }

    @Scheduled(cron = "${app.mail.fee-reminder-cron:0 0 9 * * MON}", zone = "Asia/Kolkata")
    @Transactional
    public void scheduledReminders() {
        EmailSettings settings = settingsService.forSchool(schoolContext.currentSchoolId());
        if (!settings.isEnabled() || !settings.isFeeRemindersEnabled()) {
            return;
        }
        int n = sendReminders(null);
        log.info("Scheduled fee reminders: {} email(s) queued", n);
    }
}
