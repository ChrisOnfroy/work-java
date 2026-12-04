package com.example.work.domain.exception;

/** Falla técnica al leer, guardar o borrar una imagen en el almacenamiento. */
public class ImageStorageException extends RuntimeException {

    public ImageStorageException(String message) {
        super(message);
    }

    public ImageStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
