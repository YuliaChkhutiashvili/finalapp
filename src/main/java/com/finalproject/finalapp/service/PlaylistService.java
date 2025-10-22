package com.finalproject.finalapp.service;


import com.finalproject.finalapp.repository.MusicRepository;
import com.finalproject.finalapp.repository.PlaylistMusicRepository;

import com.finalproject.finalapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для управления плейлистами. Обеспечивает бизнес-логику для создания,
 * обновления, удаления, а также добавления/удаления песен.
 */
@Service
@RequiredArgsConstructor
public class PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final PlaylistMusicRepository playlistMusicRepository;
    private final MusicRepository musicRepository;
    private final UserRepository userRepository;

    // ------------------- CRUD: CREATE -------------------

    /**
     * Создает новый пользовательский плейлист.
     */
    @Transactional
    public PlaylistResponse createPlaylist(PlaylistRequest request, Long userId) {
        User user = userRepository.findByIdAndIsDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Playlist playlist = Playlist.builder()
                .name(request.getName())
                .description(request.getDescription())
                .