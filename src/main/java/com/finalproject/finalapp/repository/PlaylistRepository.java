package com.finalproject.finalapp.repository;

import com.finalproject.finalapp.model.entity.Music; // Исправлен неверный импорт
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlaylistMusicRepository extends JpaRepository<PlaylistMusic, Long> {
    /**
     * Получить все связи треков с плейлистом, отсортированные по порядку добавления (position).
     */
    List<PlaylistMusic> findByPlaylistOrderByPositionAsc(Playlist playlist);

    /**
     * Найти конкретную запись, связывающую плейлист и песню.
     */
    Optional<PlaylistMusic> findByPlaylistAndMusic(Playlist playlist, Music music);

    /**
     * Проверить, существует ли уже песня в плейлисте.
     */
    boolean existsByPlaylistAndMusic(Playlist playlist, Music music);

    /**
     * Подсчитать общее количество песен в плейлисте.
     */
    long countByPlaylist(Playlist playlist);

    /**
     * Найти максимальное значение позиции (position) в плейлисте для определения
     * позиции новой добавляемой песни.
     */
    @Query("SELECT MAX(pm.position) FROM PlaylistMusic pm WHERE pm.playlist = :playlist")
    Optional<Integer> findMaxPositionByPlaylist(@Param("playlist") Playlist playlist);

    /**
     * Удалить связь между конкретным плейлистом и песней.
     */
    void deleteByPlaylistAndMusic(Playlist playlist, Music music);
}