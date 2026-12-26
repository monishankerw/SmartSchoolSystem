package com.school.service;

import com.school.tenancy.CurrentSchool;
import com.school.tenancy.PerSchoolCache;
import com.school.dto.BrandingView;
import com.school.entity.MediaFile;
import com.school.entity.School;
import com.school.entity.enums.ImageSlot;
import com.school.exception.BusinessException;
import com.school.repository.MediaFileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Resolves which image each page shows. The result is cached for a minute (every page needs it) and refreshed
 * immediately on this instance when images change; other instances pick up changes within the TTL.
 */
@Service
public class BrandingService {

    private static final Duration TTL = Duration.ofSeconds(60);

    private final MediaFileRepository mediaRepository;
    private final SchoolContext schoolContext;
    private final AuditService auditService;

    private final PerSchoolCache<BrandingView> cached;

    public BrandingService(MediaFileRepository mediaRepository, SchoolContext schoolContext, CurrentSchool currentSchool,
                           AuditService auditService) {
        this.mediaRepository = mediaRepository;
        this.schoolContext = schoolContext;
        this.cached = new PerSchoolCache<>(currentSchool, TTL, this::load);
        this.auditService = auditService;
    }

    /** Not transactional: a cached answer must not cost a trip to the database. */
    public BrandingView current() {
        return cached.get();
    }

    /** Drops the cached view now and again when the current transaction finishes. */
    public void invalidate() {
        cached.invalidate();
    }

    /** Seconds between automatic background changes: 0 (off) or 3 to 3600. */
    @Transactional
    public BrandingView updateRotationSeconds(int seconds) {
        if (seconds != 0 && (seconds < 3 || seconds > 3600)) {
            throw new BusinessException("Rotation interval must be 0 (off) or between 3 and 3600 seconds.");
        }
        School school = schoolContext.findCurrentSchool()
                .orElseThrow(() -> new BusinessException("School profile is missing"));
        school.setBackgroundRotationSeconds(seconds);
        auditService.log("UPDATE", "School", school.getId(), "Background rotation set to " + seconds + " s");
        invalidate();
        return load();
    }

    private BrandingView load() {
        Map<ImageSlot, List<String>> urls = new EnumMap<>(ImageSlot.class);
        for (MediaFile m : mediaRepository.findActiveBranding()) {
            urls.computeIfAbsent(m.getSlot(), k -> new java.util.ArrayList<>()).add(m.getUrl());
        }
        School school = schoolContext.findCurrentSchool().orElse(null);
        String schoolLogo = school != null && StringUtils.hasText(school.getLogoUrl()) ? school.getLogoUrl() : null;
        int rotation = school != null && school.getBackgroundRotationSeconds() != null
                ? school.getBackgroundRotationSeconds() : 8;
        return new BrandingView(
                last(urls, ImageSlot.LOGO, schoolLogo),
                last(urls, ImageSlot.FAVICON, null),
                last(urls, ImageSlot.STUDENT_PLACEHOLDER, null),
                all(urls, ImageSlot.LOGIN_BACKGROUND),
                all(urls, ImageSlot.DASHBOARD_BACKGROUND),
                rotation);
    }

    /** Single slots: the active upload, else the configured fallback, else the bundled default. */
    private static String last(Map<ImageSlot, List<String>> urls, ImageSlot slot, String fallback) {
        List<String> list = urls.get(slot);
        if (list != null && !list.isEmpty()) {
            return list.get(list.size() - 1);
        }
        return fallback != null ? fallback : slot.getDefaultPath();
    }

    private static List<String> all(Map<ImageSlot, List<String>> urls, ImageSlot slot) {
        List<String> list = urls.get(slot);
        return list == null || list.isEmpty() ? List.of(slot.getDefaultPath()) : list;
    }
}
