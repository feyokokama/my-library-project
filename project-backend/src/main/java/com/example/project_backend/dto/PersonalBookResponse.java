package com.example.project_backend.dto;

import com.example.project_backend.model.PersonalBook;
import com.example.project_backend.model.enums.BookCategory;
import com.example.project_backend.model.enums.BookFormat;
import com.example.project_backend.model.enums.BookLanguage;
import com.example.project_backend.model.enums.BookReadingStatus;

import java.time.Instant;
import java.util.List;

public class PersonalBookResponse {
    private String id;
    private String globalBookId;
    private String userId;         // link to owner
    private String title;
    private List<String> authors;
    private String publisher;
    private String description;
    private String frontCoverUrl;
    private String backCoverUrl;
    private String sideCoverUrl;
    private List<String> keywords;
    private Double rating;
    private List<BookCategory> categories;
    private String notes;
    private Instant importedAt;
    private Instant startedAt;
    private Instant finishedAt;
    private BookReadingStatus readingStatus;
    private boolean favorite;
    private Integer totalPages;
    private Integer currentPage;
    private BookFormat format;
    private BookLanguage language;
    private boolean shared;
    private Instant lastUpdatedAt;
    private boolean includeInGlobalStats;
    private boolean rightToLeft;

    private String pageColor;

    public PersonalBookResponse(PersonalBook book) {
        this.id = book.getId();
        this.globalBookId = book.getGlobalBookId();
        this.userId = book.getUserId();
        this.title = book.getTitle();
        this.authors = book.getAuthors();
        this.publisher = book.getPublisher();
        this.description = book.getDescription();
        this.frontCoverUrl = book.getFrontCoverUrl();
        this.backCoverUrl = book.getBackCoverUrl();
        this.sideCoverUrl = book.getSideCoverUrl();
        this.keywords = book.getKeywords();
        this.rating = book.getRating();
        this.categories = book.getCategories();
        this.notes = book.getNotes();
        this.startedAt = book.getStartedAt();
        this.finishedAt = book.getFinishedAt();
        this.lastUpdatedAt = book.getLastUpdatedAt();
        this.readingStatus = book.getReadingStatus();
        this.favorite = book.isFavorite();
        this.totalPages = book.getTotalPages();
        this.currentPage = book.getCurrentPage();
        this.format = book.getFormat();
        this.language = book.getLanguage();
        this.shared = book.isShared();
        this.importedAt = book.getImportedAt();
        this.includeInGlobalStats = book.isIncludeInGlobalStats();
        this.rightToLeft = book.isRightToLeft();
        this.pageColor = book.getPageColor();
    }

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

    public Instant getImportedAt() {
        return importedAt;
    }

    public void setImportedAt(Instant importedAt) {
        this.importedAt = importedAt;
    }

    public boolean isIncludeInGlobalStats() {
        return includeInGlobalStats;
    }

    public void setIncludeInGlobalStats(boolean includeInGlobalStats) {
        this.includeInGlobalStats = includeInGlobalStats;
    }


    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public void setLastUpdatedAt(Instant lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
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
        this.rating = rating;
    }

    public List<BookCategory> getCategories() {
        return categories;
    }

    public void setCategories(List<BookCategory> categories) {
        this.categories = categories;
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
}
