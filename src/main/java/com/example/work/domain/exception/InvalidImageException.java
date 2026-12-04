package com.example.work.domain.exception;

/** La imagen está vacía, supera el tamaño permitido o no es JPG, PNG o WebP. */
public class InvalidImageException extends RuntimeException {

    public InvalidImageException(String message) {
        super(message);
    }
}
