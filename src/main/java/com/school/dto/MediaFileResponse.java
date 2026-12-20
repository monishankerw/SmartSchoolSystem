package com.school.dto;

import com.school.entity.MediaFile;
import com.school.entity.enums.ImageSlot;

import java.time.LocalDateTime;

public record MediaFileResponse(Long id, ImageSlot slot, String url, String originalName, String contentType,
                                long sizeBytes, Integer width, Integer height, String altText, int sortOrder,
                                boolean active, LocalDateTime uploadedAt) {

    public static MediaFileResponse of(MediaFile m) {
        return new MediaFileResponse(m.getId(), m.getSlot(), m.getUrl(), m.getOriginalName(), m.getContentType(),
                m.getSizeBytes(), m.getWidth(), m.getHeight(), m.getAltText(), m.getSortOrder(), m.isActive(),
                m.getCreatedAt());
    }
}
