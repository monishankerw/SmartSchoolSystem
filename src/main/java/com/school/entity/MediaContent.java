package com.school.entity;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

/** Binary content of a {@link MediaFile}; shares its id. Loaded only when the image is served. */
@Entity
@Table(name = "media_contents")
public class MediaContent {

    @Id
    @Column(name = "media_id")
    private Long mediaId;

    /**
     * The length makes Hibernate's MySQL dialect expect LONGBLOB (as created by V3__media.sql). Without it a
     * {@code @Lob byte[]} defaults to TINYBLOB (255 bytes) and schema validation fails on MySQL.
     */
    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(nullable = false, length = Integer.MAX_VALUE)
    private byte[] content;

    public MediaContent() {
    }

    public MediaContent(Long mediaId, byte[] content) {
        this.mediaId = mediaId;
        this.content = content;
    }

    public Long getMediaId() {
        return mediaId;
    }

    public byte[] getContent() {
        return content;
    }
}
