package com.finalproject.finalapp.controller;


import com.finalproject.finalapp.dto.music.MusicRequest;
import com.finalproject.finalapp.dto.music.MusicResponse;
import com.finalproject.finalapp.service.MusicService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер для управления музыкой: загрузка, поиск и управление треками.
 */
@RestController
@RequestMapping("/api/music")
@RequiredArgsConstructor
@Tag(name = "Music", description = "Эндпоинты управления музыкой: загрузка, поиск и управление музыкальными треками")
@SecurityRequirement(name = "bearerAuth")
public class MusicController {

    private final MusicService musicService;

    // --- Загрузка и Создание ---

    @Operation(
            summary = "Загрузить новую музыку",
            description = "Загрузка нового музыкального трека. Только роль ARTIST может загружать музыку. " +
                    "Опционально можно связать с альбомом."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Музыка успешно загружена",
                    content = @Content(schema = @Schema(implementation = MusicResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Только артисты могут загружать музыку"
            )
    })
    @PostMapping
    public ResponseEntity<MusicResponse> createMusic(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Детали музыки",
                    content = @Content(
                            schema = @Schema(implementation = MusicRequest.class),
                            examples = @ExampleObject(value = """
                                {
                                  "title": "Final Project Anthem",
                                  "albumId": 1,
                                  "genre": "POP",
                                  "durationSeconds": 240,
                                  "fileUrl": "https://storage.finalapp.com/music/anthem.mp3"
                                }
                                """)
                    )
            )
            @Valid @RequestBody MusicRequest request,
            // Получаем аутентифицированного пользователя
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetailsImpl userDetails) {

        // В реальном приложении здесь часто нужно проверить роль, но сервис может сделать это сам
        Long artistId = userDetails.getUser().getId();
        MusicResponse music = musicService.createMusic(request, artistId);
        return ResponseEntity.status(HttpStatus.CREATED).body(music);
    }

    // --- Поиск и Получение ---

    @Operation(
            summary = "Получить музыку по ID",
            description = "Получить детали музыки по ID. Записывает историю прослушивания, если пользователь аутентифицирован."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Музыка найдена",
                    content = @Content(schema = @Schema(implementation = MusicResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Музыка не найдена"
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<MusicResponse> getMusicById(
            @Parameter(description = "ID музыки", example = "1") @PathVariable Long id,
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetailsImpl userDetails) {
        // ID пользователя может быть null, если пользователь не аутентифицирован
        Long userId = userDetails != null ?