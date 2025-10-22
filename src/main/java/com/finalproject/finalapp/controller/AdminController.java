package com.finalproject.finalapp.controller;


import com.finalproject.finalapp.dto.user.UpdateUserRequest;
import com.finalproject.finalapp.dto.user.UserResponse;
import com.finalproject.finalapp.service.AlbumService;
import com.finalproject.finalapp.service.MusicService;
import com.finalproject.finalapp.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер для управления административными функциями.
 * Доступен только пользователям с ролью 'ADMIN'.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Эндпоинты только для администраторов: управление пользователями, музыкой и альбомами в FinalApp")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final MusicService musicService;
    private final AlbumService albumService;

    public AdminController(UserService userService, MusicService musicService, AlbumService albumService) {
        this.userService = userService;
        this.musicService = musicService;
        this.albumService = albumService;
    }

    // --- Управление Пользователями ---

    @Operation(
            summary = "Получить всех пользователей",
            description = "Получить постраничный список всех пользователей (только ADMIN)"
    )
    @GetMapping("/users")
    public ResponseEntity<Page<UserResponse>> getAllUsers(
            @Parameter(description = "Номер страницы (начинается с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<UserResponse> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    @Operation(
            summary = "Получить пользователей по статусу",
            description = "Получить постраничный список пользователей, отфильтрованных по статусу (только ADMIN)"
    )
    @GetMapping("/users/status/{status}")
    public ResponseEntity<Page<UserResponse>> getUsersByStatus(
            @Parameter(description = "Статус пользователя", example = "ACTIVE") @PathVariable UserStatus status,
            @Parameter(description = "Номер страницы (начинается с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<UserResponse> users = userService.getUsersByStatus(status, pageable);
        return ResponseEntity.ok(users);
    }

    @Operation(
            summary = "Получить пользователей по роли",
            description = "Получить постраничный список пользователей, отфильтрованных по роли (только ADMIN)"
    )
    @GetMapping("/users/role/{role}")
    public ResponseEntity<Page<UserResponse>> getUsersByRole(
            @Parameter(description = "Роль пользователя", example = "ARTIST") @PathVariable UserRole role,
            @Parameter(description = "Номер страницы (начинается с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<UserResponse> users = userService.getUsersByRole(role, pageable);
        return ResponseEntity.ok(users);
    }

    @Operation(
            summary = "Получить пользователя по ID",
            description = "Получить детали пользователя по ID (только ADMIN)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Пользователь найден",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден"
            )
    })
    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @Parameter(description = "ID пользователя", example = "1") @PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @Operation(
            summary = "Обновить пользователя",
            description = "Обновить детали пользователя (только ADMIN)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Пользователь успешно обновлен"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Имя пользователя или email уже заняты"
            )
    })
    @PutMapping("/users/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "ID пользователя", example = "1") @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Детали обновления пользователя",
                    content = @Content(
                            schema = @Schema(implementation = UpdateUserRequest.class),
                            examples = @ExampleObject(value = """
                                {
                                  "username": "new_username_final",
                                  "email": "newemail_final@example.com",
                                  "firstName": "John",
                                  "lastName": "Doe"
                                }
                                """)
                    )
            )
            @Valid @RequestBody UpdateUserRequest request) {
        UserResponse user = userService.updateUser(id, request);
        return ResponseEntity.ok(user);
    }

    @Operation(
            summary = "Заблокировать пользователя",
            description = "Заблокировать учетную запись пользователя (только ADMIN)"
    )
    @PostMapping("/users/{id}/block")
    public ResponseEntity<ApiResponse> blockUser(
            @Parameter(description = "ID пользователя", example = "1") @PathVariable Long id) {
        userService.blockUser(id);
        return ResponseEntity.ok(new ApiResponse("Пользователь успешно заблокирован"));
    }

    @Operation(
            summary = "Разблокировать пользователя",
            description = "Разблокировать учетную запись пользователя (только ADMIN)"
    )
    @PostMapping("/users/{id}/unblock")
    public ResponseEntity<ApiResponse> unblockUser(
            @Parameter(description = "ID пользователя", example = "1") @PathVariable Long id) {
        userService.unblockUser(id);
        return ResponseEntity.ok(new ApiResponse("Пользователь успешно разблокирован"));
    }

    @Operation(
            summary = "Удалить пользователя",
            description = "Мягкое удаление пользователя (soft delete) (только ADMIN)"
    )
    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse> deleteUser(
            @Parameter(description = "ID пользователя", example = "1") @PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(new ApiResponse("Пользователь успешно удален"));
    }

    ---

    // --- Управление Музыкой ---

    @Operation(
            summary = "Удалить музыку (админ)",
            description = "Администратор может удалить любой музыкальный трек (только ADMIN)"
    )
    @DeleteMapping("/music/{id}")
    public ResponseEntity<ApiResponse> deleteMusic(
            @Parameter(description = "ID музыки", example = "1") @PathVariable Long id) {
        musicService.deleteMusicByAdmin(id);
        return ResponseEntity.ok(new ApiResponse("Музыка успешно удалена"));
    }

    ---

    // --- Управление Альбомами ---

    @Operation(
            summary = "Удалить альбом (админ)",
            description = "Администратор может удалить любой альбом (только ADMIN)"
    )
    @DeleteMapping("/albums/{id}")
    public ResponseEntity<ApiResponse> deleteAlbum(
            @Parameter(description = "ID альбома", example = "1") @PathVariable Long id) {
        albumService.deleteAlbumByAdmin(id);
        return ResponseEntity.ok(new ApiResponse("Альбом успешно удален"));
    }
}