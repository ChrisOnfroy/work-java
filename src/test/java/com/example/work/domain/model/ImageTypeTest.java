package com.example.work.domain.model;

import com.example.work.domain.exception.InvalidImageException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImageTypeTest {

    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0};
    private static final byte[] WEBP = {'R', 'I', 'F', 'F', 1, 2, 3, 4, 'W', 'E', 'B', 'P', 0};

    @Test
    void detectsAllowedFormats() {
        assertThat(ImageType.detect(JPEG)).isEqualTo(ImageType.JPEG);
        assertThat(ImageType.detect(PNG)).isEqualTo(ImageType.PNG);
        assertThat(ImageType.detect(WEBP)).isEqualTo(ImageType.WEBP);
    }

    @Test
    void rejectsOtherFormats() {
        byte[] gif = "GIF89a....".getBytes();
        byte[] riffButNotWebp = {'R', 'I', 'F', 'F', 1, 2, 3, 4, 'W', 'A', 'V', 'E'};

        assertThatThrownBy(() -> ImageType.detect(gif)).isInstanceOf(InvalidImageException.class);
        assertThatThrownBy(() -> ImageType.detect(riffButNotWebp)).isInstanceOf(InvalidImageException.class);
        assertThatThrownBy(() -> ImageType.detect("texto".getBytes())).isInstanceOf(InvalidImageException.class);
    }

    @Test
    void rejectsEmptyContent() {
        assertThatThrownBy(() -> ImageType.detect(new byte[0])).isInstanceOf(InvalidImageException.class);
        assertThatThrownBy(() -> ImageType.detect(null)).isInstanceOf(InvalidImageException.class);
    }

    @Test
    void acceptsExactlyFiveMegabytesAndRejectsMore() {
        byte[] exact = new byte[(int) ImageType.MAX_SIZE_BYTES];
        System.arraycopy(PNG, 0, exact, 0, PNG.length);
        byte[] tooBig = new byte[(int) ImageType.MAX_SIZE_BYTES + 1];
        System.arraycopy(PNG, 0, tooBig, 0, PNG.length);

        assertThat(ImageType.detect(exact)).isEqualTo(ImageType.PNG);
        assertThatThrownBy(() -> ImageType.detect(tooBig))
                .isInstanceOf(InvalidImageException.class)
                .hasMessageContaining("5 MB");
    }
}
