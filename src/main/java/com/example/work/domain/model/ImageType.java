package com.example.work.domain.model;

import com.example.work.domain.exception.InvalidImageException;

/**
 * Formatos de imagen permitidos (JPG, PNG y WebP) y regla de tamaño máximo.
 *
 * <p>El formato se detecta por los primeros bytes del archivo (firma o "magic number") y no por el
 * nombre ni por el Content-Type que declara el cliente, que son fáciles de falsificar.
 */
public enum ImageType {
    JPEG("image/jpeg", "jpg"),
    PNG("image/png", "png"),
    WEBP("image/webp", "webp");

    public static final long MAX_SIZE_BYTES = 5L * 1024 * 1024;

    private final String contentType;
    private final String extension;

    ImageType(String contentType, String extension) {
        this.contentType = contentType;
        this.extension = extension;
    }

    public String contentType() {
        return contentType;
    }

    public String extension() {
        return extension;
    }

    /** Valida tamaño y formato del contenido y devuelve el tipo detectado. */
    public static ImageType detect(byte[] content) {
        if (content == null || content.length == 0) {
            throw new InvalidImageException("La imagen está vacía");
        }
        if (content.length > MAX_SIZE_BYTES) {
            throw new InvalidImageException("La imagen supera el tamaño máximo permitido de 5 MB");
        }
        if (startsWith(content, 0, 0xFF, 0xD8, 0xFF)) {
            return JPEG;
        }
        if (startsWith(content, 0, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A)) {
            return PNG;
        }
        if (startsWith(content, 0, 'R', 'I', 'F', 'F') && startsWith(content, 8, 'W', 'E', 'B', 'P')) {
            return WEBP;
        }
        throw new InvalidImageException("Formato no permitido: solo se aceptan imágenes JPG, PNG o WebP");
    }

    private static boolean startsWith(byte[] content, int offset, int... signature) {
        if (content.length < offset + signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((content[offset + i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }
}
