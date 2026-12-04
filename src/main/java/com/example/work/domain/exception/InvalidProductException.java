package com.example.work.domain.exception;

/** Se viola una regla de negocio del producto (nombre, precio, stock...). */
public class InvalidProductException extends RuntimeException {

    public InvalidProductException(String message) {
        super(message);
    }
}
