package com.example.project_backend.dto;

import com.example.project_backend.model.enums.BookCategory;
import com.example.project_backend.model.enums.BookFormat;
import com.example.project_backend.model.enums.BookLanguage;
import com.example.project_backend.model.enums.BookReadingStatus;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;

public class AdminPersonalBookBatchRequest {
    @NotBlank(message = "User ID is required")
    private String userId;

    @NotBlank(message = "Global book ID is required")
    private String globalBookId;

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title cannot exceed 255 characters")
    private String title;

    @NotNull(message = "Authors list cannot be null")
    @Size(min = 1, message = "At least one author is required")
    private List<@NotBlank(message = "Author name cannot be blank") String> authors;

    @Size(max = 255, message = "Publisher cannot exceed 255 characters")
    private String publisher;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    @Pattern(regexp = "^(https?://.*)?$", message = "Must be a valid URL or empty")
    private String frontCoverUrl;

    @Pattern(regexp = "^(https?://.*)?$", message = "Must be a valid URL or empty")
    private String backCoverUrl;

    @Pattern(regexp = "^(https?://.*)?$", message = "Must be a valid URL or empty")
    private String sideCoverUrl;

    private List<String> keywords;

    @DecimalMin(value = "0.0", message = "Rating must be at least 0.0")
    @DecimalMax(value = "5.0", message = "Rating must be at most 5.0")
    private Double rating;

    private List<@Pattern(regexp = "^[A-Z_]+$", message = "Category must be in uppercase with underscores") String> categories;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    private String notes;

    private Instant importedAt;
    private Instant startedAt;
    private Instant finishedAt;

    @NotNull(message = "Reading status is required")
    private BookReadingStatus readingStatus;

    private boolean favorite;

    @Min(value = 1, message = "Total pages must be at least 1")
    private Integer totalPages;

    @Min(value = 0, message = "Current page cannot be negative")
    private Integer currentPage;

    @NotNull(message = "Format is required")
    private BookFormat format;

    @NotNull(message = "Language is required")
    private BookLanguage language;

    private boolean shared;
    private boolean includeInGlobalStats;

    // Getters and setters remain the same as in your original code
    // ...

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getGlobalBookId() {
        return globalBookId;
    }

    public void setGlobalBookId(String globalBookId) {
        this.globalBookId = globalBookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getAuthors() {
        return authors;
    }

    public void setAuthors(List<String> authors) {
        this.authors = authors;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFrontCoverUrl() {
        return frontCoverUrl;
    }

    public void setFrontCoverUrl(String frontCoverUrl) {
        this.frontCoverUrl = frontCoverUrl;
    }

    public String getBackCoverUrl() {
        return backCoverUrl;
    }

    public void setBackCoverUrl(String backCoverUrl) {
        this.backCoverUrl = backCoverUrl;
    }

    public String getSideCoverUrl() {
        return sideCoverUrl;
    }

    public void setSideCoverUrl(String sideCoverUrl) {
        this.sideCoverUrl = sideCoverUrl;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getImportedAt() {
        return importedAt;
    }

    public void setImportedAt(Instant importedAt) {
        this.importedAt = importedAt;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(Instant finishedAt) {
        this.finishedAt = finishedAt;
    }

    public BookReadingStatus getReadingStatus() {
        return readingStatus;
    }

    public void setReadingStatus(BookReadingStatus readingStatus) {
        this.readingStatus = readingStatus;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public Integer getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(Integer totalPages) {
        this.totalPages = totalPages;
    }

    public Integer getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(Integer currentPage) {
        this.currentPage = currentPage;
    }

    public BookFormat getFormat() {
        return format;
    }

    public void setFormat(BookFormat format) {
        this.format = format;
    }

    public BookLanguage getLanguage() {
        return language;
    }

    public void setLanguage(BookLanguage language) {
        this.language = language;
    }

    public boolean isShared() {
        return shared;
    }

    public void setShared(boolean shared) {
        this.shared = shared;
    }

    public boolean isIncludeInGlobalStats() {
        return includeInGlobalStats;
    }

    public void setIncludeInGlobalStats(boolean includeInGlobalStats) {
        this.includeInGlobalStats = includeInGlobalStats;
    }
}