package com.finalproject.finalapp.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Стандартизированный DTO для отправки информации об ошибке клиенту.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error; // Название типа ошибки (например, "Bad Request", "Not Found")
    private String message; // Сообщение, понятное пользователю
    private String path; // Путь запроса, вызвавшего ошибку
}