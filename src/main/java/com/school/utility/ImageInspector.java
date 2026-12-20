package com.school.utility;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Iterator;

/**
 * Identifies an uploaded image from its leading bytes ("magic numbers") and reads its dimensions from the header
 * without decoding the pixels. Only PNG, JPEG, WebP and GIF are accepted; SVG and anything else is rejected because
 * SVG can carry scripts.
 */
public final class ImageInspector {

    private ImageInspector() {
    }

    /** Detected type and size; width/height may be null when the header cannot be read. */
    public record ImageInfo(String contentType, Integer width, Integer height) {
    }

    /** @return the detected image, or null when the bytes are not a supported image */
    public static ImageInfo inspect(byte[] b) {
        if (b == null || b.length < 16) {
            return null;
        }
        if (u(b, 0) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G' && u(b, 4) == 0x0D && u(b, 5) == 0x0A
                && u(b, 6) == 0x1A && u(b, 7) == 0x0A) {
            return b.length >= 24 ? new ImageInfo("image/png", be32(b, 16), be32(b, 20)) : new ImageInfo("image/png", null, null);
        }
        if (u(b, 0) == 0xFF && u(b, 1) == 0xD8 && u(b, 2) == 0xFF) {
            int[] dims = jpegDimensions(b);
            return new ImageInfo("image/jpeg", dims == null ? null : dims[0], dims == null ? null : dims[1]);
        }
        if (b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8' && (b[4] == '7' || b[4] == '9') && b[5] == 'a') {
            return new ImageInfo("image/gif", le16(b, 6), le16(b, 8));
        }
        if (b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F' && b[8] == 'W' && b[9] == 'E' && b[10] == 'B'
                && b[11] == 'P' && b.length >= 30) {
            return webp(b);
        }
        return null;
    }

    private static ImageInfo webp(byte[] b) {
        String chunk = new String(b, 12, 4, java.nio.charset.StandardCharsets.US_ASCII);
        Integer w = null;
        Integer h = null;
        switch (chunk) {
            case "VP8X" -> {
                w = 1 + (u(b, 24) | u(b, 25) << 8 | u(b, 26) << 16);
                h = 1 + (u(b, 27) | u(b, 28) << 8 | u(b, 29) << 16);
            }
            case "VP8 " -> {
                w = le16(b, 26) & 0x3FFF;
                h = le16(b, 28) & 0x3FFF;
            }
            case "VP8L" -> {
                int bits = u(b, 21) | u(b, 22) << 8 | u(b, 23) << 16 | u(b, 24) << 24;
                w = 1 + (bits & 0x3FFF);
                h = 1 + ((bits >> 14) & 0x3FFF);
            }
            default -> {
                return null;
            }
        }
        return new ImageInfo("image/webp", w, h);
    }

    private static int[] jpegDimensions(byte[] b) {
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(b))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
            if (!readers.hasNext()) {
                return null;
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(in, true, true);
                return new int[]{reader.getWidth(0), reader.getHeight(0)};
            } finally {
                reader.dispose();
            }
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static int u(byte[] b, int i) {
        return b[i] & 0xFF;
    }

    private static int le16(byte[] b, int i) {
        return u(b, i) | u(b, i + 1) << 8;
    }

    private static int be32(byte[] b, int i) {
        return u(b, i) << 24 | u(b, i + 1) << 16 | u(b, i + 2) << 8 | u(b, i + 3);
    }
}
