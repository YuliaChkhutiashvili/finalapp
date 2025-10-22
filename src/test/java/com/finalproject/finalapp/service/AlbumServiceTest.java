package com.finalproject.finalapp.service;


import com.finalproject.finalapp.repository.AlbumRepository;
import com.finalproject.finalapp.repository.MusicRepository;
import com.finalproject.finalapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

// Расширяем с MockitoExtension для инициализации моков
@ExtendWith(MockitoExtension.class)
class AlbumServiceTest {

    @Mock
    private AlbumRepository albumRepository;

    @Mock
    private MusicRepository musicRepository;

    @Mock
    private UserRepository userRepository;

    // Внедряем моки в тестируемый сервис
    @InjectMocks
    private AlbumService albumService;

    private User artist;
    private User listener;
    private Album album;
    private AlbumRequest albumRequest;

    @BeforeEach
    void setUp() {
        // Инициализация пользователя-артиста
        artist = User.builder()
                .id(1L)
                .username("artist")
                .role(UserRole.ARTIST)
                .build();

        // Инициализация пользователя-слушателя
        listener = User.builder()
                .id(2L)
                .username("listener")
                .role(UserRole.LISTENER)
                .build();

        // Инициализация сущности альбома
        album = Album.builder()
                .id(1L)
                .title("Test Album")
                .artist(artist)
                .releaseDate(LocalDate.now())
                .isDeleted(false)
                .build();

        // Инициализация DTO запроса
        albumRequest = new AlbumRequest();
        albumRequest.setTitle("New Album");
        albumRequest.setReleaseDate(LocalDate.now());
    }

    // ------------------- Тесты для createAlbum -------------------

    @Test
    void testCreateAlbum_Success() {
        // Условия
        when(userRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(artist));
        when(albumRepository.save(any(Album.class))).thenReturn(album);

        // Вызов
        AlbumResponse response = albumService.createAlbum(albumRequest, 1L);

        // Проверки
        assertNotNull(response);
        assertEquals(album.getTitle(), response.getTitle());
        verify(albumRepository, times(1)).save(any(Album.class));
    }

    @Test
    void testCreateAlbum_NonArtistUser_ThrowsUnauthorizedException() {
        // Условия
        when(userRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(listener));

        // Проверки: должен выбросить UnauthorizedException
        assertThrows(UnauthorizedException.class, () ->
                albumService.createAlbum(albumRequest, 2L));
        verify(albumRepository, never()).save(any(Album.class));
    }

    @Test
    void testCreateAlbum_ArtistNotFound_ThrowsResourceNotFoundException() {
        // Условия
        when(userRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.empty());

        // Проверки: должен выбросить ResourceNotFoundException
        assertThrows(ResourceNotFoundException.class, () ->
                albumService.createAlbum(albumRequest, 999L));
        verify(albumRepository, never()).save(any(Album.class));
    }

    // ------------------- Тесты для getAlbumById -------------------

    @Test
    void testGetAlbumById_Success() {
        // Условия
        when(albumRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(album));
        when(musicRepository.findByAlbumAndIsDeletedFalse(any())).thenReturn(Collections.emptyList());

        // Вызов
        AlbumResponse response = albumService.getAlbumById(1L);

        // Проверки
        assertNotNull(response);
        assertEquals("Test Album", response.getTitle());
        assertTrue(response.getSongs().isEmpty());
    }

    @Test
    void testGetAlbumById_NotFound_ThrowsResourceNotFoundException() {
        // Условия
        when(albumRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.empty());

        // Проверки: должен выбросить ResourceNotFoundException
        assertThrows(ResourceNotFoundException.class, () ->
                albumService.getAlbumById(999L));
        verify(musicRepository, never()).findByAlbumAndIsDeletedFalse(any());
    }

    // ------------------- Тесты для updateAlbum -------------------

    @Test
    void testUpdateAlbum_Success() {
        // Условия
        when(albumRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(album));
        when(albumRepository.save(any(Album.class))).thenReturn(album);

        // Вызов
        AlbumResponse response = albumService.updateAlbum(1L, albumRequest, 1L); // 1L - ID артиста

        // Проверки
        assertNotNull(response);
        assertEquals(albumRequest.getTitle(), album.getTitle());
        verify(albumRepository, times(1)).save(any(Album.class));
    }

    @Test
    void testUpdateAlbum_UnauthorizedUser_ThrowsUnauthorizedException() {
        // Условия
        when(albumRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(album));

        // Проверки: попытка обновить от имени другого пользователя (999L)
        assertThrows(UnauthorizedException.class, () ->
                albumService.updateAlbum(1L, albumRequest, 999L));
        verify(albumRepository, never()).save(any(Album.class));
    }

    // ------------------- Тесты для deleteAlbum -------------------

    @Test
    void testDeleteAlbum_Success() {
        // Условия
        when(albumRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(album));
        when(albumRepository.save(any(Album.class))).thenReturn(album);

        // Вызов
        albumService.deleteAlbum(1L, 1L); // 1L - ID артиста

        // Проверки
        verify(albumRepository, times(1)).save(any(Album.class));
        assertTrue(album.getIsDeleted()); // Проверяем, что флаг мягкого удаления установлен
    }

    @Test
    void testDeleteAlbum_UnauthorizedUser_ThrowsUnauthorizedException() {
        // Условия
        when(albumRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(album));

        // Проверки: попытка удалить от имени другого пользователя (999L)
        assertThrows(UnauthorizedException.class, () ->
                albumService.deleteAlbum(1L, 999L));
        verify(albumRepository, never()).save(any(Album.class));
    }
}