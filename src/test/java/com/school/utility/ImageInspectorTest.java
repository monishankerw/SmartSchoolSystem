package com.school.utility;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class ImageInspectorTest {

    static byte[] image(String format, int w, int h) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB), format, out);
        return out.toByteArray();
    }

    @Test
    void detectsPngJpegGifWithDimensions() throws IOException {
        assertThat(ImageInspector.inspect(image("png", 1200, 675)))
                .isEqualTo(new ImageInspector.ImageInfo("image/png", 1200, 675));
        assertThat(ImageInspector.inspect(image("jpg", 640, 480)))
                .isEqualTo(new ImageInspector.ImageInfo("image/jpeg", 640, 480));
        assertThat(ImageInspector.inspect(image("gif", 50, 40)))
                .isEqualTo(new ImageInspector.ImageInfo("image/gif", 50, 40));
    }

    @Test
    void detectsBundledWebpBackground() throws IOException {
        try (InputStream in = getClass().getResourceAsStream("/static/images/campus-photo.webp")) {
            ImageInspector.ImageInfo info = ImageInspector.inspect(in.readAllBytes());
            assertThat(info.contentType()).isEqualTo("image/webp");
            assertThat(info.width()).isGreaterThan(1000);
            assertThat(info.height()).isGreaterThan(500);
        }
    }

    @Test
    void rejectsSvgHtmlAndRenamedFiles() {
        assertThat(ImageInspector.inspect("<svg xmlns=\"http://www.w3.org/2000/svg\"><script>alert(1)</script></svg>"
                .getBytes(StandardCharsets.UTF_8))).isNull();
        assertThat(ImageInspector.inspect("<html><body>not an image</body></html>".getBytes(StandardCharsets.UTF_8))).isNull();
        assertThat(ImageInspector.inspect(new byte[]{1, 2, 3})).isNull();
        assertThat(ImageInspector.inspect(null)).isNull();
    }
}
