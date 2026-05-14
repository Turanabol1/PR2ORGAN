package com.organdonor.business;

import com.organdonor.business.dto.DonorDto;
import com.organdonor.business.validation.DonorValidator;
import com.organdonor.business.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DonorValidatorTest {

    private DonorValidator validator;

    @BeforeEach
    void setUp() {
        validator = new DonorValidator();
    }

    private DonorDto validDto() {
        DonorDto dto = new DonorDto();
        dto.setFirstName("Олексій");
        dto.setLastName("Коваленко");
        dto.setBirthDate(LocalDate.of(1990, 6, 15));
        dto.setGender("MALE");
        dto.setBloodType("A+");
        dto.setPhone("+380501234567");
        dto.setEmail("test@example.com");
        return dto;
    }

    @Test
    @DisplayName("Валідний DTO — не кидає виняток")
    void testValidDonor() {
        assertDoesNotThrow(() -> validator.validate(validDto()));
    }

    @Test
    @DisplayName("Відсутнє ім'я — ValidationException")
    void testMissingFirstName() {
        DonorDto dto = validDto();
        dto.setFirstName("");
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(dto));
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("Ім'я")));
    }

    @Test
    @DisplayName("Відсутнє прізвище — ValidationException")
    void testMissingLastName() {
        DonorDto dto = validDto();
        dto.setLastName(null);
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(dto));
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("Прізвище")));
    }

    @Test
    @DisplayName("Дата народження в майбутньому — ValidationException")
    void testFutureBirthDate() {
        DonorDto dto = validDto();
        dto.setBirthDate(LocalDate.now().plusDays(1));
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(dto));
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("майбутньому")));
    }

    @Test
    @DisplayName("Некоректний email — ValidationException")
    void testInvalidEmail() {
        DonorDto dto = validDto();
        dto.setEmail("not-an-email");
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(dto));
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("email")));
    }

    @Test
    @DisplayName("Некоректний телефон — ValidationException")
    void testInvalidPhone() {
        DonorDto dto = validDto();
        dto.setPhone("abc123");
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(dto));
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("телефон")));
    }

    @Test
    @DisplayName("Відсутня стать — ValidationException")
    void testMissingGender() {
        DonorDto dto = validDto();
        dto.setGender(null);
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(dto));
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("Стать")));
    }

    @Test
    @DisplayName("Відсутня група крові — ValidationException")
    void testMissingBloodType() {
        DonorDto dto = validDto();
        dto.setBloodType("");
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(dto));
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("Група крові")));
    }

    @Test
    @DisplayName("Порожній email допустимий")
    void testEmptyEmailAllowed() {
        DonorDto dto = validDto();
        dto.setEmail("");
        assertDoesNotThrow(() -> validator.validate(dto));
    }

    @Test
    @DisplayName("Порожній телефон допустимий")
    void testEmptyPhoneAllowed() {
        DonorDto dto = validDto();
        dto.setPhone(null);
        assertDoesNotThrow(() -> validator.validate(dto));
    }

    @Test
    @DisplayName("Занадто коротке ім'я — ValidationException")
    void testShortFirstName() {
        DonorDto dto = validDto();
        dto.setFirstName("А");
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(dto));
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("2 символи")));
    }

    @Test
    @DisplayName("Дуже стара дата народження — ValidationException")
    void testTooOldBirthDate() {
        DonorDto dto = validDto();
        dto.setBirthDate(LocalDate.of(1800, 1, 1));
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(dto));
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("Некоректна")));
    }
}
