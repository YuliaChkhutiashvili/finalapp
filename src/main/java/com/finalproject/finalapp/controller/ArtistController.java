package com.finalproject.finalapp.controller;


import com.finalproject.finalapp.service.AlbumService;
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
 * Контроллер для управления альбомами артистов.
 * Эндпоинты размещены по пути /api/albums, но управляются в основном артистами.
 */
@RestController
@RequestMapping("/api/albums")
@RequiredArgsConstructor
@Tag(name = "Albums (Artist Management)", description = "Эндпоинты управления альбомами: создание, обновление и просмотр")
@SecurityRequirement(name = "bearerAuth")
public class ArtistController {

    private final AlbumService albumService;

    // -----------------------------------------------------------------------------------------------------------------

    ## Управление Альбомами (Только для Артистов)

    @Operation(
            summary = "Создать новый альбом",
            description = "Создание нового альбома. Только пользователи с ролью ARTIST могут создавать альбомы."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Альбом успешно создан",
                    content = @Content(
                            schema = @Schema(implementation = AlbumResponse.class),
                            examples = @ExampleObject(value = """
                                {
                                  "id": 1,
                                  "title": "Final Project Album",
                                  "artistName": "Gaga",
                                  "artistId": 1,
                                  "coverImageUrl": "https://storage.finalapp.com/covers/album1.jpg",
                                  "releaseDate": "2020-10-25"
                                }
                                """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Только артисты могут создавать альбомы",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"message\": \"Only artists can create albums\"}")
                    )
            )
    })
    @PostMapping
    public ResponseEntity<AlbumResponse> createAlbum(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Детали альбома",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = AlbumRequest.class),
                            examples = @ExampleObject(value = """
                                {
                                  "title": "Final Project Album",
                                  "coverImageUrl": "https://storage.finalapp.com/covers/album1.jpg",
                                  "releaseDate": "2013-08-18"
                                }
                                """)
                    )
            )
            @Valid @RequestBody AlbumRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetailsImpl userDetails) {

        AlbumResponse album = albumService.createAlbum(request, userDetails.getUser().getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(album);
    }

    @Operation(
            summary = "Обновить альбом",
            description = "Обновление деталей альбома. Обновлять может только артист, который создал альбом."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Альбом успешно обновлен"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Вы можете обновлять только свои альбомы"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<AlbumResponse> updateAlbum(
            @Parameter(description = "ID альбома", example = "1") @PathVariable Long id,
            @Valid @RequestBody AlbumRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetailsImpl userDetails) {

        AlbumResponse album = albumService.updateAlbum(id, request, userDetails.getUser().getId());
        return ResponseEntity.ok(album);
    }

    @Operation(
            summary = "Удалить альбом",
            description = "Мягкое удаление (soft delete) альбома. Удалять может только артист, который создал альбом."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Альбом успешно удален"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Вы можете удалять только свои альбомы"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteAlbum(
            @Parameter(description = "ID альбома", example = "1") @PathVariable Long id,
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetailsImpl userDetails) {

        albumService.deleteAlbum(id, userDetails.getUser().getId());
        return ResponseEntity.ok(new ApiResponse("Album deleted successfully"));
    }

    // -----------------------------------------------------------------------------------------------------------------

    ## Просмотр Альбомов (Доступно всем)

    @Operation(
            summary = "Получить альбом по ID",
            description = "Получение деталей альбома, включая все песни в нем"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Альбом найден",
                    content = @Content(schema = @Schema(implementation = AlbumResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Альбом не найден"
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<AlbumResponse> getAlbumById(
            @Parameter(description = "ID альбома", example = "1") @PathVariable Long id) {

        AlbumResponse album = albumService.getAlbumById(id);
        return ResponseEntity.ok(album);
    }

    @Operation(
            summary = "Получить все альбомы",
            description = "Получение постраничного списка всех альбомов"
    )
    @GetMapping
    public ResponseEntity<Page<AlbumResponse>> getAllAlbums(
            @Parameter(description = "Номер страницы (начинается с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20")
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<AlbumResponse> albums = albumService.getAllAlbums(pageable);
        return ResponseEntity.ok(albums);
    }

    @Operation(
            summary = "Получить альбомы по артисту",
            description = "Получение всех альбомов конкретного артиста"
    )
    @GetMapping("/artist/{artistId}")
    public ResponseEntity<Page<AlbumResponse>> getAlbumsByArtist(
            @Parameter(description = "ID артиста", example = "1") @PathVariable Long artistId,
            @Parameter(description = "Номер страницы (начинается с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20")
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<AlbumResponse> albums = albumService.getAlbumsByArtist(artistId, pageable);
        return ResponseEntity.ok(albums);
    }
}