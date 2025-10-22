package com.finalproject.finalapp.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MusicRepository extends JpaRepository<com.finalproject.finalapp.model.entity.Music, Long> {
    /**
     * Найти музыкальный трек по ID, убедившись, что он не удален (isDeleted = false).
     */
    Optional<com.finalproject.finalapp.model.entity.Music> findByIdAndIsDeletedFalse(Long id);

    /**
     * Получить постраничный список всех не удаленных треков.
     */
    Page<com.finalproject.finalapp.model.entity.Music> findByIsDeletedFalse(Pageable pageable);

    /**
     * Получить список всех не удаленных треков, принадлежащих конкретному артисту.
     */
    List<com.finalproject.finalapp.model.entity.Music> findByArtistAndIsDeletedFalse(User artist);

    /**
     * Получить список всех не удаленных треков, входящих в конкретный альбом.
     */
    List<com.finalproject.finalapp.model.entity.Music> findByAlbumAndIsDeletedFalse(com.finalproject.finalapp.model.album.Album album);

    /**
     * Получить постраничный список всех не удаленных треков, принадлежащих конкретному артисту.
     */
    Page<com.finalproject.finalapp.model.entity.Music> findByArtistAndIsDeletedFalse(User artist, Pageable pageable);

    /**
     * Поиск музыки по части названия трека или имени артиста (без учета регистра).
     * Фильтрует только не удаленные треки.
     */
    @Query("SELECT m FROM Music m WHERE m.isDeleted = false AND " +
            "(LOWER(m.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(m.artist.username) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<com.finalproject.finalapp.model.entity.Music> searchMusic(@Param("query") String query, Pageable pageable);

    /**
     * Получить постраничный список не удаленных треков по жанру.
     */
    List<com.finalproject.finalapp.model.entity.Music> findByGenreAndIsDeletedFalse( Pageable pageable);

    /**
     * Подсчитать количество не удаленных треков у конкретного артиста.
     */
    long countByArtistAndIsDeletedFalse(User artist);


}