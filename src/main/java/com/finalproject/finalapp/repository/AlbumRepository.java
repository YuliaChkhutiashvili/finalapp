package com.finalproject.finalapp.repository;


import com.finalproject.finalapp.model.Album;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlbumRepository extends JpaRepository<com.finalproject.finalapp.model.album.Album, Long> {
    /**
     * Найти альбом по ID, убедившись, что он не удален (isDeleted = false).
     */
    Optional<Album> findByIdAndIsDeletedFalse(Long id);

    /**
     * Получить постраничный список всех не удаленных альбомов.
     */
    Page<Album> findByIsDeletedFalse(Pageable pageable);

    /**
     * Получить список всех не удаленных альбомов, принадлежащих конкретному артисту.
     */
    List<Album> findByArtistAndIsDeletedFalse(User artist);

    /**
     * Получить постраничный список всех не удаленных альбомов, принадлежащих конкретному артисту.
     */
    Page<Album> findByArtistAndIsDeletedFalse(User artist, Pageable pageable);

    /**
     * Подсчитать количество не удаленных альбомов у конкретного артиста.
     */
    long countByArtistAndIsDeletedFalse(User artist);
}