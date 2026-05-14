package com.organdonor.business.validation;

import com.organdonor.business.dto.DonorDto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class DonorValidator {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9\\s\\-()]{7,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+\\-]+@[\\w\\-]+\\.[a-zA-Z]{2,}$");

    
    public void validate(DonorDto dto) {
        List<String> errors = new ArrayList<>();

        if (isBlank(dto.getFirstName())) {
            errors.add("Ім'я є обов'язковим полем");
        } else if (dto.getFirstName().trim().length() < 2) {
            errors.add("Ім'я повинно містити мінімум 2 символи");
        }

        if (isBlank(dto.getLastName())) {
            errors.add("Прізвище є обов'язковим полем");
        } else if (dto.getLastName().trim().length() < 2) {
            errors.add("Прізвище повинно містити мінімум 2 символи");
        }

        if (dto.getBirthDate() == null) {
            errors.add("Дата народження є обов'язковим полем");
        } else {
            if (dto.getBirthDate().isAfter(LocalDate.now())) {
                errors.add("Дата народження не може бути в майбутньому");
            }
            if (dto.getBirthDate().isBefore(LocalDate.of(1900, 1, 1))) {
                errors.add("Некоректна дата народження");
            }
        }

        if (isBlank(dto.getGender())) {
            errors.add("Стать є обов'язковим полем");
        }

        if (isBlank(dto.getBloodType())) {
            errors.add("Група крові є обов'язковим полем");
        }

        if (!isBlank(dto.getPhone()) && !PHONE_PATTERN.matcher(dto.getPhone()).matches()) {
            errors.add("Некоректний формат телефону");
        }

        if (!isBlank(dto.getEmail()) && !EMAIL_PATTERN.matcher(dto.getEmail()).matches()) {
            errors.add("Некоректний формат email");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
