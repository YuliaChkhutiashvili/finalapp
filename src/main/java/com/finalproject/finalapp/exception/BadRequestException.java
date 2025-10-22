package com.finalproject.finalapp.exception;

/**
 * Исключение, выбрасываемое при неверных запросах клиента (например, неверные входные данные,
 * дублирование ресурсов и т.д.), которое соответствует HTTP-статусу 400 Bad Request.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}