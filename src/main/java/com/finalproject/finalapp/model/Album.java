package com.finalproject.finalapp.model.album;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Сущность, представляющая альбом.
 * Связана с сущностью User (артистом), который создал этот альбом.
 */
@Entity
@Table(name = "albums", indexes = {
        @Index(name = "idx_artist_id", columnList = "artist_id"),
        @Index(name = "idx_title", columnList = "title")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Album {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    /**
     * Ссылка на артиста (User), который создал этот альбом.
     * Используется FetchType.LAZY для отложенной загрузки.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id", nullable = false)
    private User artist;

    @Column(name = "cover_image_url", length = 500)
    private String coverImageUrl;

    @Column(name = "release_date")
    private LocalDate releaseDate;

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