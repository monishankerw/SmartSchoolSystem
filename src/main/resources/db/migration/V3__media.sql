-- Uploaded images (backgrounds, logo, favicon, placeholders, student photos).
-- Metadata and binary content are split so listing images never loads the bytes.
CREATE TABLE media_files (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    public_key     VARCHAR(36)  NOT NULL,
    slot           VARCHAR(30)  NOT NULL,
    original_name  VARCHAR(255) NOT NULL,
    content_type   VARCHAR(50)  NOT NULL,
    size_bytes     BIGINT       NOT NULL,
    sha256         VARCHAR(64)  NOT NULL,
    width          INT,
    height         INT,
    alt_text       VARCHAR(150),
    sort_order     INT          NOT NULL DEFAULT 0,
    active         BOOLEAN      NOT NULL DEFAULT TRUE,
    uploaded_by    BIGINT,
    created_at     DATETIME(6)  NOT NULL,
    updated_at     DATETIME(6),
    version        BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_media_public_key UNIQUE (public_key),
    CONSTRAINT fk_media_user FOREIGN KEY (uploaded_by) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_media_size CHECK (size_bytes > 0)
);
CREATE INDEX idx_media_slot ON media_files (slot, active, sort_order);

CREATE TABLE media_contents (
    media_id  BIGINT   NOT NULL PRIMARY KEY,
    content   LONGBLOB NOT NULL,
    CONSTRAINT fk_media_content FOREIGN KEY (media_id) REFERENCES media_files (id) ON DELETE CASCADE
);

-- Seconds between automatic background changes (0 = no rotation).
ALTER TABLE schools ADD COLUMN background_rotation_seconds INT NOT NULL DEFAULT 8;
