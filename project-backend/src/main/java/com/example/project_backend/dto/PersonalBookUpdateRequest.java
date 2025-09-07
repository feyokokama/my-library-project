package com.example.project_backend.dto;
import com.example.project_backend.model.enums.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;

public class PersonalBookUpdateRequest {

    private String title;
    private List<String> authors;
    private String publisher;
    private String description;

    private String frontCoverUrl;
    private String backCoverUrl;
    private String sideCoverUrl;

    private MultipartFile frontCover;
    private MultipartFile backCover;
    private MultipartFile sideCover;

    private List<String> keywords;
    private Double rating;
    private List<BookCategory> categories;
    private String notes;
    private Instant startedAt;
    private Instant finishedAt;
    private Boolean favorite;
    private Integer totalPages;
    private Integer currentPage;

    private BookLanguage language;        // <-- enum
    private BookFormat format;            // <-- enum
    private BookReadingStatus readingStatus; // <-- enum

    private Boolean shared;
    private Boolean includeInGlobalStats;
    private Boolean rightToLeft;
    private String pageColor;
    // --- Getters & Setters ---

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<String> getAuthors() { return authors; }
    public void setAuthors(List<String> authors) { this.authors = authors; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getFrontCoverUrl() { return frontCoverUrl; }
    public void setFrontCoverUrl(String frontCoverUrl) { this.frontCoverUrl = frontCoverUrl; }

    public String getBackCoverUrl() { return backCoverUrl; }
    public void setBackCoverUrl(String backCoverUrl) { this.backCoverUrl = backCoverUrl; }

    public String getSideCoverUrl() { return sideCoverUrl; }
    public void setSideCoverUrl(String sideCoverUrl) { this.sideCoverUrl = sideCoverUrl; }

    public MultipartFile getFrontCover() { return frontCover; }
    public void setFrontCover(MultipartFile frontCover) { this.frontCover = frontCover; }

    public MultipartFile getBackCover() { return backCover; }
    public void setBackCover(MultipartFile backCover) { this.backCover = backCover; }

    public MultipartFile getSideCover() { return sideCover; }
    public void setSideCover(MultipartFile sideCover) { this.sideCover = sideCover; }

    public List<String> getKeywords() { return keywords; }
    public void setKeywords(List<String> keywords) { this.keywords = keywords; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public List<BookCategory> getCategories() { return categories; }
    public void setCategories(List<BookCategory> categories) { this.categories = categories; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }

    public Instant getFinishedAt() { return finishedAt; }
    public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }



    public BookLanguage getLanguage() { return language; }
    public void setLanguage(BookLanguage language) { this.language = language; }

    public BookFormat getFormat() { return format; }
    public void setFormat(BookFormat format) { this.format = format; }

    public BookReadingStatus getReadingStatus() { return readingStatus; }
    public void setReadingStatus(BookReadingStatus readingStatus) { this.readingStatus = readingStatus; }


    public Boolean getFavorite() { return favorite; }
    public void setFavorite(Boolean favorite) { this.favorite = favorite; }

    public Integer getTotalPages() { return totalPages; }
    public void setTotalPages(Integer totalPages) { this.totalPages = totalPages; }

    public Integer getCurrentPage() { return currentPage; }
    public void setCurrentPage(Integer currentPage) { this.currentPage = currentPage; }


    public Boolean getShared() { return shared; }
    public void setShared(Boolean shared) { this.shared = shared; }

    public Boolean getIncludeInGlobalStats() { return includeInGlobalStats; }
    public void setIncludeInGlobalStats(Boolean includeInGlobalStats) { this.includeInGlobalStats = includeInGlobalStats; }

    public Boolean getRightToLeft() { return rightToLeft; }
    public void setRightToLeft(Boolean rightToLeft) { this.rightToLeft = rightToLeft; }

    public String getPageColor() { return pageColor; }
    public void setPageColor(String pageColor) { this.pageColor = pageColor; }
}
