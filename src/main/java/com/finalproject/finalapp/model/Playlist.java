package com.finalproject.finalapp.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Сущность, представляющая плейлист.
 * Связана с сущностью User (владельцем плейлиста).
 */
@Entity
@Table(name = "playlists", indexes = {
        @Index(name = "idx_playlist_owner", columnList = "owner_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Ссылка на владельца (User), который создал плейлист.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    /**
     * Флаг, указывающий, был ли плейлист сгенерирован системой (например, "Избранное", "Недавно прослушанное").
     */
    @Column(name = "is_system_generated")
    @Builder.Default
    private Boolean isSystemGenerated = false;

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