package com.finalproject.finalapp.service;


import com.finalproject.finalapp.dto.UserResponse;
import com.finalproject.finalapp.exception.BadRequestException;

import com.finalproject.finalapp.model.UserRole;
import com.finalproject.finalapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User user;
    private User anotherUser;

    @BeforeEach
    void setUp() {
        // Инициализация основного пользователя
        user = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .role(UserRole.LISTENER)
                .status(UserStatus.ACTIVE)
                .isDeleted(false)
                .build();

        // Инициализация другого пользователя для тестов уникальности
        anotherUser = User.builder()
                .id(2L)
                .username("existinguser")
                .email("existing@example.com")
                .role(UserRole.LISTENER)
                .status(UserStatus.ACTIVE)
                .isDeleted(false)
                .build();
    }

    // ------------------- Тесты для READ -------------------

    @Test
    void testGetUserById_Success() {
        // Условия
        when(userRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(user));

        // Вызов
        UserResponse response = userService.getUserById(1L);

        // Проверки
        assertNotNull(response);
        assertEquals("testuser", response.getUsername());
    }

    @Test
    void testGetUserById_NotFound_ThrowsResourceNotFoundException() {
        // Условия
        when(userRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.empty());

        // Проверки
        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(1L));
    }

    // ------------------- Тесты для UPDATE -------------------

    @Test
    void testUpdateUser_Success() {
        // Arrange
        UpdateUserRequest request = new UpdateUserRequest();
        request.setUsername("newusername");
        request.setFirstName("New");

        // Условия
        when(userRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(user));
        // Мокируем, что новое имя пользователя свободно
        when(userRepository.existsByUsernameAndIsDeletedFalse("newusername")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Act
        UserResponse response = userService.updateUser(1L, request);

        // Assert
        assertNotNull(response);
        assertEquals("newusername", user.getUsername());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void testUpdateUser_DuplicateUsername_ThrowsBadRequestException() {
        // Arrange
        UpdateUserRequest request = new UpdateUserRequest();
        request.setUsername("existinguser");

        // Условия:
        // 1. Находим пользователя, которого хотим обновить (ID 1)
        when(userRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(user));
        // 2. Проверяем, что 'existinguser' уже существует и принадлежит другому пользователю
        when(userRepository.existsByUsernameAndIsDeletedFalse("existinguser")).thenReturn(true);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> userService.updateUser(1L, request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testUpdateUser_DuplicateEmail_ThrowsBadRequestException() {
        // Arrange
        UpdateUserRequest request = new UpdateUserRequest();
        request.setEmail("existing@example.com");

        // Условия:
        // 1. Находим пользователя, которого хотим обновить (ID 1)
        when(userRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(user));
        // 2. Проверяем, что 'existing@example.com' уже существует
        when(userRepository.existsByEmailAndIsDeletedFalse("existing@example.com")).thenReturn(true);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> userService.updateUser(1L, request));
        verify(userRepository, never()).save(any(User.class));
    }

    // ------------------- Тесты для Status Management -------------------

    @Test
    void testBlockUser_Success() {
        // Условия
        when(userRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Вызов
        userService.blockUser(1L);

        // Проверки
        verify(userRepository, times(1)).save(user);
        assertEquals(UserStatus.BLOCKED, user.getStatus());
    }

    @Test
    void testUnblockUser_Success() {
        // Arrange: Сначала блокируем пользователя
        user.setStatus(UserStatus.BLOCKED);

        // Условия
        when(userRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Вызов
        userService.unblockUser(1L);

        // Проверки
        verify(userRepository, times(1)).save(user);
        // Должен быть ACTIVE после разблокировки
        assertEquals(UserStatus.ACTIVE, user.getStatus());
    }

    // ------------------- Тесты для DELETE -------------------

    @Test
    void testDeleteUser_Success() {
        // Условия
        when(userRepository.findByIdAndIsDeletedFalse(anyLong())).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Вызов
        userService.deleteUser(1L);

        // Проверки
        verify(userRepository, times(1)).save(user);
        // Проверяем, что установлен флаг мягкого удаления
        assertTrue(user.getIsDeleted());
    }
}