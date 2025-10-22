package com.finalproject.finalapp.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер для аутентификации и регистрации пользователей.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Эндпоинты для аутентификации и регистрации пользователей в FinalApp")
public class AuthController {

    private final AuthService authService;

    @Operation(
            summary = "Регистрация нового пользователя",
            description = "Регистрация нового пользователя как LISTENER или ARTIST. Требуется подтверждение email. " +
                    "6-значный код подтверждения будет отправлен на указанный адрес email."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Регистрация прошла успешно",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = "{\"message\": \"Registration successful. Please verify your email.\"}")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверный ввод или пользователь уже существует",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"message\": \"Email already registered\"}")
                    )
            )
    })
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Детали регистрации пользователя",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = RegisterRequest.class),
                            examples = @ExampleObject(value = """
                                {
                                  "username": "final_user",
                                  "email": "user@finalapp.com",
                                  "password": "SecurePass123",
                                  "firstName": "User",
                                  "lastName": "Final",
                                  "role": "LISTENER"
                                }
                                """)
                    )
            )
            @Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse("Registration successful. Please verify your email."));
    }

    @Operation(
            summary = "Подтверждение email",
            description = "Подтверждение email пользователя с помощью 6-значного кода, отправленного на email. " +
                    "Срок действия кода истекает через 15 минут."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Email успешно подтвержден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = "{\"message\": \"Email verified successfully\"}")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверный или просроченный код подтверждения",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"message\": \"Invalid verification code\"}")
                    )
            )
    })
    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse> verifyEmail(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Детали подтверждения email",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = VerifyEmailRequest.class),
                            examples = @ExampleObject(value = """
                                {
                                  "email": "user@finalapp.com",
                                  "verificationCode": "123456"
                                }
                                """)
                    )
            )
            @Valid @RequestBody VerifyEmailRequest request) {
        authService.verifyEmail(request.getEmail(), request.getVerificationCode());
        return ResponseEntity.ok(new ApiResponse("Email verified successfully"));
    }

    @Operation(
            summary = "Вход (Login)",
            description = "Аутентификация пользователя и получение JWT-токена. Учетная запись должна быть подтверждена и активна."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Вход успешен",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponse.class),
                            examples = @ExampleObject(value = """
                                {
                                  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                                  "userId": 1,
                                  "username": "final_user",
                                  "role": "LISTENER"
                                }
                                """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные учетные данные или учетная запись не подтверждена",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"message\": \"Please verify your email first\"}")
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Учетная запись заблокирована",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"message\": \"Your account has been blocked\"}")
                    )
            )
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Учетные данные пользователя для входа",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = LoginRequest.class),
                            examples = @ExampleObject(value = """
                                {
                                  "email": "user@finalapp.com",
                                  "password": "SecurePass123"
                                }
                                """)
                    )
            )
            @Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}