package com.example.project_backend.service;

import com.example.project_backend.model.enums.BookCategory;
import com.example.project_backend.model.enums.BookFormat;
import com.example.project_backend.model.enums.BookLanguage;
import com.example.project_backend.model.enums.BookReadingStatus;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BookOptionsService {

    // ===== CATEGORY =====

    private final Set<String> validCategoryNames = Arrays.stream(BookCategory.values())
            .map(Enum::name)
            .collect(Collectors.toSet());

    public List<String> getAllowedCategories() {
        return Arrays.stream(BookCategory.values())
                .map(Enum::name)
                .toList();
    }

    public boolean isValidCategory(String category) {
        return validCategoryNames.contains(category.toUpperCase());
    }

    public boolean areValidCategoryStrings(List<String> categories) {
        if (categories == null) return false;

        return categories.stream().allMatch(c -> {
            try {
                BookCategory.valueOf(c.toUpperCase());
                return true;
            } catch (IllegalArgumentException e) {
                return false;
            }
        });
    }


    // Valida se a lista de BookCategory enums está dentro dos valores válidos (redundante, mas pode ser útil)
    public boolean areValidCategories(List<BookCategory> categories) {
        if (categories == null) return true;
        return categories.stream()
                .allMatch(c -> validCategoryNames.contains(c.name()));
    }

    // ===== FORMAT =====

    public List<String> getAllowedFormats() {
        return Arrays.stream(BookFormat.values())
                .map(Enum::name)
                .toList();
    }

    public boolean isValidFormat(String format) {
        return Arrays.stream(BookFormat.values())
                .anyMatch(f -> f.name().equalsIgnoreCase(format));
    }

    public BookFormat toFormatEnum(String format) {
        return BookFormat.valueOf(format.toUpperCase());
    }

    // ===== READING STATUS =====

    public List<String> getAllowedReadingStatuses() {
        return Arrays.stream(BookReadingStatus.values())
                .map(Enum::name)
                .toList();
    }

    public boolean isValidReadingStatus(String status) {
        return Arrays.stream(BookReadingStatus.values())
                .anyMatch(s -> s.name().equalsIgnoreCase(status));
    }

    public BookReadingStatus toReadingStatusEnum(String status) {
        return BookReadingStatus.valueOf(status.toUpperCase());
    }

    // ===== LANGUAGE =====

    public List<String> getAllowedLanguages() {
        return Arrays.stream(BookLanguage.values())
                .map(Enum::name)
                .toList();
    }

    public boolean isValidLanguage(String language) {
        return Arrays.stream(BookLanguage.values())
                .anyMatch(l -> l.name().equalsIgnoreCase(language));
    }

    public BookLanguage toLanguageEnum(String language) {
        return BookLanguage.valueOf(language.toUpperCase());
    }
}
