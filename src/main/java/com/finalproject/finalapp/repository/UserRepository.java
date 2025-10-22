package com.finalproject.finalapp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    /**
     * Найти пользователя по email, исключая мягко удаленные записи.
     */
    Optional<User> findByEmailAndIsDeletedFalse(String email);

    /**
     * Найти пользователя по username, исключая мягко удаленные записи.
     */
    Optional<User> findByUsernameAndIsDeletedFalse(String username);

    /**
     * Найти пользователя по ID, исключая мягко удаленные записи.
     */
    Optional<User> findByIdAndIsDeletedFalse(Long id);

    /**
     * Проверить существование пользователя с данным email, исключая мягко удаленные.
     */
    boolean existsByEmailAndIsDeletedFalse(String email);

    /**
     * Проверить существование пользователя с данным username, исключая мягко удаленные.
     */
    boolean existsByUsernameAndIsDeletedFalse(String username);

    /**
     * Получить постраничный список всех не удаленных пользователей.
     */
    Page<User> findByIsDeletedFalse(Pageable pageable);

    /**
     * Получить постраничный список не удаленных пользователей по статусу.
     */
    Page<User> findByStatusAndIsDeletedFalse(UserStatus status, Pageable pageable);

    /**
     * Получить постраничный список не удаленных пользователей по роли.
     */
    Page<User> findByRoleAndIsDeletedFalse(UserRole role, Pageable pageable);

    /**
     * Получить постраничный список не удаленных пользователей по роли и статусу.
     */
    Page<User> findByRoleAndStatusAndIsDeletedFalse(UserRole role, UserStatus status, Pageable pageable);

    /**
     * Найти пользователей с определенным статусом, у которых истек срок действия кода подтверждения.
     * Используется для очистки неактивированных учетных записей.
     */
    List<User> findByStatusAndVerificationCodeExpiryBefore(UserStatus status, LocalDateTime expiry);

    /**
     * Получить список всех не удаленных пользователей по роли (без пагинации).
     */
    List<User> findByRoleAndIsDeletedFalse(UserRole role);
}