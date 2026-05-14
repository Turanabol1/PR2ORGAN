package com.organdonor.business;

import com.organdonor.business.service.AuthService;
import com.organdonor.data.entity.User;
import com.organdonor.data.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository);
    }

    private User buildUser(String username, String password, User.Role role) {
        User u = new User();
        u.setId(1);
        u.setUsername(username);
        u.setPasswordHash(authService.hashPassword(password));
        u.setEmail(username + "@test.ua");
        u.setRole(role);
        u.setRoleId(role.ordinal() + 1);
        u.setActive(true);
        return u;
    }

    @Test
    @DisplayName("Успішний вхід з коректними даними")
    void testLoginSuccess() {
        User mockUser = buildUser("admin", "secret123", User.Role.ADMIN);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(mockUser));

        Optional<User> result = authService.login("admin", "secret123");

        assertTrue(result.isPresent());
        assertEquals("admin", result.get().getUsername());
        assertTrue(authService.isAuthenticated());
        assertTrue(authService.isAdmin());
        verify(userRepository, times(1)).findByUsername("admin");
    }

    @Test
    @DisplayName("Невірний пароль — порожній Optional")
    void testLoginWrongPassword() {
        User mockUser = buildUser("admin", "correct", User.Role.ADMIN);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(mockUser));

        Optional<User> result = authService.login("admin", "wrong");

        assertFalse(result.isPresent());
        assertFalse(authService.isAuthenticated());
    }

    @Test
    @DisplayName("Неіснуючий користувач — порожній Optional")
    void testLoginUserNotFound() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        Optional<User> result = authService.login("ghost", "any");

        assertFalse(result.isPresent());
        assertFalse(authService.isAuthenticated());
    }

    @Test
    @DisplayName("Вихід із системи — currentUser стає null")
    void testLogout() {
        User mockUser = buildUser("doctor", "pass", User.Role.DOCTOR);
        when(userRepository.findByUsername("doctor")).thenReturn(Optional.of(mockUser));

        authService.login("doctor", "pass");
        assertTrue(authService.isAuthenticated());

        authService.logout();
        assertFalse(authService.isAuthenticated());
        assertNull(authService.getCurrentUser());
    }

    @Test
    @DisplayName("Роль DOCTOR — isAdmin() = false")
    void testIsAdminFalse() {
        User mockUser = buildUser("doctor", "pass", User.Role.DOCTOR);
        when(userRepository.findByUsername("doctor")).thenReturn(Optional.of(mockUser));

        authService.login("doctor", "pass");
        assertFalse(authService.isAdmin());
    }

    @Test
    @DisplayName("Порожній логін — порожній Optional без звернення до репозиторію")
    void testLoginNullCredentials() {
        Optional<User> result = authService.login(null, null);
        assertFalse(result.isPresent());
        verifyNoInteractions(userRepository);
    }

    @Test
    @DisplayName("hashPassword генерує SHA-256 хеш")
    void testHashPassword() {
        String hash = authService.hashPassword("admin123");
        assertNotNull(hash);
        assertEquals(64, hash.length(), "SHA-256 hex має 64 символи");
        
        assertEquals(hash, authService.hashPassword("admin123"));
    }

    @Test
    @DisplayName("Реєстрація нового користувача")
    void testRegister() {
        when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
        User newUser = buildUser("newuser", "pass123", User.Role.OPERATOR);
        when(userRepository.save(any(User.class))).thenReturn(newUser);

        User registered = authService.register("newuser", "pass123", "new@test.ua", 3);

        assertNotNull(registered);
        assertEquals("newuser", registered.getUsername());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Реєстрація дублікату — IllegalArgumentException")
    void testRegisterDuplicate() {
        User existing = buildUser("duplicate", "pass", User.Role.OPERATOR);
        when(userRepository.findByUsername("duplicate")).thenReturn(Optional.of(existing));

        assertThrows(IllegalArgumentException.class,
                () -> authService.register("duplicate", "pass123", "dup@test.ua", 3));
    }
}
