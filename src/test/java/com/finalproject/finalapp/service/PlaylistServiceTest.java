package com.finalproject.finalapp.service;


import com.finalproject.finalapp.dto.PlaylistRequest;
import com.finalproject.finalapp.exception.BadRequestException;

import com.finalproject.finalapp.model.Playlist;
import com.finalproject.finalapp.model.UserRole;
import com.finalproject.finalapp.model.entity.Music; // Исправлен неверный импорт

import com.finalproject.finalapp.repository.MusicRepository;
import com.finalproject.finalapp.repository.PlaylistMusicRepository;
import com.finalproject.finalapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaylistServiceTest {

    @Mock
    private PlaylistRepository playlistRepository;

    @Mock
    private PlaylistMusicRepository playlistMusicRepository;

    @Mock
    private MusicRepository musicRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PlaylistService playlistService;

    private User user;
    private Playlist playlist;
    private Music music;
    private PlaylistRequest playlistRequest;

    @BeforeEach
    void setUp() {
        // 1. Инициализация пользователя
        user = User.builder()
                .id(1L)
                .username("testuser")
                .role(UserRole.LISTENER)
                .isDeleted(false)
                .build();

        // 2. Инициализация плейлиста
        playlist = Playlist.builder()
                .id(1L)
                .name("My Playlist")
                .owner(user)
                .isSystemGenerated(false)
                .isDeleted(false)
                .build();

        // 3. Инициализация музыки
        music = Music.builder()
                .id(1L)
                .title("Test Song")
                .isDeleted(false)
                .build();

        // 4. Инициализация DTO запроса
        playlistRequest = new PlaylistRequest();
        playlistRequest.setName("New Playlist");
        playlistRequest.setDescription("Description");
    }

    // ------------------- Тесты для createPlaylist -------------------

    @Test
    void testCreatePlaylist_Success() {
        // Условия
        when(userRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(user));
        when(playlistRepository.save(any(Playlist.class))).thenReturn(playlist);
        // Мокируем, что песен 0, чтобы избежать NPE при маппинге в Response
        when(playlistMusicRepository.countByPlaylist(any())).thenReturn(0L);

        // Вызов
        PlaylistResponse response = playlistService.createPlaylist(playlistRequest, 1L);

        // Проверки
        assertNotNull(response);
        assertEquals(playlist.getName(), response.getName());
        verify(playlistRepository, times(1)).save(any(Playlist.class));
    }

    // ------------------- Тесты для addSongToPlaylist -------------------

    @Test
    void testAddSongToPlaylist_Success() {
        // Условия
        when(playlistRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(playlist));
        when(musicRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(music));
        when(playlistMusicRepository.existsByPlaylistAndMusic(any(), any())).thenReturn(false);
        // Мокируем, что максимальная позиция 5, новая должна быть 6
        when(playlistMusicRepository.findMaxPositionByPlaylist(any())).thenReturn(Optional.of(5));
        when(playlistMusicRepository.save(any(PlaylistMusic.class))).thenReturn(null);

        // Вызов
        playlistService.addSongToPlaylist(1L, 1L, 1L);

        // Проверки: Захватываем аргумент, чтобы проверить позицию
        ArgumentCaptor<PlaylistMusic> playlistMusicCaptor = ArgumentCaptor.forClass(PlaylistMusic.class);
        verify(playlistMusicRepository, times(1)).save(playlistMusicCaptor.capture());

        PlaylistMusic savedPlaylistMusic = playlistMusicCaptor.getValue();
        assertEquals(6, savedPlaylistMusic.getPosition()); // Проверяем, что позиция 5 + 1 = 6
    }

    @Test
    void testAddSongToPlaylist_AlreadyExists_ThrowsBadRequestException() {
        // Условия
        when(playlistRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(playlist));
        when(musicRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(music));
        // Мокируем, что песня уже есть
        when(playlistMusicRepository.existsByPlaylistAndMusic(any(), any())).thenReturn(true);

        // Проверки
        assertThrows(BadRequestException.class, () ->
                playlistService.addSongToPlaylist(1L, 1L, 1L));
        verify(playlistMusicRepository, never()).save(any(PlaylistMusic.class));
    }

    @Test
    void testAddSongToPlaylist_UnauthorizedUser_ThrowsUnauthorizedException() {
        // Условия
        when(playlistRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(playlist));

        // Проверки
        assertThrows(UnauthorizedException.class, () ->
                playlistService.addSongToPlaylist(1L, 1L, 999L));
        verify(playlistMusicRepository, never()).save(any(PlaylistMusic.class));
    }

    @Test
    void testAddSongToPlaylist_SystemGeneratedPlaylist_ThrowsUnauthorizedException() {
        // Условия
        playlist.setIsSystemGenerated(true);
        when(playlistRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(playlist));

        // Проверки
        assertThrows(UnauthorizedException.class, () ->
                playlistService.addSongToPlaylist(1L, 1L, 1L));
        verify(playlistMusicRepository, never()).save(any(PlaylistMusic.class));
    }

    // ------------------- Тесты для updatePlaylist -------------------

    @Test
    void testUpdatePlaylist_UnauthorizedUser_ThrowsUnauthorizedException() {
        // Условия
        when(playlistRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(playlist));

        // Проверки
        assertThrows(UnauthorizedException.class, () ->
                playlistService.updatePlaylist(1L, playlistRequest, 999L));
    }

    @Test
    void testUpdatePlaylist_SystemGenerated_ThrowsUnauthorizedException() {
        // Условия
        playlist.setIsSystemGenerated(true);
        when(playlistRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(playlist));

        // Проверки
        assertThrows(UnauthorizedException.class, () ->
                playlistService.updatePlaylist(1L, playlistRequest, 1L));
    }

    @Test
    void testUpdatePlaylist_Success() {
        // Условия
        when(playlistRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(playlist));
        when(playlistRepository.save(any(Playlist.class))).thenReturn(playlist);
        when(playlistMusicRepository.countByPlaylist(any())).thenReturn(0L);

        // Вызов
        PlaylistResponse response = playlistService.updatePlaylist(1L, playlistRequest, 1L);

        // Проверки
        assertNotNull(response);
        assertEquals(playlistRequest.getName(), playlist.getName());
        verify(playlistRepository, times(1)).save(any(Playlist.class));
    }

    // ------------------- Тесты для deletePlaylist -------------------

    @Test
    void testDeletePlaylist_Success() {
        // Условия
        when(playlistRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(playlist));
        when(playlistRepository.save(any(Playlist.class))).thenReturn(playlist);

        // Вызов
        playlistService.deletePlaylist(1L, 1L);

        // Проверки
        verify(playlistRepository, times(1)).save(any(Playlist.class));
        assertTrue(playlist.getIsDeleted());
    }

    @Test
    void testDeletePlaylist_UnauthorizedUser_ThrowsUnauthorizedException() {
        // Условия
        when(playlistRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(playlist));

        // Проверки
        assertThrows(UnauthorizedException.class, () ->
                playlistService.deletePlaylist(1L, 999L));
        verify(playlistRepository, never()).save(any(Playlist.class));
    }

    @Test
    void testDeletePlaylist_SystemGenerated_ThrowsUnauthorizedException() {
        // Условия
        playlist.setIsSystemGenerated(true);
        when(playlistRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(playlist));

        // Проверки
        assertThrows(UnauthorizedException.class, () ->
                playlistService.deletePlaylist(1L, 1L));
        verify(playlistRepository, never()).save(any(Playlist.class));
    }

    // ------------------- Тесты для removeSongFromPlaylist -------------------

    @Test
    void testRemoveSongFromPlaylist_Success() {
        // Условия
        when(playlistRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(playlist));
        when(musicRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(music));
        doNothing().when(playlistMusicRepository).deleteByPlaylistAndMusic(any(), any());

        // Вызов
        playlistService.removeSongFromPlaylist(1L, 1L, 1L);

        // Проверки
        verify(playlistMusicRepository, times(1)).deleteByPlaylistAndMusic(any(), any());
    }

    @Test
    void testRemoveSongFromPlaylist_UnauthorizedUser_ThrowsUnauthorizedException() {
        // Условия
        when(playlistRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(playlist));

        // Проверки
        assertThrows(UnauthorizedException.class, () ->
                playlistService.removeSongFromPlaylist(1L, 1L, 999L));
        verify(playlistMusicRepository, never()).deleteByPlaylistAndMusic(any(), any());
    }

    @Test
    void testRemoveSongFromPlaylist_SystemGeneratedPlaylist_ThrowsUnauthorizedException() {
        // Условия
        playlist.setIsSystemGenerated(true);
        when(playlistRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(playlist));

        // Проверки
        assertThrows(UnauthorizedException.class, () ->
                playlistService.removeSongFromPlaylist(1L, 1L, 1L));
        verify(playlistMusicRepository, never()).deleteByPlaylistAndMusic(any(), any());
    }
}