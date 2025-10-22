package com.finalproject.finalapp.service;


import com.finalproject.finalapp.model.entity.Music; // Исправлен неверный импорт

import com.finalproject.finalapp.repository.AlbumRepository;
import com.finalproject.finalapp.repository.MusicRepository;
import com.finalproject.finalapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис для управления музыкальными треками. Обеспечивает бизнес-логику для загрузки,
 * просмотра, поиска, обновления и удаления музыки.
 */
@Service
@RequiredArgsConstructor
public class MusicService {

    private final MusicRepository musicRepository;
    private final UserRepository userRepository;
    private final AlbumRepository albumRepository;
    private final ListeningHistoryRepository listeningHistoryRepository;

    // ------------------- CRUD: CREATE -------------------

    /**
     * Загружает новый музыкальный трек. Требует роли ARTIST и проверяет права на альбом.
     */
    @Transactional
    public MusicResponse createMusic(MusicRequest request, Long artistId) {
        User artist = userRepository.findByIdAndIsDeletedFalse(artistId)
                .orElseThrow(() -> new ResourceNotFoundException("Artist not found"));

        if (artist.getRole() != UserRole.ARTIST) {
            throw new UnauthorizedException("Only artists can upload music");
        }

        Album album = null;
        if (request.getAlbumId() != null) {
            album = albumRepository.findByIdAndIsDeletedFalse(request.getAlbumId())
                    .orElseThrow(() -> new ResourceNotFoundException("Album not found"));

            // Проверка, что артист является владельцем альбома
            if (!album.getArtist().getId().equals(artistId)) {
                throw new UnauthorizedException("You can only add music to your own albums");
            }
        }

        Music music = Music.builder()
                .title(request.getTitle())
                .artist(artist)
                .album(album)
                .genre(request.getGenre())
                .durationSeconds(request.getDurationSeconds())
                .fileUrl(request.getFileUrl())
                .build();

        music =