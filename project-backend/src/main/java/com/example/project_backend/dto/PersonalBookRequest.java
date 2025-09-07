package com.example.project_backend.dto;

import com.example.project_backend.model.enums.*;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;

public class PersonalBookRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 150, message = "Title must be between 1 and 150 characters")
    @Pattern(
            regexp = "^[A-Za-z0-9À-ÿ ,.'’\"()\\-:;!?]+$",
            message = "Title contains invalid characters"
    )
    private String title;

    @NotEmpty(message = "At least one author is required")
    @Size(max = 10, message = "You can specify at most 10 authors")
    private List<
            @NotBlank(message = "Author name cannot be blank")
            @Size(max = 50, message = "Author name cannot exceed 50 characters")
            @Pattern(
                    regexp = "^[A-Za-zÀ-ÿ .'-]+$",
                    message = "Author name contains invalid characters"
            )
                    String
            > authors;

    @Size(max = 100, message = "Publisher cannot exceed 100 characters")
    private String publisher;

    @Size(max = 1000, message = "Description can't exceed 1000 characters")
    private String description;

    @Pattern(regexp = "(https?://.*)?", message = "Must be a valid URL or empty")
    private String frontCoverUrl;

    @Pattern(regexp = "(https?://.*)?", message = "Must be a valid URL or empty")
    private String backCoverUrl;

    @Pattern(regexp = "(https?://.*)?", message = "Must be a valid URL or empty")
    private String sideCoverUrl;

    @NotEmpty(message = "At least one keyword is required")
    @Size(max = 15, message = "You can specify at most 15 keywords")
    private List<
            @NotBlank(message = "Keyword cannot be blank")
            @Size(max = 30, message = "Keyword cannot exceed 30 characters")
            @Pattern(
                    regexp = "^[A-Za-z0-9_-]+$",
                    message = "Keyword can only contain letters, numbers, underscores, and hyphens"
            )
                    String
            > keywords;

    @Min(value = 0, message = "Rating must be between 0 and 100")
    @Max(value = 100, message = "Rating must be between 0 and 100")
    private Double rating;


    private List<BookCategory> categories; // Changed to use BookCategory enum

    @Size(max = 5000, message = "Notes (review) cannot exceed 5000 characters")
    private String notes;

    private Instant startedAt;
    private Instant finishedAt;

    @NotNull(message = "Reading status is required")
    private BookReadingStatus readingStatus;


    @Min(value = 1, message = "Total pages must be positive")
    private Integer totalPages;

    @Min(value = 0, message = "Current page cannot be negative")
    private Integer currentPage;

    @NotNull(message = "Format is required")
    private BookFormat format;

    @NotNull(message = "Language is required")
    private BookLanguage language;

    private boolean favorite;
    private boolean shared;
    private boolean includeInGlobalStats;
    private boolean rightToLeft;

    @Pattern(
            regexp = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$|^rgb\\((\\s*\\d{1,3}\\s*,){2}\\s*\\d{1,3}\\s*\\)$",
            message = "Must be a valid hex (#RRGGBB or #RGB) or rgb(r,g,b) color"
    )
    private String pageColor;


    // Getters and setters remain the same, just adjust the return types
    // for the enum fields


    public String getPageColor() {
        return pageColor;
    }

    public void setPageColor(String pageColor) {
        this.pageColor = pageColor;
    }

    public boolean isRightToLeft() {
        return rightToLeft;
    }

    public void setRightToLeft(boolean rightToLeft) {
        this.rightToLeft = rightToLeft;
    }

    public String getSideCoverUrl() {
        return sideCoverUrl;
    }

    public void setSideCoverUrl(String sideCoverUrl) {
        this.sideCoverUrl = sideCoverUrl;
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

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        if (rating != null) {
            this.rating = Math.floor(rating); // ensures it’s an integer value
        } else {
            this.rating = null;
        }
    }


    public List<BookCategory> getCategories() {
        return categories;
    }

    public void setCategories(List<BookCategory> categories) {
        this.categories = categories;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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