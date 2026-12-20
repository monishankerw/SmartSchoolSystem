package com.school.service;

import com.school.entity.MediaContent;
import com.school.entity.MediaFile;
import com.school.entity.Student;
import com.school.entity.enums.ImageSlot;
import com.school.exception.BusinessException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.MediaContentRepository;
import com.school.repository.MediaFileRepository;
import com.school.repository.StudentRepository;
import com.school.security.CurrentUserService;
import com.school.utility.ImageInspector;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Upload, list, reorder, activate and delete images for every {@link ImageSlot}.
 *
 * <p>Uploads are validated by content (magic bytes), size and dimensions per slot. Single-image slots keep previous
 * uploads as inactive history, so an older logo can be re-activated. Images are stored in the database so backups,
 * Docker redeploys and multiple app instances need no shared file system.</p>
 */
@Service
public class MediaService {

    /** Per-slot rules: max bytes, minimum width (px). */
    private static final Map<ImageSlot, long[]> RULES = Map.of(
            ImageSlot.LOGIN_BACKGROUND, new long[]{5L * 1024 * 1024, 800},
            ImageSlot.DASHBOARD_BACKGROUND, new long[]{5L * 1024 * 1024, 800},
            ImageSlot.LOGO, new long[]{1024L * 1024, 32},
            ImageSlot.FAVICON, new long[]{512L * 1024, 16},
            ImageSlot.STUDENT_PLACEHOLDER, new long[]{1024L * 1024, 32},
            ImageSlot.STUDENT_PHOTO, new long[]{2L * 1024 * 1024, 64});
    private static final int MAX_DIMENSION = 10_000;
    private static final int MAX_ACTIVE_BACKGROUNDS = 12;

    private final MediaFileRepository mediaRepository;
    private final MediaContentRepository contentRepository;
    private final StudentRepository studentRepository;
    private final CurrentUserService currentUserService;
    private final BrandingService brandingService;
    private final AuditService auditService;

    public MediaService(MediaFileRepository mediaRepository, MediaContentRepository contentRepository,
                        StudentRepository studentRepository, CurrentUserService currentUserService,
                        BrandingService brandingService, AuditService auditService) {
        this.mediaRepository = mediaRepository;
        this.contentRepository = contentRepository;
        this.studentRepository = studentRepository;
        this.currentUserService = currentUserService;
        this.brandingService = brandingService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<MediaFile> brandingImages(ImageSlot slot) {
        if (slot == ImageSlot.STUDENT_PHOTO) {
            throw new BusinessException("Student photos are managed from the student's profile.");
        }
        return mediaRepository.findBranding(slot);
    }

    @Transactional(readOnly = true)
    public MediaFile get(Long id) {
        return mediaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Image", id));
    }

    /** Upload a branding image. For single-image slots the new image replaces the current one immediately. */
    @Transactional
    public MediaFile upload(ImageSlot slot, byte[] bytes, String originalName, String altText) {
        if (slot == null || slot == ImageSlot.STUDENT_PHOTO) {
            throw new BusinessException("Choose a valid image slot.");
        }
        if (slot.isMultiple() && mediaRepository.findActiveBySlot(slot).size() >= MAX_ACTIVE_BACKGROUNDS) {
            throw new BusinessException("At most " + MAX_ACTIVE_BACKGROUNDS + " active images are allowed for "
                    + slot.getDescription() + ". Deactivate or delete one first.");
        }
        MediaFile media = store(slot, bytes, originalName, altText);
        if (!slot.isMultiple()) {
            mediaRepository.deactivateOthers(slot, media.getId());
        }
        auditService.log("UPLOAD", "MediaFile", media.getId(), slot + " image '" + media.getOriginalName() + "' ("
                + media.getSizeBytes() / 1024 + " KB)");
        brandingService.invalidate();
        return media;
    }

    /** Change active flag, display order or alt text. Activating a single-slot image deactivates the others. */
    @Transactional
    public MediaFile update(Long id, Boolean active, Integer sortOrder, String altText) {
        MediaFile media = get(id);
        if (media.getSlot() == ImageSlot.STUDENT_PHOTO) {
            throw new BusinessException("Student photos are managed from the student's profile.");
        }
        if (active != null && active && media.getSlot().isMultiple() && !media.isActive()
                && mediaRepository.findActiveBySlot(media.getSlot()).size() >= MAX_ACTIVE_BACKGROUNDS) {
            throw new BusinessException("At most " + MAX_ACTIVE_BACKGROUNDS + " active background images are allowed.");
        }
        if (active != null) {
            media.setActive(active);
        }
        if (sortOrder != null) {
            media.setSortOrder(Math.max(0, Math.min(sortOrder, 10_000)));
        }
        if (altText != null) {
            media.setAltText(trimTo(altText, 150));
        }
        // Bulk deactivation last: it flushes the changes above, then clears the persistence context.
        if (Boolean.TRUE.equals(active) && !media.getSlot().isMultiple()) {
            mediaRepository.deactivateOthers(media.getSlot(), media.getId());
        }
        auditService.log("UPDATE", "MediaFile", id, media.getSlot() + " active=" + media.isActive()
                + " order=" + media.getSortOrder());
        brandingService.invalidate();
        return media;
    }

    @Transactional
    public void delete(Long id) {
        MediaFile media = get(id);
        if (media.getSlot() == ImageSlot.STUDENT_PHOTO) {
            throw new BusinessException("Remove student photos from the student's profile.");
        }
        remove(media);
        auditService.log("DELETE", "MediaFile", id, media.getSlot() + " image '" + media.getOriginalName() + "'");
        brandingService.invalidate();
    }

    /** Upload or replace a student's photo; the previous uploaded photo is deleted. */
    @Transactional
    public MediaFile uploadStudentPhoto(Long studentId, byte[] bytes, String originalName) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        MediaFile media = store(ImageSlot.STUDENT_PHOTO, bytes, originalName, student.getFullName());
        deleteUploadedPhoto(student);
        student.setPhotoUrl(media.getUrl());
        auditService.log("UPLOAD", "Student", studentId, "Photo updated for " + student.getAdmissionNo());
        return media;
    }

    @Transactional
    public void removeStudentPhoto(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        deleteUploadedPhoto(student);
        student.setPhotoUrl(null);
        auditService.log("DELETE", "Student", studentId, "Photo removed for " + student.getAdmissionNo());
    }

    /** Image and bytes for serving. */
    @Transactional(readOnly = true)
    public StoredImage load(String publicKey) {
        MediaFile media = mediaRepository.findByPublicKey(publicKey)
                .orElseThrow(() -> new ResourceNotFoundException("Image", publicKey));
        byte[] bytes = contentRepository.findById(media.getId()).map(MediaContent::getContent)
                .orElseThrow(() -> new ResourceNotFoundException("Image content", publicKey));
        return new StoredImage(media.getSlot(), media.getContentType(), media.getSha256(), bytes);
    }

    public record StoredImage(ImageSlot slot, String contentType, String sha256, byte[] bytes) {
    }

    // ---------- internals ----------

    private MediaFile store(ImageSlot slot, byte[] bytes, String originalName, String altText) {
        long[] rule = RULES.get(slot);
        if (bytes == null || bytes.length == 0) {
            throw new BusinessException("Choose an image file to upload.");
        }
        if (bytes.length > rule[0]) {
            throw new BusinessException("The image is too large (" + bytes.length / 1024 + " KB). Maximum for "
                    + slot.getDescription() + " is " + rule[0] / 1024 + " KB.");
        }
        ImageInspector.ImageInfo info = ImageInspector.inspect(bytes);
        if (info == null) {
            throw new BusinessException("Unsupported file. Upload a PNG, JPEG, WebP or GIF image.");
        }
        if (info.width() != null && info.height() != null) {
            if (info.width() > MAX_DIMENSION || info.height() > MAX_DIMENSION) {
                throw new BusinessException("Image dimensions are too large (max " + MAX_DIMENSION + " px).");
            }
            if (info.width() < rule[1]) {
                throw new BusinessException("The image is too small (" + info.width() + " px wide). Use at least "
                        + rule[1] + " px for " + slot.getDescription() + ".");
            }
        }
        MediaFile media = new MediaFile();
        media.setPublicKey(UUID.randomUUID().toString());
        media.setSlot(slot);
        media.setOriginalName(safeName(originalName));
        media.setContentType(info.contentType());
        media.setSizeBytes((long) bytes.length);
        media.setSha256(sha256(bytes));
        media.setWidth(info.width());
        media.setHeight(info.height());
        media.setAltText(trimTo(altText, 150));
        media.setSortOrder(slot.isMultiple() ? mediaRepository.maxSortOrder(slot) + 10 : 0);
        media.setActive(true);
        media.setUploadedBy(currentUserService.currentUserReference());
        media = mediaRepository.saveAndFlush(media);
        contentRepository.save(new MediaContent(media.getId(), bytes));
        return media;
    }

    private void deleteUploadedPhoto(Student student) {
        String url = student.getPhotoUrl();
        if (url != null && url.startsWith("/media/")) {
            String key = url.substring("/media/".length()).split("/")[0];
            mediaRepository.findByPublicKey(key)
                    .filter(m -> m.getSlot() == ImageSlot.STUDENT_PHOTO)
                    .ifPresent(this::remove);
        }
    }

    private void remove(MediaFile media) {
        contentRepository.deleteById(media.getId());
        mediaRepository.delete(media);
        mediaRepository.flush();
    }

    private static String safeName(String name) {
        String n = StringUtils.hasText(name) ? StringUtils.getFilename(name.replace('\\', '/')) : "image";
        n = n == null ? "image" : n.replaceAll("[^A-Za-z0-9._ -]", "_");
        return trimTo(n, 255);
    }

    private static String trimTo(String s, int max) {
        if (s == null || s.isBlank()) {
            return null;
        }
        String t = s.trim();
        return t.length() > max ? t.substring(0, max) : t;
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
