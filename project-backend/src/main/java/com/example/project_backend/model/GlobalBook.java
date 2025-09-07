package com.example.project_backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "globalBooks")
public class GlobalBook {

    @Id
    private String id;

    private String title;
    private List<String> authors; // ✅ changed to `authors` as a List
    private String description;
    private String coverUrl;
    private List<String> keywords;
    private String submittedBy;
    private String approvedBy;
    private Instant submittedAt;

    public GlobalBook() {
    }

    public GlobalBook(String id, String title, List<String> authors, String description, String coverUrl, List<String> keywords, String submittedBy, String approvedBy, Instant submittedAt) {
        this.id = id;
        this.title = title;
        this.authors = authors;
        this.description = description;
        this.coverUrl = coverUrl;
        this.keywords = keywords;
        this.submittedBy = submittedBy;
        this.approvedBy = approvedBy;
        this.submittedAt = submittedAt;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public String getSubmittedBy() {
        return submittedBy;
    }

    public void setSubmittedBy(String submittedBy) {
        this.submittedBy = submittedBy;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }
}
