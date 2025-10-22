package com.finalproject.finalapp.model.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Сущность, представляющая музыкальный трек.
 * Связана с сущностями User (артист) и Album.
 */
@Entity
@Table(name = "music", indexes = {
        @Index(name = "idx_music_artist", columnList = "artist_id"),
        @Index(name = "idx_music_album", columnList = "album_id"),
        @Index(name = "idx_music_genre", columnList = "genre"),
        @Index(name = "idx_music_title", columnList = "title")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Music {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    /**
     * Ссылка на артиста (User), который загрузил этот трек.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id", nullable = false)
    private User artist;

    /**
     * Ссылка на альбом, к которому относится трек (может быть null).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "album_id")
    private Album album;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Genre genre;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "file_url", nullable = false, length = 500)
    private String fileUrl;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Флаг для мягкого удаления (soft delete).
     */
    @Column(name = "is_deleted")
    @Builder.Default
    private Boolean isDeleted = false;
}