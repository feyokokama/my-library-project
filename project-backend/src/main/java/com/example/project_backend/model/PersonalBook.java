package com.example.project_backend.model;

import com.example.project_backend.model.enums.BookCategory;
import com.example.project_backend.model.enums.BookLanguage;
import com.example.project_backend.model.enums.BookReadingStatus;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.example.project_backend.model.enums.BookFormat;


import java.time.Instant;
import java.util.List;

@Document(collection = "personalBooks")
public class PersonalBook {

    @Id
    private String id;
    private String userId;         // link to owner
    private String globalBookId;   // fk

    private String title;
    private List<String> authors;  // changed from String author to List<String> authors
    private String publisher;
    private String description;

    private String frontCoverUrl;  // front cover image
    private String backCoverUrl;   // back cover image
    private String sideCoverUrl;   // side (spine) image

    private List<String> keywords;
    private Double rating;

    private List<BookCategory> categories;
    private String notes;

    private Instant importedAt;
    private Instant startedAt;
    private Instant finishedAt;
    private Instant lastUpdatedAt;

    private BookReadingStatus readingStatus;
    private boolean favorite;
    private Integer totalPages;
    private Integer currentPage;
    private BookFormat format;
    private BookLanguage language;
    private boolean shared;
    private boolean includeInGlobalStats;  // or false as default, depending on your logic
    private boolean rightToLeft;
    private String pageColor;

    public PersonalBook() {
    }

    public PersonalBook(String pageColor, String frontCoverUrl, String id, String userId, String globalBookId, String title,
                        List<String> authors, String publisher, String description, String backCoverUrl,
                        String sideCoverUrl, List<String> keywords, Double rating, List<BookCategory> categories,
                        String notes, Instant importedAt, Instant startedAt, Instant finishedAt,
                        Instant lastUpdatedAt, BookReadingStatus readingStatus, boolean favorite,
                        Integer totalPages, Integer currentPage, BookFormat format, BookLanguage language,
                        boolean shared, boolean includeInGlobalStats, boolean rightToLeft) {
        this.frontCoverUrl = frontCoverUrl;
        this.id = id;
        this.userId = userId;
        this.globalBookId = globalBookId;
        this.title = title;
        this.authors = authors;
        this.publisher = publisher;
        this.description = description;
        this.backCoverUrl = backCoverUrl;
        this.sideCoverUrl = sideCoverUrl;
        this.keywords = keywords;
        this.rating = rating;
        this.categories = categories;
        this.notes = notes;
        this.importedAt = importedAt;
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
        this.lastUpdatedAt = lastUpdatedAt;
        this.readingStatus = readingStatus;
        this.favorite = favorite;
        this.totalPages = totalPages;
        this.currentPage = currentPage;
        this.format = format;
        this.language = language;
        this.shared = shared;
        this.includeInGlobalStats = includeInGlobalStats;
        this.rightToLeft = rightToLeft;

        this.pageColor = pageColor;
    }

    // Getters and setters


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

    public boolean isIncludeInGlobalStats() {
        return includeInGlobalStats;
    }

    public void setIncludeInGlobalStats(boolean includeInGlobalStats) {
        this.includeInGlobalStats = includeInGlobalStats;
    }

    public String getBackCoverUrl() {
        return backCoverUrl;
    }

    public void setBackCoverUrl(String backCoverUrl) {
        this.backCoverUrl = backCoverUrl;
    }

    public String getFrontCoverUrl() {
        return frontCoverUrl;
    }

    public void setFrontCoverUrl(String frontCoverUrl) {
        this.frontCoverUrl = frontCoverUrl;
    }

    public String getSideCoverUrl() {
        return sideCoverUrl;
    }

    public void setSideCoverUrl(String sideCoverUrl) {
        this.sideCoverUrl = sideCoverUrl;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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
        this.rating = rating;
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

    public Instant getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public void setLastUpdatedAt(Instant lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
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
}
