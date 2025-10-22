package com.finalproject.finalapp.service;


import com.finalproject.finalapp.dto.MusicRequest;
import com.finalproject.finalapp.dto.MusicResponse;
import com.finalproject.finalapp.model.UserRole;
import com.finalproject.finalapp.repository.AlbumRepository;

import com.finalproject.finalapp.repository.MusicRepository;
import com.finalproject.finalapp.repository.UserRepository;
import com.github.dockerjava.api.exception.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.User;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MusicServiceTest {

    @Mock
    private MusicRepository musicRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AlbumRepository albumRepository;

    @Mock
    private ListeningHistoryRepository listeningHistoryRepository;

    @InjectMocks
    private MusicService musicService;

    private User artist;
    private User listener;
    private com.finalproject.finalapp.model.entity.Music music;
    private MusicRequest musicRequest;

    @BeforeEach
    void setUp() {
        // Инициализация пользователей
        artist = User.builder()
                .id(1L)
                .username("artist")
                .role(UserRole.ARTIST)
                .isDeleted(false)
                .build();

        listener = User.builder()
                .id(2L)
                .username("listener")
                .role(UserRole.LISTENER)
                .isDeleted(false)
                .build();

        // Инициализация сущности Music
        music = com.finalproject.finalapp.model.entity.Music.builder()
                .id(1L)
                .title("Test Song")
                .artist(artist)
                .durationSeconds(240)
                .fileUrl("http://example.com/song.mp3")
                .isDeleted(false)
                .build();

        // Инициализация DTO запроса
        musicRequest = new MusicRequest();
        musicRequest.setTitle("New Song");
        musicRequest.setGenre(Genre.POP);
        musicRequest.setDurationSeconds(200);
        musicRequest.setFileUrl("http://example.com/new.mp3");
    }

    // ------------------- Тесты для createMusic -------------------

    @Test
    void testCreateMusic_Success() {
        // Условия
        when(userRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(artist));
        when(musicRepository.save(any(com.finalproject.finalapp.model.entity.Music.class))).thenReturn(music);

        // Вызов
        MusicResponse response = musicService.createMusic(musicRequest, 1L);

        // Проверки
        assertNotNull(response);
        assertEquals("Test Song", response.getTitle()); // title должен быть из music (мокнутый save)
        verify(musicRepository, times(1)).save(any(com.finalproject.finalapp.model.entity.Music.class));
    }

    @Test
    void testCreateMusic_NonArtistUser_ThrowsUnauthorizedException() {
        // Условия
        when(userRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(listener));

        // Проверки
        assertThrows(UnauthorizedException.class, () ->
                musicService.createMusic(musicRequest, 2L));
        verify(musicRepository, never()).save(any(com.finalproject.finalapp.model.entity.Music.class));
    }

    @Test
    void testCreateMusic_ArtistNotFound_ThrowsResourceNotFoundException() {
        // Условия
        when(userRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.empty());

        // Проверки
        assertThrows(ResourceNotFoundException.class, () ->
                musicService.createMusic(musicRequest, 999L));
        verify(musicRepository, never()).save(any(com.finalproject.finalapp.model.entity.Music.class));
    }

    // ------------------- Тесты для searchMusic -------------------

    @Test
    void testSearchMusic_ByTitle_Success() {
        // Условия
        Page<com.finalproject.finalapp.model.entity.Music> musicPage = new PageImpl<>(Arrays.asList(music));
        when(musicRepository.searchMusic(anyString(), any(Pageable.class))).thenReturn(musicPage);

        // Вызов
        Page<MusicResponse> results = musicService.searchMusic("Test", PageRequest.of(0, 20));

        // Проверки
        assertNotNull(results);
        assertEquals(1, results.getTotalElements());
        assertEquals("Test Song", results.getContent().get(0).getTitle());
        verify(musicRepository, times(1)).searchMusic(anyString(), any(Pageable.class));
    }

    // ------------------- Тесты для getMusicById -------------------

    @Test
    void testGetMusicById_RecordsListeningHistory_Success() {
        // Условия
        when(musicRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(music));
        when(userRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(listener));
        // Мок для save не важен, но показывает, что метод был вызван
        when(listeningHistoryRepository.save(any())).thenReturn(null);

        // Вызов
        MusicResponse response = musicService.getMusicById(1L, 2L);

        // Проверки
        assertNotNull(response);
        assertEquals("Test Song", response.getTitle());
        // Проверяем, что история прослушивания была сохранена
        verify(listeningHistoryRepository, times(1)).save(any());
    }

    @Test
    void testGetMusicById_UserNotAuthenticated_NoHistorySaved() {
        // Условия
        when(musicRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(music));

        // Вызов с userId = null
        MusicResponse response = musicService.getMusicById(1L, null);

        // Проверки
        assertNotNull(response);
        // Проверяем, что save не был вызван, так как userId = null
        verify(listeningHistoryRepository, never()).save(any());
    }

    // ------------------- Тесты для updateMusic -------------------

    @Test
    void testUpdateMusic_Success() {
        // Условия
        when(musicRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(music));
        when(musicRepository.save(any(com.finalproject.finalapp.model.entity.Music.class))).thenReturn(music);

        // Вызов
        MusicResponse response = musicService.updateMusic(1L, musicRequest, 1L); // 1L - ID артиста

        // Проверки
        assertNotNull(response);
        // Проверяем, что save был вызван
        verify(musicRepository, times(1)).save(any(com.finalproject.finalapp.model.entity.Music.class));
    }

    @Test
    void testUpdateMusic_UnauthorizedUser_ThrowsUnauthorizedException() {
        // Условия
        when(musicRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(music));

        // Проверки: попытка обновить от имени другого пользователя (999L)
        assertThrows(UnauthorizedException.class, () ->
                musicService.updateMusic(1L, musicRequest, 999L));
        verify(musicRepository, never()).save(any(com.finalproject.finalapp.model.entity.Music.class));
    }

    // ------------------- Тесты для deleteMusic -------------------

    @Test
    void testDeleteMusic_Success() {
        // Условия
        when(musicRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(music));
        when(musicRepository.save(any(com.finalproject.finalapp.model.entity.Music.class))).thenReturn(music);

        // Вызов
        musicService.deleteMusic(1L, 1L); // 1L - ID артиста

        // Проверки
        verify(musicRepository, times(1)).save(any(com.finalproject.finalapp.model.entity.Music.class));
        assertTrue(music.getIsDeleted()); // Проверяем, что флаг мягкого удаления установлен
    }

    @Test
    void testDeleteMusic_UnauthorizedUser_ThrowsUnauthorizedException() {
        // Условия
        when(musicRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(music));

        // Проверки: попытка удалить от имени другого пользователя (999L)
        assertThrows(UnauthorizedException.class, () ->
                musicService.deleteMusic(1L, 999L));
        verify(musicRepository, never()).save(any(com.finalproject.finalapp.model.entity.Music.class));
    }
}