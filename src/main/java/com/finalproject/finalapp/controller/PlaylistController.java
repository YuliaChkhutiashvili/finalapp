package com.finalproject.finalapp.controller;

import com.finalproject.finalapp.dto.playlist.PlaylistRequest;
import com.finalproject.finalapp.dto.playlist.PlaylistResponse;

import com.finalproject.finalapp.service.PlaylistService;
import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.media.Content;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер для управления плейлистами: создание, просмотр, обновление
 * и добавление/удаление песен.
 */
@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
@Tag(name = "Playlists", description = "Эндпоинты управления плейлистами: создание, управление плейлистами и добавление/удаление песен")
@SecurityRequirement(name = "bearerAuth")
public class PlaylistController {

    private final PlaylistService playlistService;

    // --- Создание и Получение Плейлистов ---

    @Operation(
            summary = "Создать новый плейлист",
            description = "Создание нового личного плейлиста для аутентифицированного пользователя"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Плейлист успешно создан",
                    content = @Content(schema = @Schema(implementation = PlaylistResponse.class))
            )
    })
    @PostMapping
    public ResponseEntity<PlaylistResponse> createPlaylist(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Детали плейлиста",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = PlaylistRequest.class),