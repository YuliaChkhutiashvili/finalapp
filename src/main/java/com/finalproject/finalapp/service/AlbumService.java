package com.finalproject.finalapp.service;


import com.finalproject.finalapp.model.UserRole;
import com.finalproject.finalapp.model.entity.Music; // Исправлен неверный импорт

import com.finalproject.finalapp.repository.AlbumRepository;
import com.finalproject.finalapp.repository.MusicRepository;
import com.finalproject.finalapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для управления альбомами. Обеспечивает бизнес-логику для создания,
 * просмотра, обновления и удаления альбомов (в том числе мягкого удаления).
 */
@Service
@RequiredArgsConstructor
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final MusicRepository musicRepository;
    private final UserRepository userRepository;

    /**
     * Создает новый альбом. Доступно только пользователям с ролью ARTIST.
     */
    @Transactional
    public AlbumResponse createAlbum(AlbumRequest request, Long artistId) {
        User artist = userRepository.findByIdAndIsDeletedFalse(artistId)
                .orElseThrow(() -> new ResourceNotFoundException("Artist not found"));

        if (artist.getRole() != UserRole.ARTIST) {
            throw new UnauthorizedException("Only artists can create albums");
        }

        Album album = com.finalproject.finalapp.model.album.Album.builder()
                .title(request.getTitle())
                .artist(artist)
                .coverImageUrl(request.getCoverImageUrl())
                .releaseDate(request.getReleaseDate())
                .build();

        album = albumRepository.save(album);
        return mapToResponse(album);
    }

    /**
     * Получает альбом по ID с полным списком песен.
     */
    @Transactional(readOnly = true)
    public AlbumResponse getAlbumById(Long id) {
        Album album = albumRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Album not found"));
        return mapToResponseWithSongs(album);
    }

    /**
     * Получает постраничный список всех не удаленных альбомов.
     */
    @Transactional(readOnly = true)
    public Page<AlbumResponse> getAllAlbums(Pageable pageable) {
        return albumRepository.findByIsDeletedFalse(pageable)
                .map(this::mapToResponse);
    }

    /**
     * Получает постраничный список альбомов, принадлежащих конкретному артисту.
     */
    @Transactional(readOnly = true)
    public Page<AlbumResponse> getAlbumsByArtist(Long artistId, Pageable pageable) {
        User artist = userRepository.findByIdAndIsDeletedFalse(artistId)
                .orElseThrow(() -> new ResourceNotFoundException("Artist not found"));

        return albumRepository.findByArtistAndIsDeletedFalse(artist, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Обновляет детали альбома. Доступно только создателю альбома.
     */
    @Transactional
    public AlbumResponse updateAlbum(Long id, AlbumRequest request, Long userId) {
        Album album = albumRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Album not found"));

        if (!album.getArtist().getId().equals(userId)) {
            throw new UnauthorizedException("You can only update your own albums");
        }

        album.setTitle(request.getTitle());
        album.setCoverImageUrl(request.getCoverImageUrl());
        album.setReleaseDate(request.getReleaseDate());

        album = albumRepository.save(album);
        return mapToResponse(album);
    }

    /**
     * Мягко удаляет альбом. Доступно только создателю альбома.
     */
    @Transactional
    public void deleteAlbum(Long id, Long userId) {
        Album album = albumRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Album not found"));

        if (!album.getArtist().getId().equals(userId)) {
            throw new UnauthorizedException("You can only delete your own albums");
        }

        album.setIsDeleted(true);
        albumRepository.save(album);
    }

    /**
     * Мягко удаляет альбом. Доступно только администратору (без проверки ID пользователя).
     */
    @Transactional
    public void deleteAlbumByAdmin(Long id) {
        Album album = albumRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Album not found"));
        album.setIsDeleted(true);
        albumRepository.save(album);
    }

    // ------------------- Методы маппинга -------------------

    /**
     * Маппинг сущности Album в AlbumResponse (без списка песен).
     */
    private AlbumResponse mapToResponse(Album album) {
        return AlbumResponse.builder()
                .id(album.getId())
                .title(album.getTitle())
                .artistName(album.getArtist().getUsername())
                .artistId(album.getArtist().getId())
                .coverImageUrl(album.getCoverImageUrl())
                .releaseDate(album.getReleaseDate())
                .build();
    }

    /**
     * Маппинг сущности Album в AlbumResponse (с добавлением списка песен).
     */
    private AlbumResponse mapToResponseWithSongs(Album album) {
        // Получаем все не удаленные треки, принадлежащие этому альбому
        List<Music> songs = musicRepository.findByAlbumAndIsDeletedFalse(album);

        // Маппим треки в MusicSummary DTO
        List<MusicSummary> songSummaries = songs.stream()
                .map(music -> MusicSummary.builder()
                        .id(music.getId())
                        .title(music.getTitle())
                        .genre(music.getGenre().name())
                        .durationSeconds(music.getDurationSeconds())
                        .build())
                .collect(Collectors.toList());

        return AlbumResponse.builder()
                .id(album.getId())
                .title(album.getTitle())
                .artistName(album.getArtist().getUsername())
                .artistId(album.getArtist().getId())
                .coverImageUrl(album.getCoverImageUrl())
                .releaseDate(album.getReleaseDate())
                .songs(songSummaries)
                .build();
    }
}