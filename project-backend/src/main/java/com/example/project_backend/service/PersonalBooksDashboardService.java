package com.example.project_backend.service;

import com.example.project_backend.model.PersonalBook;
import com.example.project_backend.model.enums.BookCategory;
import com.example.project_backend.model.enums.BookFormat;
import com.example.project_backend.model.enums.BookLanguage;
import com.example.project_backend.model.enums.BookReadingStatus;
import com.example.project_backend.repository.PersonalBookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.Arrays;

@Service
public class PersonalBooksDashboardService {

    private final PersonalBookRepository personalBookRepository;

    @Autowired
    public PersonalBooksDashboardService(PersonalBookRepository personalBookRepository) {
        this.personalBookRepository = personalBookRepository;
    }

    public DashboardStats getDashboardStats(
            String userId,
            Set<BookReadingStatus> statusFilter,
            Set<BookFormat> formatFilter,
            Set<BookLanguage> languageFilter,
            Set<BookCategory> categoryFilter,
            Set<String> authorFilter,
            Boolean favoriteFilter // <-- new
    ) {


        List<PersonalBook> books = personalBookRepository.findAllByUserId(userId);

        // Apply filters
        List<PersonalBook> filteredBooks = books.stream()
                .filter(book -> (statusFilter == null || statusFilter.isEmpty() ||
                        (book.getReadingStatus() != null && statusFilter.contains(book.getReadingStatus()))))
                .filter(book -> (formatFilter == null || formatFilter.isEmpty() ||
                        (book.getFormat() != null && formatFilter.contains(book.getFormat()))))
                .filter(book -> (languageFilter == null || languageFilter.isEmpty() ||
                        (book.getLanguage() != null && languageFilter.contains(book.getLanguage()))))
                .filter(book -> (categoryFilter == null || categoryFilter.isEmpty() ||
                        (book.getCategories() != null && book.getCategories().stream().anyMatch(categoryFilter::contains))))
                .filter(book -> (authorFilter == null || authorFilter.isEmpty() ||
                        (book.getAuthors() != null && book.getAuthors().stream().anyMatch(authorFilter::contains))))
                .filter(book -> (favoriteFilter == null || book.isFavorite() == favoriteFilter)) // <-- new
                .collect(Collectors.toList());


        // Initialize maps
        Map<BookReadingStatus, Long> statusCount = Arrays.stream(BookReadingStatus.values())
                .collect(Collectors.toMap(status -> status, status -> 0L));

        Map<BookLanguage, Long> languageCount = Arrays.stream(BookLanguage.values())
                .collect(Collectors.toMap(lang -> lang, lang -> 0L));

        Map<BookFormat, Long> formatCount = Arrays.stream(BookFormat.values())
                .collect(Collectors.toMap(fmt -> fmt, fmt -> 0L));

        Map<BookCategory, Long> categoryCount = Arrays.stream(BookCategory.values())
                .collect(Collectors.toMap(cat -> cat, cat -> 0L));

        Map<String, Long> authorCount = new HashMap<>();
        List<Double> ratings = new ArrayList<>();

        for (PersonalBook book : filteredBooks) {
            if (book.getReadingStatus() != null) statusCount.merge(book.getReadingStatus(), 1L, Long::sum);
            if (book.getLanguage() != null) languageCount.merge(book.getLanguage(), 1L, Long::sum);
            if (book.getFormat() != null) formatCount.merge(book.getFormat(), 1L, Long::sum);
            if (book.getCategories() != null) book.getCategories().forEach(cat -> categoryCount.merge(cat, 1L, Long::sum));
            if (book.getAuthors() != null) book.getAuthors().forEach(author -> authorCount.merge(author, 1L, Long::sum));
            if (book.getRating() != null) ratings.add(book.getRating());
        }

        // Mean and median calculation
        double meanRating = ratings.isEmpty() ? 0.0 : ratings.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);

        double medianRating = 0.0;
        if (!ratings.isEmpty()) {
            List<Double> sorted = ratings.stream().sorted().collect(Collectors.toList());
            int size = sorted.size();
            medianRating = (size % 2 == 0)
                    ? (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2.0
                    : sorted.get(size / 2);
        }

        long favoriteCount = filteredBooks.stream().filter(PersonalBook::isFavorite).count();

        return new DashboardStats(
                filteredBooks.size(),
                statusCount,
                languageCount,
                formatCount,
                categoryCount,
                authorCount,
                favoriteCount,   // <-- new
                meanRating,
                medianRating
        );
    }


    public record DashboardStats(
            long totalBooks,
            Map<BookReadingStatus, Long> statusCount,
            Map<BookLanguage, Long> languageCount,
            Map<BookFormat, Long> formatCount,
            Map<BookCategory, Long> categoryCount,
            Map<String, Long> authorCount,
            long favoriteCount,  // <-- new
            double meanRating,
            double medianRating
    ) {}






    public DashboardStats getGlobalDashboardStats(
            Set<BookReadingStatus> statusFilter,
            Set<BookFormat> formatFilter,
            Set<BookLanguage> languageFilter,
            Set<BookCategory> categoryFilter,
            Set<String> authorFilter,
            Boolean favoriteFilter // <-- new
    ) {

        // Get all books where includeInGlobalStats is true
        List<PersonalBook> books = personalBookRepository.findAll().stream()
                .filter(PersonalBook::isIncludeInGlobalStats)
                .collect(Collectors.toList());

        // Apply filters
        List<PersonalBook> filteredBooks = books.stream()
                .filter(book -> statusFilter == null || statusFilter.isEmpty() ||
                        (book.getReadingStatus() != null && statusFilter.contains(book.getReadingStatus())))
                .filter(book -> formatFilter == null || formatFilter.isEmpty() ||
                        (book.getFormat() != null && formatFilter.contains(book.getFormat())))
                .filter(book -> languageFilter == null || languageFilter.isEmpty() ||
                        (book.getLanguage() != null && languageFilter.contains(book.getLanguage())))
                .filter(book -> categoryFilter == null || categoryFilter.isEmpty() ||
                        (book.getCategories() != null && book.getCategories().stream().anyMatch(categoryFilter::contains)))
                .filter(book -> authorFilter == null || authorFilter.isEmpty() ||
                        (book.getAuthors() != null && book.getAuthors().stream().anyMatch(authorFilter::contains)))
                .filter(book -> favoriteFilter == null || book.isFavorite() == favoriteFilter) // <-- new
                .collect(Collectors.toList());


        // Initialize maps
        Map<BookReadingStatus, Long> statusCount = Arrays.stream(BookReadingStatus.values())
                .collect(Collectors.toMap(status -> status, status -> 0L));

        Map<BookLanguage, Long> languageCount = Arrays.stream(BookLanguage.values())
                .collect(Collectors.toMap(lang -> lang, lang -> 0L));

        Map<BookFormat, Long> formatCount = Arrays.stream(BookFormat.values())
                .collect(Collectors.toMap(fmt -> fmt, fmt -> 0L));

        Map<BookCategory, Long> categoryCount = Arrays.stream(BookCategory.values())
                .collect(Collectors.toMap(cat -> cat, cat -> 0L));

        Map<String, Long> authorCount = new HashMap<>();
        List<Double> ratings = new ArrayList<>();

        for (PersonalBook book : filteredBooks) {
            if (book.getReadingStatus() != null) statusCount.merge(book.getReadingStatus(), 1L, Long::sum);
            if (book.getLanguage() != null) languageCount.merge(book.getLanguage(), 1L, Long::sum);
            if (book.getFormat() != null) formatCount.merge(book.getFormat(), 1L, Long::sum);
            if (book.getCategories() != null) book.getCategories().forEach(cat -> categoryCount.merge(cat, 1L, Long::sum));
            if (book.getAuthors() != null) book.getAuthors().forEach(author -> authorCount.merge(author, 1L, Long::sum));
            if (book.getRating() != null) ratings.add(book.getRating());
        }

        // Mean
        double meanRating = ratings.isEmpty() ? 0.0 : ratings.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);

        // Median
        double medianRating = 0.0;
        if (!ratings.isEmpty()) {
            List<Double> sorted = ratings.stream().sorted().collect(Collectors.toList());
            int size = sorted.size();
            medianRating = (size % 2 == 0)
                    ? (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2.0
                    : sorted.get(size / 2);
        }

        long favoriteCount = filteredBooks.stream().filter(PersonalBook::isFavorite).count();


        return new DashboardStats(
                filteredBooks.size(),
                statusCount,
                languageCount,
                formatCount,
                categoryCount,
                authorCount,
                favoriteCount,   // <-- new
                meanRating,
                medianRating
        );

    }

}
